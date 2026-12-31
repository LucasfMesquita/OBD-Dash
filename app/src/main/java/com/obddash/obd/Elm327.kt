package com.obddash.obd

import com.obddash.tr
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlin.concurrent.thread

/** [details] says what the adapter reported for each protocol. */
class EcuNotRespondingException(details: String) : IOException(
    tr("The adapter is connected, but the car didn't answer. Turn the ignition ON (or start the engine) and try again.") +
        "\n\n$details"
)

/** No way of opening the Bluetooth link worked; the message lists what each attempt reported. */
class AdapterUnreachableException(message: String) : IOException(message)

/** Talks to an ELM327-compatible adapter over a serial link (normally a Bluetooth SPP socket). */
class Elm327 internal constructor(
    private val input: InputStream,
    private val output: OutputStream,
    /** How the Bluetooth link was opened, so the same way can be tried first next time. */
    val socketMode: SocketMode? = null,
    private val listener: LinkListener? = null,
    private val link: Closeable,
) : Closeable {

    private val lock = Mutex()

    /**
     * Complete replies (everything up to each '>' prompt), produced by [reader].
     * Closed with an IOException when the link dies, which makes [send] throw.
     */
    private val replies = Channel<String>(Channel.UNLIMITED)

    /**
     * Blocking reader on its own thread. It sleeps inside read() until bytes arrive, so waiting
     * for the adapter costs no CPU. (The previous approach polled available() every 4 ms, which
     * used enough CPU in the background for Android to kill the app mid-trip.)
     */
    private val reader = thread(isDaemon = true, name = "elm327-reader") {
        val buf = ByteArray(256)
        val sb = StringBuilder()
        var error: IOException = IOException(tr("Adapter closed the connection"))
        try {
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                for (i in 0 until n) {
                    val c = (buf[i].toInt() and 0xFF).toChar()
                    if (c == '>') {
                        replies.trySend(sb.toString())
                        sb.setLength(0)
                    } else if (c != '\u0000') { // some clones send stray NUL bytes
                        sb.append(c)
                    }
                }
            }
        } catch (e: IOException) {
            error = IOException(tr("Lost connection to the adapter"), e)
        } finally {
            replies.close(error)
        }
    }

    /** Commands in a row that got no reply at all; a silent adapter is treated as a dropped link. */
    private var consecutiveTimeouts = 0

    /** The last command timed out, so the adapter may still be working on it. */
    private var outOfStep = false

    /** Sends one command and returns everything up to the '>' prompt ("" on timeout). */
    suspend fun send(command: String, timeoutMs: Long = 1500): String = lock.withLock {
        if (outOfStep) {
            // Any character interrupts a busy ELM327, and an idle one ignores a space. Waiting for
            // the prompt here stops the late reply from being taken as the answer to this command.
            write(" ")
            withTimeoutOrNull(RESYNC_MS) { replies.receive() }
            outOfStep = false
        }
        while (replies.tryReceive().isSuccess) Unit

        val sent = System.nanoTime()
        write("$command\r")

        val reply = withTimeoutOrNull(timeoutMs) { replies.receive() }
        listener?.exchange(command, reply, (System.nanoTime() - sent) / 1_000_000)
        if (reply == null) {
            outOfStep = true
            if (++consecutiveTimeouts >= MAX_SILENT_COMMANDS) {
                throw IOException(tr("The adapter stopped responding"))
            }
            return@withLock ""
        }
        consecutiveTimeouts = 0
        reply.replace("SEARCHING...", "").trim()
    }

    private suspend fun write(text: String) = withContext(Dispatchers.IO) {
        output.write(text.toByteArray(Charsets.US_ASCII))
        output.flush()
    }

    /** Resets the adapter. Clones can miss the first reset, so it's sent again if nothing comes back. */
    internal suspend fun reset() {
        repeat(RESET_ATTEMPTS) {
            if (send("ATZ", 4000).isNotEmpty()) {
                delay(RESET_SETTLE_MS)
                return
            }
        }
        throw IOException(tr("connected, but the adapter didn't reply"))
    }

    /**
     * Configures the adapter (already [reset]) and finds the car's protocol. Returns its name.
     *
     * Order: the protocol that worked last time, automatic search, then (when [thorough]) a warm
     * restart with adaptive timing off, automatic search again, and each protocol in turn.
     * With [only] set, no other protocol is tried.
     */
    suspend fun initialize(
        lastProtocol: String? = null,
        thorough: Boolean = true,
        only: ObdProtocol = ObdProtocol.AUTO,
    ): String {
        configure()
        version = send("ATI").lines().lastOrNull { it.isNotBlank() }?.trim()
        send("ATDPN")         // only for the log: the protocol the adapter had stored
        val voltage = send("ATRV")
        attempts.clear()
        val found = if (only != ObdProtocol.AUTO) {
            tryProtocol(only.number, CHOSEN_PROTOCOL_MS) || (thorough && recover(only))
        } else {
            (lastProtocol != null && tryProtocol(lastProtocol, SINGLE_PROTOCOL_MS)) ||
                tryProtocol("0", SEARCH_MS) ||
                (thorough && recover(only))
        }
        if (!found) {
            throw EcuNotRespondingException(
                "${version ?: tr("Unknown adapter")} · ${voltage.ifEmpty { tr("no voltage") }}\n" +
                    attempts.entries.joinToString("\n") { "${it.key}: ${it.value}" } +
                    if (only == ObdProtocol.AUTO) ""
                    else "\n" + tr("Only %s was tried. Choose Automatic on the Adapter tab to try them all.", tr(only.label))
            )
        }

        val name = send("ATDP").removePrefix("AUTO,").trim()
        // "A6" = protocol 6, found automatically. Some clones don't know ATDPN and answer "?".
        val number = Regex("^A?([1-9A-C])$").find(send("ATDPN").trim())?.groupValues?.get(1)
            ?: selected.takeIf { it != "0" }
        protocolNumber = number
        // Protocol numbers 6–9 (and A–C on STN chips) are CAN, which formats DTC replies differently.
        isCan = if (number != null) number in setOf("6", "7", "8", "9", "A", "B", "C") else "CAN" in name
        return name.ifEmpty { tr("Unknown protocol") }
    }

    private suspend fun configure() {
        send("ATE0")          // echo off
        send("ATL0")          // linefeeds off
        send("ATS0")          // spaces off
        send("ATH0")          // headers off
        send("ATAT1")         // adaptive timing
    }

    /** Selects a protocol and checks that the car answers on it. */
    private suspend fun tryProtocol(number: String, timeoutMs: Long, retry: Boolean = true): Boolean {
        selected = number
        if (number in K_LINE) delay(K_LINE_QUIET_MS)
        send("ATSP$number")
        if (carAnswers(timeoutMs)) return true
        if (!retry) return false
        delay(RETRY_PAUSE_MS)
        return carAnswers(timeoutMs) // the first request often only wakes the bus up
    }

    private suspend fun carAnswers(timeoutMs: Long): Boolean {
        val reply = send("0100", timeoutMs)
        attempts[if (selected == "0") tr("Auto") else tr("Protocol %s", selected)] = summary(reply)
        if (ObdParser.dataBytes(reply, 0x00).isNotEmpty()) return true
        // "NO DATA" means the bus works but nobody answered this request, so ask for the RPM instead.
        return "NO DATA" in reply && ObdParser.dataBytes(send("010C", timeoutMs), 0x0C).isNotEmpty()
    }

    /** What the adapter said for each protocol tried, for the error message. */
    private val attempts = LinkedHashMap<String, String>()

    private fun summary(reply: String): String =
        reply.split('\r', '\n').map { it.trim() }.lastOrNull { it.isNotEmpty() }?.take(40) ?: tr("no reply")

    private suspend fun recover(only: ObdProtocol): Boolean {
        send("ATWS", 4000)    // warm restart
        delay(K_LINE_QUIET_MS) // the first search may have ended on a K-line protocol
        configure()
        // Clones often get adaptive timing wrong and stop listening before the car has answered.
        send("ATAT0")
        send("ATSTFF")        // wait up to 1 s for the car
        val found = when (only) {
            ObdProtocol.AUTO -> tryProtocol("0", SEARCH_MS) ||
                PROTOCOL_ORDER.any { tryProtocol(it, SINGLE_PROTOCOL_MS, retry = false) } ||
                tryEngineEcuOnly()
            ObdProtocol.CAN_11_500 -> tryProtocol(only.number, CHOSEN_PROTOCOL_MS) || tryEngineEcuOnly()
            else -> tryProtocol(only.number, CHOSEN_PROTOCOL_MS)
        }
        if (!found) return false
        // Fixed timing makes every reading slow, so go back to adaptive if this car copes with it.
        send("ATAT1")
        if (!carAnswers(SINGLE_PROTOCOL_MS)) send("ATAT0")
        return true
    }

    /** Some cars ignore the broadcast address on 11-bit CAN but answer the engine ECU's own one. */
    private suspend fun tryEngineEcuOnly(): Boolean {
        send("ATSP6")
        send("ATSH7E0")
        selected = "6"
        return carAnswers(SINGLE_PROTOCOL_MS)
    }

    /** The protocol last selected with ATSP ("0" = automatic). */
    private var selected = "0"

    /** The car's protocol number once initialized, or null if the adapter couldn't tell. */
    var protocolNumber: String? = null
        private set

    var isCan: Boolean = true
        private set

    /** Adapter identification from ATI, e.g. "ELM327 v1.5". */
    var version: String? = null
        private set

    /** More than one ECU answers, so the adapter has to wait for all of them. */
    private var severalEcus = false

    /** The adapter understands "010C1": pass on the first reply without waiting for more. */
    private var firstReplyOnly = false
    private var quickMisses = 0
    private var quickFallbacks = 0

    /**
     * After each reply the adapter normally keeps listening in case another ECU answers too, which
     * takes a good part of every request on older protocols. When only one ECU answered
     * [supportedPids], this checks whether the adapter can be told to stop at the first reply.
     */
    suspend fun speedUp(probe: Int) {
        firstReplyOnly = !severalEcus && (1..2).all {
            ObdParser.dataBytes(send("01%02X1".format(probe)), probe).isNotEmpty()
        }
    }

    /** Reads a mode-01 PID and returns the adapter's reply. */
    suspend fun readSensor(code: Int): String {
        val command = "01%02X".format(code)
        val quick = firstReplyOnly && quickMisses < MAX_QUICK_MISSES
        val reply = send(if (quick) "${command}1" else command)
        val answered = ObdParser.dataBytes(reply, code).isNotEmpty()
        when {
            quick -> quickMisses = if (answered) 0 else quickMisses + 1
            // The normal form works where the quick one kept failing. That also happens when the
            // ignition comes back on, so it takes a few times before the quick form is dropped.
            firstReplyOnly && answered -> {
                quickMisses = 0
                if (++quickFallbacks >= MAX_QUICK_FALLBACKS) firstReplyOnly = false
            }
        }
        return reply
    }

    /** Check-engine light, stored code count and readiness monitors (mode 01 PID 01), merged across ECUs. */
    suspend fun readiness(): Readiness? = Readiness.parse(ObdParser.dataBytes(send("0101", 3000), 0x01))

    /** Reads trouble codes: mode 0x03 = stored, 0x07 = pending. */
    suspend fun readDtcs(mode: Int): List<String> =
        DtcParser.parse(send("%02X".format(mode), 6000), mode + 0x40, isCan)

    /** Mode 09 PID 02: the Vehicle Identification Number, or null if the car doesn't report it. */
    suspend fun readVin(): String? = ObdParser.vin(send("0902", 6000))

    /** Mode 04: clears stored codes and turns the check-engine light off. */
    suspend fun clearDtcs(): Boolean = send("04", 6000).replace(" ", "").contains("44")

    /** Returns the set of mode-01 PID numbers the car says it supports. */
    suspend fun supportedPids(): Set<Int> {
        val result = mutableSetOf<Int>()
        for (base in 0x00..0x60 step 0x20) {
            if (base != 0 && base !in result) break
            val reply = send("01%02X".format(base), 4000)
            if (ObdParser.dataBytes(reply, base).size > 1) severalEcus = true
            result += ObdParser.supported(reply, base)
        }
        return result
    }

    override fun close() {
        runCatching { link.close() }
    }

    companion object {
        private const val TAG = "Elm327"

        /** ~15 s of total silence (10 × 1.5 s timeouts) before giving up on the link. */
        private const val MAX_SILENT_COMMANDS = 10

        /** Quick requests in a row without an answer before trying the normal form. */
        private const val MAX_QUICK_MISSES = 3
        private const val MAX_QUICK_FALLBACKS = 3

        private const val RESYNC_MS = 700L
        private const val RESET_ATTEMPTS = 2
        private const val RESET_SETTLE_MS = 300L
        private const val RETRY_PAUSE_MS = 500L

        /** Automatic search tries every protocol; the 5-baud ones take several seconds each. */
        private const val SEARCH_MS = 20_000L
        private const val SINGLE_PROTOCOL_MS = 6_000L

        /** A protocol the user picked gets more time, since nothing else will be tried. */
        private const val CHOSEN_PROTOCOL_MS = 10_000L

        /** ISO 9141-2 and KWP: the car only accepts a new start after 5 s of silence on the line. */
        private val K_LINE = setOf("3", "4", "5")
        private const val K_LINE_QUIET_MS = 5_500L

        /** CAN first (most cars since about 2008), then KWP, ISO 9141-2 and J1850. */
        private val PROTOCOL_ORDER = listOf("6", "8", "7", "9", "5", "4", "3", "1", "2")

        /** Android needs a moment to release the previous socket before the next one can connect. */
        private const val FIRST_PAUSE_MS = 500L
        private const val NEXT_PAUSE_MS = 1_000L

        /**
         * Opens the link and resets the adapter, trying each [SocketMode] in turn. A link only
         * counts once the adapter has replied: some connect in a mode that carries no data.
         */
        @SuppressLint("MissingPermission")
        suspend fun connect(
            adapter: BluetoothAdapter,
            device: BluetoothDevice,
            preferred: SocketMode? = null,
            rounds: Int = 2,
            listener: LinkListener? = null,
            onAttempt: (attempt: Int, total: Int) -> Unit = { _, _ -> },
        ): Elm327 {
            // Discovery slows connections; cancelling needs BLUETOOTH_SCAN on 12+, so ignore failures.
            runCatching { adapter.cancelDiscovery() }
            val modes = SocketMode.ladder(preferred, rounds)
            val failures = LinkedHashMap<SocketMode, String>()
            modes.forEachIndexed { i, mode ->
                onAttempt(i + 1, modes.size)
                delay(if (i == 0) FIRST_PAUSE_MS else NEXT_PAUSE_MS)
                var elm: Elm327? = null
                try {
                    val socket = BtSockets.open(device, mode)
                    elm = Elm327(socket.inputStream, socket.outputStream, mode, listener, socket)
                    listener?.bluetooth(mode)
                    elm.reset()
                    return elm
                } catch (e: IOException) {
                    elm?.close()
                    currentCoroutineContext().ensureActive() // closing the socket to cancel also lands here
                    Log.w(TAG, "${mode.label} failed", e)
                    listener?.bluetooth(mode, e.message ?: e.javaClass.simpleName)
                    failures[mode] = e.message ?: e.javaClass.simpleName
                } catch (t: Throwable) { // cancelled, or permission denied
                    elm?.close()
                    throw t
                }
            }
            throw AdapterUnreachableException(failures.entries.joinToString("\n") { "${tr(it.key.label)}: ${it.value}" })
        }
    }
}
