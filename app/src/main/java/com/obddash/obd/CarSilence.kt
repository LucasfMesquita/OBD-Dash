package com.obddash.obd

/**
 * Notices when the car stops answering while the adapter still does, which is what happens when
 * the ignition is turned off. Times are in milliseconds, from any clock that only goes forward.
 */
class CarSilence(private val limitMs: Long) {

    private var lastAnswer = 0L

    /** The car has been quiet for longer than the limit and hasn't answered since. */
    var silent = false
        private set

    /** The car answered. Returns true if that ends a silence. */
    fun answered(now: Long): Boolean {
        val wasSilent = silent
        lastAnswer = now
        silent = false
        return wasSilent
    }

    /** A request went unanswered. Returns true once per silence, when it passes the limit. */
    fun missed(now: Long): Boolean {
        if (silent || now - lastAnswer <= limitMs) return false
        silent = true
        return true
    }
}
