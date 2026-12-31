package com.obddash.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PollPlanTest {
    /** What an older K-line car reports: no air flow sensor, a dozen background sensors. */
    private val pids = setOf(
        Pid.RPM, Pid.SPEED, Pid.THROTTLE, Pid.LOAD, Pid.COOLANT, Pid.INTAKE_TEMP, Pid.MAP, Pid.TIMING,
        Pid.STFT_B1, Pid.LTFT_B1, Pid.O2_1, Pid.O2_2, Pid.DISTANCE_MIL_ON,
    )

    @Test
    fun `rpm and speed come round every three requests`() {
        val plan = PollPlan(pids, listOf(0x01, 0x03))
        val order = List(300) { plan.next() }
        assertTrue(order.chunked(3).all { it[0] == Pid.RPM.code && it[1] == Pid.SPEED.code })
    }

    @Test
    fun `without air flow the fuel estimate's sensors go ahead of the rest`() {
        val plan = PollPlan(pids, listOf(0x01, 0x03))
        val counts = List(630) { plan.next()!! }.groupingBy { it }.eachCount()
        assertEquals(pids.map { it.code }.toSet() + setOf(0x01, 0x03), counts.keys)
        for (code in listOf(Pid.THROTTLE.code, Pid.MAP.code, 0x03)) assertEquals(40, counts[code])
        assertEquals(15, counts[Pid.COOLANT.code])
    }

    @Test
    fun `with air flow throttle and air flow go ahead of the rest`() {
        val plan = PollPlan(pids + Pid.MAF, listOf(0x01, 0x03))
        val counts = List(600) { plan.next()!! }.groupingBy { it }.eachCount()
        assertEquals((pids + Pid.MAF).map { it.code }.toSet() + setOf(0x01, 0x03), counts.keys)
        for (code in listOf(Pid.THROTTLE.code, Pid.MAF.code)) assertEquals(40, counts[code])
        assertEquals(16, counts[Pid.MAP.code])
    }

    @Test
    fun `fuel rate replaces the readings it makes unnecessary`() {
        val plan = PollPlan(pids + Pid.FUEL_RATE + Pid.COMMANDED_LAMBDA, listOf(0x01, 0x03))
        val counts = List(600) { plan.next()!! }.groupingBy { it }.eachCount()
        assertEquals((pids + Pid.FUEL_RATE + Pid.COMMANDED_LAMBDA).map { it.code }.toSet() + setOf(0x01, 0x03), counts.keys)
        for (code in listOf(Pid.THROTTLE.code, Pid.FUEL_RATE.code)) assertEquals(40, counts[code])
        assertTrue(counts[0x03]!! < 10 && counts[Pid.COMMANDED_LAMBDA.code]!! < 10)
    }

    @Test
    fun `works with whatever the car offers`() {
        assertNull(PollPlan(emptySet(), emptyList()).next())
        assertEquals(List(3) { 0x0C }, PollPlan(setOf(Pid.RPM), emptyList()).let { p -> List(3) { p.next() } })
        assertEquals(listOf(1, 3, 1), PollPlan(emptySet(), listOf(3, 1)).let { p -> List(3) { p.next() } })
    }
}
