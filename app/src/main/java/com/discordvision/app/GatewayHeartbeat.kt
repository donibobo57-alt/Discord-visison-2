package com.discordvision.app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.WebSocket
import org.json.JSONObject

class GatewayHeartbeat(
    private val socket: WebSocket,
    private val getSequence: () -> Long?
) {
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private var heartbeatJob: Job? = null

    fun start(intervalMillis: Long) {
        if (intervalMillis <= 0L) return

        stopHeartbeat()

        heartbeatJob = scope.launch {
            val jitter = (intervalMillis * Math.random()).toLong()
            delay(jitter)

            while (isActive) {
                sendHeartbeat()
                delay(intervalMillis)
            }
        }
    }

    fun sendHeartbeat() {
        val seq = getSequence()
        val payload = JSONObject()
            .put("op", 1)
            .put("d", seq ?: JSONObject.NULL)
            .toString()

        try {
            socket.send(payload)
        } catch (_: Exception) {
            stopHeartbeat()
        }
    }

    fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    fun close() {
        stopHeartbeat()
        scope.cancel()
    }
}
