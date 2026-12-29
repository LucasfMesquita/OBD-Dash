package com.obddash.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LinkMonitorTest {
    private val trace = ConnectionTrace()
    private val monitor = LinkMonitor().apply { begin("OBDII", reconnecting = false, trace) }

    private fun reachAdapter() {
        monitor.bluetooth(SocketMode.INSECURE)
        monitor.exchange("ATZ", "\r\rELM327 v1.5\r\r", 900)
        monitor.exchange("ATRV", "12.4V\r\r", 40)
        monitor.exchange("ATSP0", "OK\r\r", 40)
    }

    @Test
    fun `follows a connection that works`() {
        assertEquals(LinkStep.BUSY, monitor.snapshot().adapter)
        reachAdapter()
        with(monitor.snapshot()) {
            assertEquals(LinkStep.OK, adapter)
            assertEquals(LinkStep.BUSY, ecu)
            assertEquals("Trying: Automatic", protocol)
            assertEquals("ELM327 v1.5", version)
            assertEquals(12.4f, voltage!!, 0.01f)
        }
        monitor.exchange("0100", "SEARCHING...\r4100BE3EB811\r\r", 3000)
        monitor.connected("ISO 15765-4 (CAN 11/500)", "ELM327 v1.5")
        monitor.rate(10f)
        monitor.rate(20f)
        with(monitor.snapshot()) {
            assertEquals(LinkStep.OK, ecu)
            assertEquals("ISO 15765-4 (CAN 11/500)", protocol)
            assertEquals(20f, maxRate, 0.01f)
            assertEquals(15f, averageRate, 0.01f)
            assertEquals(0, errors)
        }
    }

    @Test
    fun `shows that the adapter was reached when only the car is silent`() {
        reachAdapter()
        monitor.exchange("0100", "UNABLE TO CONNECT\r\r", 3000)
        monitor.exchange("0100", null, 6000)
        monitor.failed(EcuNotRespondingException(""))
        with(monitor.snapshot()) {
            assertEquals(LinkStep.OK, adapter)
            assertTrue(closed)
            assertEquals(LinkStep.FAILED, ecu)
            assertEquals(1, errors)
            assertEquals(1, silent)
        }
        val before = monitor.revision
        monitor.stopped() // keeps the result on screen
        assertEquals(before, monitor.revision)
    }

    @Test
    fun `an adapter that can't be reached is a failure`() {
        monitor.bluetooth(SocketMode.INSECURE, "read failed")
        monitor.failed(IOException("gone"))
        assertEquals(LinkStep.FAILED, monitor.snapshot().adapter)
        assertEquals(LinkStep.IDLE, monitor.snapshot().ecu)
    }

    @Test
    fun `keeps the VIN off the screen and live data out of the file`() {
        reachAdapter()
        monitor.connected("CAN", null)
        monitor.exchange("0902", "014\r0: 490201314731\r1: 4A433534343452\r\r", 80)
        assertTrue(monitor.snapshot().lines.none { "4A43" in it.text })
        assertFalse("0902" in trace.toString())
        assertTrue("ATRV -> 12.4V" in trace.toString())
    }

    @Test
    fun `keeps a limited number of lines`() {
        repeat(1000) { monitor.exchange("010C", "410C1AF8\r\r", 50) }
        assertEquals(LinkMonitor.MAX_LINES, monitor.snapshot().lines.size)
        assertEquals(50, monitor.snapshot().responseMs)
    }
}
