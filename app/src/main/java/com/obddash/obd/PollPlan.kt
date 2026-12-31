package com.obddash.obd

/**
 * Decides which sensor to ask for next, one request at a time.
 *
 * RPM and speed are compared with the car's own dials, so they take two of every three requests.
 * On an older car (about 4 replies a second) that refreshes them in under a second. The third
 * request goes round the other sensors: the ones that change quickly more often than the rest.
 * The readings behind the fuel estimate join the quick ones, which then get more turns: the fuel
 * rate if the car reports it; otherwise the mixture and, without an air flow sensor, manifold
 * pressure and the fuel system status.
 */
class PollPlan(pids: Set<Pid>, rawCodes: List<Int>) {
    private class Group(val codes: List<Int>) {
        private var index = 0
        fun next() = codes[index++ % codes.size]
    }

    private val livelyCodes: List<Int> = buildList {
        val fromPressure = Pid.MAF !in pids && Pid.MAP in pids
        add(Pid.THROTTLE.code)
        if (Pid.FUEL_RATE in pids) {
            add(Pid.FUEL_RATE.code)
        } else {
            add(if (fromPressure) Pid.MAP.code else Pid.MAF.code)
            add(Pid.COMMANDED_LAMBDA.code)
            if (fromPressure) add(FUEL_STATUS)
        }
    }.filter { code -> code in rawCodes || pids.any { it.code == code } }

    private val fast = pids.filter { it.fast }.map { it.code }
    private val lively = Group(livelyCodes)
    private val dashboard = Group(pids.filter { it.dashboard && !it.fast }.map { it.code } - livelyCodes.toSet())
    private val background =
        Group(((pids.filter { !it.dashboard }.map { it.code } + rawCodes) - livelyCodes.toSet()).sorted())

    /** Whose turn the third request is; a group with no sensors gives up its turns. */
    private val turns =
        (if (livelyCodes.size > 2) listOf(lively, dashboard, lively, lively, dashboard, lively, background)
        else listOf(lively, dashboard, lively, dashboard, background))
            .filter { it.codes.isNotEmpty() }
    private val length = fast.size + if (turns.isEmpty()) 0 else 1
    private var step = 0
    private var turn = 0

    /** The PID to read now, or null if the car offers none. */
    fun next(): Int? {
        if (length == 0) return null
        val i = step++ % length
        return if (i < fast.size) fast[i] else turns[turn++ % turns.size].next()
    }

    private companion object {
        /** Tells when the injectors close while the car slows down. */
        const val FUEL_STATUS = 0x03
    }
}
