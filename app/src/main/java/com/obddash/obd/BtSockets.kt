package com.obddash.obd

import com.obddash.tr
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/** The ways to open an RFCOMM link. Which one works depends on the adapter and the phone. */
enum class SocketMode(val label: String) {
    INSECURE("Insecure"),
    SECURE("Secure"),

    /** Skips the service lookup; many clones don't advertise SPP properly but listen on channel 1. */
    CHANNEL_1("Channel 1");

    companion object {
        /** Every mode once per round, starting with the one that worked last time. */
        fun ladder(preferred: SocketMode?, rounds: Int): List<SocketMode> {
            val order = listOfNotNull(preferred) + entries.filter { it != preferred }
            return List(rounds) { order }.flatten()
        }
    }
}

internal object BtSockets {
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    /** BluetoothSocket.connect() has no timeout of its own and can hang on a confused adapter. */
    private const val CONNECT_TIMEOUT_MS = 12_000L

    /**
     * Opens one socket. If connect() hangs, or the coroutine is cancelled while it blocks, the
     * socket is closed from another thread, which makes connect() throw. A socket left half-open
     * would keep the adapter busy: most accept a single connection.
     */
    @SuppressLint("MissingPermission")
    suspend fun open(device: BluetoothDevice, mode: SocketMode): BluetoothSocket {
        val socket = create(device, mode)
        try {
            withContext(Dispatchers.IO) { connect(socket) }
        } catch (t: Throwable) { // includes a cancellation that arrives just after connecting
            runCatching { socket.close() }
            throw t
        }
        return socket
    }

    @SuppressLint("MissingPermission")
    private suspend fun connect(socket: BluetoothSocket) {
        val connected = AtomicBoolean(false)
        coroutineScope {
            val watchdog = launch(start = CoroutineStart.UNDISPATCHED) {
                try {
                    delay(CONNECT_TIMEOUT_MS)
                } finally {
                    if (!connected.get()) runCatching { socket.close() }
                }
            }
            try {
                socket.connect()
                connected.set(true)
            } finally {
                watchdog.cancel()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun create(device: BluetoothDevice, mode: SocketMode): BluetoothSocket = when (mode) {
        SocketMode.INSECURE -> device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
        SocketMode.SECURE -> device.createRfcommSocketToServiceRecord(SPP_UUID)
        SocketMode.CHANNEL_1 -> try {
            device.javaClass
                .getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                .invoke(device, 1) as BluetoothSocket
        } catch (e: ReflectiveOperationException) {
            throw IOException(tr("Channel 1 isn't available on this phone"), e)
        }
    }
}
