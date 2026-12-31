package com.obddash

import com.obddash.obd.Pid
import com.obddash.trips.Trip
import com.obddash.trips.TripLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FuelEstimateTest {
    private val flex = Profile(fuel = FuelType.FLEX, engineLitres = "1.6", tankLitres = "50")
    private fun readings(rpm: Float, kPa: Float, intakeC: Float = 40f) =
        mapOf(Pid.RPM to rpm, Pid.MAP to kPa, Pid.INTAKE_TEMP to intakeC)

    @Test
    fun `estimates from manifold pressure when there is no air flow sensor`() {
        // Worked by hand: 1.6 L at 2500 rpm, 45 kPa and 40 °C takes in 11.4 g/s of air.
        assertEquals(11.42, FuelEstimate.airGramsPerSecond(2500f, 45f, 40f, 1.6), 0.02)
        assertEquals(4.21, FuelEstimate.litersPerHour(readings(2500f, 45f), "02 00", flex)!!, 0.02)
        assertEquals(0.0, FuelEstimate.litersPerHour(readings(0f, 101f), null, flex)!!, 0.0)
    }

    @Test
    fun `ethanol takes about 44 percent more litres and mixes fall in between`() {
        fun rate(percent: String) =
            FuelEstimate.litersPerHour(readings(2500f, 45f), null, flex.copy(ethanolPercent = percent))!!
        assertEquals(1.44, rate("100") / rate("0"), 0.01)
        assertTrue(rate("50") > rate("0") && rate("50") < rate("100"))
        assertEquals(rate("0"), rate(""), 0.0)
    }

    @Test
    fun `no fuel while slowing down in gear`() {
        assertEquals(0.0, FuelEstimate.litersPerHour(readings(2200f, 25f), "04 00", flex)!!, 0.0)
        // The same code at full load, or an idling engine, still burns fuel.
        assertTrue(FuelEstimate.litersPerHour(readings(4500f, 95f), "04 00", flex)!! > 0)
        assertTrue(FuelEstimate.litersPerHour(readings(800f, 30f), "04 00", flex)!! > 0)
        assertFalse(FuelEstimate.fuelCut("02 00", 2200f, 25f))
        assertFalse(FuelEstimate.fuelCut(null, 2200f, 25f))
    }

    @Test
    fun `air flow sensor comes first and keeps working without an engine size`() {
        val petrol = Profile()
        val withMaf = readings(2500f, 45f) + (Pid.MAF to 10f)
        assertEquals(10 * 3600 / 14.7 / 745.0, FuelEstimate.litersPerHour(withMaf, null, petrol)!!, 1e-6)
        assertNull(FuelEstimate.litersPerHour(readings(2500f, 45f), null, petrol))
        assertNull(FuelEstimate.litersPerHour(readings(2500f, 45f) - Pid.INTAKE_TEMP, null, flex))
        assertNull(FuelEstimate.litersPerHour(readings(2500f, 45f), null, flex.copy(fuel = FuelType.DIESEL)))
    }

    @Test
    fun `fuel rate reported by the car comes before any calculation`() {
        val values = readings(2500f, 45f) + (Pid.MAF to 10f) + (Pid.FUEL_RATE to 5f)
        assertEquals(5.0, FuelEstimate.litersPerHour(values, null, flex)!!, 1e-6)
        assertEquals(5.5, FuelEstimate.litersPerHour(values, null, flex.copy(fuelCorrection = "1.1"))!!, 1e-6)
        assertTrue(FuelEstimate.possible(setOf(Pid.FUEL_RATE), Profile(fuel = FuelType.DIESEL)))
    }

    @Test
    fun `ethanol reported by a flex car replaces the typed mix`() {
        val typed = flex.copy(ethanolPercent = "50")
        fun rate(profile: Profile, reported: Float?) = FuelEstimate.litersPerHour(
            if (reported == null) readings(2500f, 45f) else readings(2500f, 45f) + (Pid.ETHANOL to reported), null, profile,
        )!!
        assertEquals(rate(flex, null), rate(typed, 30f), 1e-6) // just pump petrol
        assertEquals(rate(flex.copy(ethanolPercent = "100"), null), rate(typed, 100f), 1e-6)
        assertEquals(rate(typed, null), rate(typed, 0f), 0.0) // not worked out yet
        val petrol = typed.copy(fuel = FuelType.PETROL)
        assertEquals(rate(petrol, null), rate(petrol, 100f), 0.0)
    }

    @Test
    fun `a richer mixture burns more fuel`() {
        fun rate(lambda: Float, profile: Profile = flex) =
            FuelEstimate.litersPerHour(readings(4500f, 95f) + (Pid.COMMANDED_LAMBDA to lambda), null, profile)!!
        val normal = FuelEstimate.litersPerHour(readings(4500f, 95f), null, flex)!!
        assertEquals(normal / 0.8, rate(0.8f), 1e-4)
        assertEquals(normal, rate(0f), 0.0)
        assertEquals(normal, rate(1.99f), 0.0)
    }

    @Test
    fun `possible needs air flow or pressure with an engine size`() {
        val pressure = setOf(Pid.RPM, Pid.MAP, Pid.INTAKE_TEMP)
        assertTrue(FuelEstimate.possible(pressure, flex))
        assertFalse(FuelEstimate.possible(pressure, flex.copy(engineLitres = "")))
        assertFalse(FuelEstimate.possible(pressure - Pid.MAP, flex))
        assertTrue(FuelEstimate.possible(setOf(Pid.MAF), Profile()))
    }

    // --- Full tanks

    private fun trip(id: Long, km: Double, litres: Double?, demo: Boolean = false) =
        Trip(id, id + 1000, km, 60, 80f, 3000f, litres, demo)

    @Test
    fun `first full tank only sets the mix`() {
        val r = FillUp(0.0, 25.0, 300.0).apply(flex, listOf(trip(5, 100.0, 10.0)), 1000, null)
        assertEquals("50", r.profile.ethanolPercent)
        assertEquals("", r.profile.fuelCorrection)
        assertEquals(1000L, r.profile.lastFillMs)
    }

    @Test
    fun `next full tank corrects the estimate per km`() {
        val before = flex.copy(lastFillMs = 1000, fuelCorrection = "1.10", ethanolPercent = "100")
        // The app recorded 200 of the 400 km, at 10 km/L; the pump says 8 km/L.
        val trips = listOf(
            trip(500, 100.0, 50.0), trip(2000, 200.0, 20.0), trip(3000, 100.0, null),
            trip(4000, 100.0, 90.0, demo = true), trip(9000, 5.0, 4.0),
        )
        val r = FillUp(50.0, 0.0, 400.0).apply(before, trips, 9500, recordingId = 9000)
        assertEquals(1.10 * 10 / 8, r.profile.fuelCorrectionValue, 0.006)
        assertEquals("0", r.profile.ethanolPercent)
        assertEquals(8999L, r.profile.lastFillMs) // the trip still running counts for the new tank
    }

    @Test
    fun `bad or missing figures leave the correction alone`() {
        val before = flex.copy(lastFillMs = 1000, fuelCorrection = "1.10")
        val trips = listOf(trip(2000, 200.0, 20.0))
        assertEquals(before, FillUp(0.0, 0.0, 400.0).apply(before, trips, 9500, null).profile)
        for (r in listOf(
            FillUp(40.0, 0.0, null).apply(before, trips, 9500, null),
            FillUp(40.0, 0.0, 40.0).apply(before, trips, 9500, null),
            FillUp(40.0, 0.0, 400.0).apply(before, listOf(trip(2000, 10.0, 1.0)), 9500, null),
        )) {
            assertEquals("1.10", r.profile.fuelCorrection)
            assertEquals(9500L, r.profile.lastFillMs)
        }
    }

    @Test
    fun `log keeps the fuel flow and still reads older files`() {
        val file = File.createTempFile("trip", ".csv")
        try {
            val old = "2026-12-31 10:00:00,%d,50.0,2000.0,20.0,30.0,90.0,40.0,,,14.10,,"
            file.writeText("header\n" + old.format(1) + "\n" + old.format(2) + ",45.0,4.21\n")
            val log = TripLog.read(file)
            assertNotNull(log)
            assertTrue(log!!.fuelRate[0].isNaN())
            assertEquals(4.21f, log.fuelRate[1], 0.001f)
        } finally {
            file.delete()
        }
    }
}
