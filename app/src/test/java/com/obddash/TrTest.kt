package com.obddash

import com.obddash.obd.DtcParser
import com.obddash.obd.ObdProtocol
import com.obddash.obd.Pid
import com.obddash.obd.Readiness
import com.obddash.obd.SocketMode
import com.obddash.trips.DrivingEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class TrTest {
    private val before = Locale.getDefault()

    @After
    fun restore() = Locale.setDefault(before)

    private val sources = File("src/main/java/com/obddash").walk().filter { it.extension == "kt" }.toList()

    @Test
    fun `follows the phone's language`() {
        Locale.setDefault(Locale("pt", "BR"))
        assertEquals("Viagens", tr("Trips"))
        assertEquals("Olá, Ana", tr("Hi, %s", "Ana"))
        assertEquals("Not in the list", tr("Not in the list"))
        Locale.setDefault(Locale.US)
        assertEquals("Trips", tr("Trips"))
    }

    @Test
    fun `the language in Profile wins over the phone's`() {
        val brazil = Locale("pt", "BR")
        useLanguage(AppLanguage.ENGLISH, brazil)
        assertEquals("Trips", tr("Trips"))
        assertEquals("1.5", "%.1f".format(1.5))
        useLanguage(AppLanguage.PORTUGUESE, Locale.US)
        assertEquals("Viagens", tr("Trips"))
        assertEquals("1,5", "%.1f".format(1.5))
        useLanguage(AppLanguage.SYSTEM, Locale.US)
        assertEquals("Trips", tr("Trips"))
        useLanguage(AppLanguage.SYSTEM, brazil)
        assertEquals("Viagens", tr("Trips"))
    }

    @Test
    fun `every text on screen is translated`() {
        val literal = "\"(?:[^\"\\\\\\n]|\\\\.)*\""
        val call = Regex("\\btr\\(\\s*($literal(?:\\s*\\+\\s*$literal)*)")
        val used = sources.filter { it.name != "Tr.kt" }.flatMap { file ->
            call.findAll(file.readText()).map { m ->
                Regex(literal).findAll(m.groupValues[1]).joinToString("") { it.value.drop(1).dropLast(1) }
                    .replace("\\\"", "\"").replace("\\n", "\n")
            }
        }
        assertTrue("found only ${used.size}", used.size > 300)
        assertEquals(emptyList<String>(), used.filter { it !in PORTUGUESE }.distinct())
    }

    @Test
    fun `labels and trouble codes are translated`() {
        val codes = Regex("put\\(\"([PCBU][0-9A-F]{4})\"").findAll(sources.first { it.name == "Dtc.kt" }.readText())
            .map { it.groupValues[1] }.toList() +
            (1..8).flatMap { listOf("P020$it", "P030$it", "P035$it") } +
            "0123456789A".flatMap { listOf("P0${it}FF", "P2${it}FF") } + listOf("P0BFF", "P1234", "C0123", "B0123", "U0999", "X")
        val labels = Pid.entries.map { it.label } + Pid.rawNames.values + ObdProtocol.entries.map { it.label } +
            SocketMode.entries.map { it.label } + FuelType.entries.map { it.label } + CarTheme.entries.map { it.label } +
            AppTheme.entries.map { it.label } + AppLanguage.SYSTEM.label + DrivingEvent.Kind.entries.map { it.label } +
            listOf("Smooth", "Good", "Fair", "Rough", "Week", "Month", "Year", "All", "Live", "Sensors", "Codes", "Trips", "Adapter") +
            listOf(0x07, 0x0F).flatMap { b -> Readiness.parse(listOf(intArrayOf(0x81, b, 0xFF, 0xFF)))!!.monitors.map { it.name } } +
            codes.map { DtcParser.describe(it) }
        val names = setOf("ISO 9141-2", "J1850 PWM", "J1850 VPW")
        assertEquals(emptyList<String>(), labels.filter { it !in PORTUGUESE && it !in names }.distinct())
    }

    @Test
    fun `translations take the same values as the English`() {
        val value = Regex("%(?:[-,0-9.]*[a-zA-Z]|%)")
        val different = PORTUGUESE.filter { (en, pt) ->
            value.findAll(en).map { it.value }.toList() != value.findAll(pt).map { it.value }.toList()
        }
        assertEquals(emptyMap<String, String>(), different.filterKeys { "(%)" !in it && "20% of" !in it && "0% is" !in it })
    }

    @Test
    fun `costs are in reais unless another currency is set`() {
        assertEquals("R$", Profile().currencySymbol)
        assertEquals("€", Profile(currency = "€").currencySymbol)
    }
}
