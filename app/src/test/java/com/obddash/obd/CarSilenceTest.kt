package com.obddash.obd

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CarSilenceTest {

    private val silence = CarSilence(30_000).apply { answered(1_000) }

    @Test
    fun `reports the silence once, after the limit`() {
        assertFalse(silence.missed(2_000))
        assertFalse(silence.missed(31_000)) // exactly 30 s is not over the limit
        assertTrue(silence.missed(31_001))
        assertTrue(silence.silent)
        assertFalse(silence.missed(32_000))
        assertFalse(silence.missed(600_000))
    }

    @Test
    fun `an answer in between starts the count again`() {
        assertFalse(silence.missed(30_000))
        assertFalse(silence.answered(30_500))
        assertFalse(silence.missed(60_000))
        assertTrue(silence.missed(60_501))
    }

    @Test
    fun `the first answer after a silence is reported once, and a new silence can follow`() {
        assertTrue(silence.missed(40_000))
        assertTrue(silence.answered(90_000))
        assertFalse(silence.silent)
        assertFalse(silence.answered(90_300))
        assertFalse(silence.missed(120_000))
        assertTrue(silence.missed(120_301))
    }
}
