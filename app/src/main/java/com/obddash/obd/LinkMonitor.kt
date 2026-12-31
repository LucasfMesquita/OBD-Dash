package com.obddash.obd

import com.obddash.tr

/** Hears everything that happens on the link to the adapter. */
interface LinkListener {
    /** A socket was opened, or failed to open with [error]. */
    fun bluetooth(mode: SocketMode, error: String? = null)

    /** A command finished; [reply] is null if the adapter stayed silent. */
    fun exchange(command: String, reply: String?, millis: Long)
}

/** Progress of one part of the connection. */
enum class LinkStep { IDLE, BUSY, OK, FAILED }

enum class LineKind { NORMAL, NOTE, PROBLEM }

/** One line of the terminal on the Adapter tab. [command] is null for notes from the app itself. */
data class TerminalLine(val id: Long, val seconds: Double, val command: String?, val text: String, val kind: LineKind)

/** Everything the Adapter tab shows about the link, at one moment. */
data class LinkInfo(
    val revision: Long = 0,
    val adapter: LinkStep = LinkStep.IDLE,
    /** The adapter was reached, but the link has been closed since. */
    val closed: Boolean = false,
    val ecu: LinkStep = LinkStep.IDLE,
    val socketMode: SocketMode? = null,
    val version: String? = null,
    /** The protocol being tried, or the one in use once the car has answered. */
    val protocol: String? = null,
    val voltage: Float? = null,
    /** Readings per second. */
    val rate: Float = 0f,
    val maxRate: Float = 0f,
    val averageRate: Float = 0f,
    /** Average time the car took to answer the last few sensor requests. */
    val responseMs: Int? = null,
    val commands: Int = 0,
    val errors: Int = 0,
    val silent: Int = 0,
    val lines: List<TerminalLine> = emptyList(),
)

/**
 * Follows the link for the Adapter tab. The screen takes a [snapshot] a few times a second while
 * it's open, so the hundreds of commands a minute cost next to nothing while it isn't.
 */
class LinkMonitor(private val clock: () -> Long = System::currentTimeMillis) : LinkListener {
    private var info = LinkInfo()
    private var start = clock()
    private var nextId = 0L
    private val lines = ArrayDeque<TerminalLine>()
    private val responseTimes = ArrayDeque<Long>()
    private var rateSum = 0.0
    private var rateCount = 0
    private var recording: ConnectionTrace? = null

    @Synchronized
    fun snapshot(): LinkInfo = info.copy(lines = lines.toList())

    /** Changes whenever [snapshot] would. */
    val revision: Long @Synchronized get() = info.revision

    /** Starts following a new connection. The lines from before a dropped link are kept. */
    @Synchronized
    fun begin(name: String, reconnecting: Boolean, trace: ConnectionTrace) {
        if (!reconnecting) {
            lines.clear()
            start = clock()
        }
        recording = trace
        responseTimes.clear()
        rateSum = 0.0
        rateCount = 0
        info = LinkInfo(revision = info.revision, adapter = LinkStep.BUSY)
        note(if (reconnecting) tr("Reconnecting to %s", name) else tr("Connecting to %s", name))
    }

    @Synchronized
    override fun bluetooth(mode: SocketMode, error: String?) {
        recording?.add("Bluetooth: ${mode.label} " + if (error == null) "connected" else "failed: $error")
        if (error == null) {
            info = info.copy(socketMode = mode)
            note(tr("Bluetooth open (%s)", tr(mode.label).lowercase()))
        } else {
            note(tr("Bluetooth %s failed: %s", tr(mode.label).lowercase(), error), LineKind.PROBLEM)
        }
    }

    @Synchronized
    override fun exchange(command: String, reply: String?, millis: Long) {
        recording?.add("$command -> " + (reply?.let(ConnectionTrace::visible) ?: "(no reply in $millis ms)"))

        val text = reply.orEmpty().split('\r', '\n').map { it.trim() }.filter { it.isNotEmpty() }
        val problem = reply == null || text.any { line -> PROBLEMS.any { it in line } } || text == listOf("?")
        // Requests the car left unanswered only show how long the adapter waits before giving up.
        if (command.startsWith("01") && !problem) {
            responseTimes.addLast(millis)
            if (responseTimes.size > 20) responseTimes.removeFirst()
        }
        info = info.copy(
            commands = info.commands + 1,
            errors = info.errors + if (problem && reply != null) 1 else 0,
            silent = info.silent + if (reply == null) 1 else 0,
            responseMs = responseTimes.takeIf { it.isNotEmpty() }?.average()?.toInt(),
        )
        when {
            command == "ATZ" || command == "ATI" -> if (reply != null) info = info.copy(
                adapter = LinkStep.OK, version = text.lastOrNull() ?: info.version,
            )
            command == "ATRV" -> ObdParser.voltage(reply.orEmpty())?.let { info = info.copy(voltage = it) }
            command.startsWith("ATSP") -> info = info.copy(
                ecu = LinkStep.BUSY, protocol = tr("Trying: %s", ObdProtocol.of(command.drop(4))?.let { tr(it.label) } ?: command.drop(4)),
            )
        }
        // The VIN identifies the car, and this screen gets shared in screenshots.
        val shown = if (command == "0902" && !problem) tr("(VIN hidden)") else text.joinToString(" | ")
        line(
            command,
            if (reply == null) tr("no reply in %d ms", millis) else "${shown.ifEmpty { tr("(empty)") }}  ${millis}ms",
            if (problem) LineKind.PROBLEM else LineKind.NORMAL,
        )
    }

    /** The car answered and live data is starting. */
    @Synchronized
    fun connected(protocol: String, version: String?) {
        recording = null // the VIN and live data stay out of the file
        info = info.copy(
            adapter = LinkStep.OK, ecu = LinkStep.OK, protocol = protocol, version = version ?: info.version,
        )
        note(tr("Car answered: %s", protocol))
    }

    /** Called about once a second while reading sensors. */
    @Synchronized
    fun rate(perSecond: Float) {
        rateSum += perSecond
        rateCount++
        info = info.copy(
            revision = info.revision + 1,
            rate = perSecond, maxRate = maxOf(info.maxRate, perSecond), averageRate = (rateSum / rateCount).toFloat(),
        )
    }

    @Synchronized
    fun failed(error: Throwable) {
        recording = null
        val noCar = error is EcuNotRespondingException
        info = info.copy(
            adapter = if (noCar) LinkStep.OK else LinkStep.FAILED,
            closed = noCar,
            ecu = if (noCar) LinkStep.FAILED else LinkStep.IDLE,
            protocol = null, rate = 0f,
        )
        note(if (noCar) tr("The car didn't answer on any protocol") else tr("Link failed: %s", error.message), LineKind.PROBLEM)
    }

    /** The user disconnected or cancelled. */
    @Synchronized
    fun stopped() {
        recording = null
        if (info.adapter == LinkStep.IDLE || info.closed || info.adapter == LinkStep.FAILED) return
        info = info.copy(adapter = LinkStep.IDLE, ecu = LinkStep.IDLE, protocol = null, rate = 0f)
        note(tr("Disconnected"))
    }

    private fun note(text: String, kind: LineKind = LineKind.NOTE) = line(null, text, kind)

    private fun line(command: String?, text: String, kind: LineKind) {
        lines.addLast(TerminalLine(nextId++, (clock() - start) / 1000.0, command, text, kind))
        if (lines.size > MAX_LINES) lines.removeFirst()
        info = info.copy(revision = info.revision + 1)
    }

    companion object {
        const val MAX_LINES = 300

        private val PROBLEMS = listOf(
            "ERROR", "UNABLE TO CONNECT", "NO DATA", "STOPPED", "BUFFER FULL", "BUS BUSY", "ACT ALERT", "LV RESET", "LP ALERT",
        )
    }
}
