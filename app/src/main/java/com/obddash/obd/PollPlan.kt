package com.obddash.obd

/**
 * Decides which sensor to ask for next, one request at a time.
 *
 * RPM and speed are compared with the car's own dials, so they take two of every three requests.
 * On an older car (about 4 replies a second) that refreshes them in under a second. The third
 * request goes round the other sensors: the ones that change quickly more often than the rest.
 */
class PollPlan(pids: Set<Pid>, rawCodes: List<Int>) {
    private class Group(val codes: List<Int>) {
        private var index = 0
        fun next() = codes[index++ % codes.size]
    }

    private val fast = pids.filter { it.fast }.map { it.code }
    private val lively = Group(pids.filter { it in LIVELY }.map { it.code })
    private val dashboard = Group(pids.filter { it.dashboard && !it.fast && it !in LIVELY }.map { it.code })
    private val background = Group((pids.filter { !it.dashboard }.map { it.code } + rawCodes).sorted())

    /** Whose turn the third request is; a group with no sensors gives up its turns. */
    private val turns = listOf(lively, dashboard, lively, dashboard, background).filter { it.codes.isNotEmpty() }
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
        /** Throttle follows the driver's foot, and the fuel estimate adds up the air flow. */
        val LIVELY = setOf(Pid.THROTTLE, Pid.MAF)
    }
}
