package com.obddash.obd

/**
 * What was said to the adapter while connecting, with the time of each line. Saved to a file so a
 * failed connection can be diagnosed later: the phone's own log is overwritten within minutes.
 */
class ConnectionTrace(private val clock: () -> Long = System::currentTimeMillis) {
    private val start = clock()
    private val text = StringBuilder()

    @Synchronized
    fun add(line: String) {
        if (text.length > MAX_CHARS) return
        text.append("%7.2f  ".format((clock() - start) / 1000.0)).append(line).append('\n')
    }

    @Synchronized
    override fun toString() = text.toString()

    companion object {
        private const val MAX_CHARS = 100_000

        /** Shows line breaks and other control characters. */
        fun visible(raw: String): String = buildString {
            for (c in raw) when {
                c == '\r' -> append("\\r")
                c == '\n' -> append("\\n")
                c < ' ' || c > '~' -> append("<%02X>".format(c.code))
                else -> append(c)
            }
        }
    }
}
