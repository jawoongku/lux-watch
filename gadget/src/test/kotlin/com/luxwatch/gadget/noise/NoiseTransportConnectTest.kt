package com.luxwatch.gadget.noise

import kotlinx.coroutines.runBlocking
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class NoiseTransportConnectTest {
    private class FakeSocket(private val req: Request) : WebSocket {
        var cancelled = false
        override fun request() = req
        override fun queueSize() = 0L
        override fun send(text: String) = true
        override fun send(bytes: ByteString) = true
        override fun close(code: Int, reason: String?) = true
        override fun cancel() { cancelled = true }
    }
    @Test fun connectionFailureUnblocksWithoutWaitingForTimeout() = runBlocking {
        lateinit var socket: FakeSocket
        val factory = WebSocket.Factory { req, listener ->
            FakeSocket(req).also { socket = it; listener.onFailure(it, IOException("synthetic connection failure"), null) }
        }
        val transport = NoiseTransport(factory, handshakeTimeoutMs = 5000)
        val error = runCatching { transport.connect("example.invalid", "test-1", "synthetic") }.exceptionOrNull()
        assertTrue(error is NoiseTransport.TransportError)
        assertEquals("Noise handshake failed", error?.message)
        assertTrue(socket.cancelled)
    }
    @Test fun stalledHandshakeHasBoundedTimeoutAndCancelsSocket() = runBlocking {
        lateinit var socket: FakeSocket
        val factory = WebSocket.Factory { req, _ -> FakeSocket(req).also { socket = it } }
        val transport = NoiseTransport(factory, handshakeTimeoutMs = 100)
        val error = runCatching { transport.connect("example.invalid", "test-1", "synthetic") }.exceptionOrNull()
        assertTrue(error is NoiseTransport.TransportError)
        assertEquals("Noise handshake timed out", error?.message)
        assertTrue(socket.cancelled)
    }
}
