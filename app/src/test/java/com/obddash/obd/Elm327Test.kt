package com.obddash.obd

import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.LinkedBlockingQueue

class Elm327Test {

    /** An adapter that answers each command with [answer]; null means it stays silent. */
    private class FakeAdapter(private val answer: FakeAdapter.(String) -> String?) {
        val commands = mutableListOf<String>()
        val trace = ConnectionTrace()
        val monitor = LinkMonitor().apply { begin("Fake", false, trace) }
        private val bytes = LinkedBlockingQueue<Int>()
        private val line = StringBuilder()

        fun reply(text: String) = "$text\r\r>".forEach { bytes.put(it.code) }

        val input = object : InputStream() {
            override fun read(): Int = bytes.take()
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                val first = read()
                if (first < 0) return -1
                b[off] = first.toByte()
                return 1
            }
        }
        val output = object : OutputStream() {
            override fun write(b: Int) {
                if (b.toChar() != '\r') {
                    line.append(b.toChar())
                    return
                }
                val command = line.toString().trim()
                line.setLength(0)
                commands += command
                answer(command)?.let(::reply)
            }
        }

        fun elm() = Elm327(input, output, SocketMode.INSECURE, monitor) { bytes.put(-1) }
    }

    private var open: Elm327? = null

    @After
    fun close() {
        open?.close()
    }

    private fun connect(fake: FakeAdapter) = fake.elm().also { open = it }

    private fun basics(command: String): String = when (command) {
        "ATZ", "ATWS", "ATI" -> "ELM327 v1.5"
        "ATDP" -> "AUTO, ISO 15765-4 (CAN 11/500)"
        "ATDPN" -> "A6"
        else -> "OK"
    }

    @Test
    fun `finds the protocol automatically`() = runBlocking {
        val fake = FakeAdapter { if (it == "0100") "SEARCHING...\r4100BE3EB811" else basics(it) }
        val elm = connect(fake)
        elm.reset()
        assertEquals("ISO 15765-4 (CAN 11/500)", elm.initialize())
        assertEquals("6", elm.protocolNumber)
        assertEquals("ELM327 v1.5", elm.version)
        assertTrue(elm.isCan)
        assertFalse("ATWS" in fake.commands)
    }

    @Test
    fun `tries the last protocol first`() = runBlocking {
        val fake = FakeAdapter { if (it == "0100") "4100BE3EB811" else basics(it) }
        connect(fake).initialize(lastProtocol = "6")
        assertTrue("ATSP6" in fake.commands)
        assertFalse("ATSP0" in fake.commands)
    }

    @Test
    fun `resets again when the first reset gets no reply`() = runBlocking {
        val fake = FakeAdapter { c -> if (c == "ATZ" && commands.size == 1) null else basics(c) }
        connect(fake).reset()
        assertEquals(listOf("ATZ", "ATZ"), fake.commands)
    }

    @Test
    fun `falls back to each protocol when automatic search fails`() = runBlocking {
        val fake = FakeAdapter { c ->
            when (c) {
                "0100" -> if (commands.last { it.startsWith("ATSP") } == "ATSP5") "4100BE3EB811" else "UNABLE TO CONNECT"
                "ATDPN" -> "?" // some clones don't know it
                "ATDP" -> "ISO 14230-4 (KWP FAST)"
                else -> basics(c)
            }
        }
        val elm = connect(fake)
        elm.initialize()
        assertEquals("5", elm.protocolNumber)
        assertFalse(elm.isCan)
        assertTrue("ATWS" in fake.commands)
    }

    @Test
    fun `a chosen protocol is the only one tried`() {
        val fake = FakeAdapter { if (it == "0100") "UNABLE TO CONNECT" else basics(it) }
        val elm = connect(fake)
        val e = assertThrows(EcuNotRespondingException::class.java) {
            runBlocking { elm.initialize(lastProtocol = "5", only = ObdProtocol.CAN_29_500) }
        }
        assertEquals(setOf("ATSP7"), fake.commands.filter { it.startsWith("ATSP") }.toSet())
        assertTrue(e.message!!, "Only CAN 29-bit 500k was tried" in e.message!!)
    }

    @Test
    fun `reports a car that never answers`() {
        val elm = connect(FakeAdapter { if (it == "0100") "UNABLE TO CONNECT" else basics(it) })
        val e = assertThrows(EcuNotRespondingException::class.java) { runBlocking { elm.initialize() } }
        assertTrue(e.message!!, "Protocol 5: UNABLE TO CONNECT" in e.message!!)
    }

    @Test
    fun `a late reply is not taken for the next command's answer`() = runBlocking {
        val fake = FakeAdapter { if (it == "010C") null else "410D32" }
        val elm = connect(fake)
        assertEquals("", elm.send("010C", 100))
        fake.reply("410C1AF8")
        assertEquals("410D32", elm.send("010D"))
    }

    @Test
    fun `asks for the RPM when the car ignores 0100`() = runBlocking {
        val fake = FakeAdapter {
            when (it) {
                "0100" -> "NO DATA"
                "010C" -> "410C1AF8"
                else -> basics(it)
            }
        }
        connect(fake).initialize()
        assertFalse("ATWS" in fake.commands)
        assertTrue("0100 -> NO DATA\\r\\r" in fake.trace.toString())
    }

    @Test
    fun `a dropped link throws`() {
        val elm = connect(FakeAdapter { null })
        elm.close()
        assertThrows(IOException::class.java) { runBlocking { elm.send("0100") } }
    }

    @Test
    fun `the socket mode that worked last time goes first in every round`() {
        assertEquals(
            listOf(SocketMode.CHANNEL_1, SocketMode.INSECURE, SocketMode.SECURE),
            SocketMode.ladder(SocketMode.CHANNEL_1, 1),
        )
        assertEquals(6, SocketMode.ladder(null, 2).size)
    }
}
