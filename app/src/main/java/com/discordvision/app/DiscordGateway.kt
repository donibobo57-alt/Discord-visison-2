package com.discordvision.app

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class DiscordGatewayClient(
    private val tokenProvider: () -> String?,
    private val onVoiceEvent: (VoiceEvent) -> Unit,
    private val onStatus: (String) -> Unit = {}
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null

    private var seq: Int? = null
    private var sessionId: String? = null
    private var resumeGatewayUrl: String? = null

    @Volatile
    private var manuallyClosed = false

    private val voiceStates = mutableMapOf<String, VoiceStateSnapshot>()

    private data class VoiceStateSnapshot(
        val userId: String,
        val guildId: String,
        val channelId: String?
    )

    fun connect() {
        val rawToken = tokenProvider()?.trim().orEmpty()
        if (rawToken.isBlank()) {
            onStatus("Token manquant")
            return
        }

        manuallyClosed = false
        reconnectJob?.cancel()
        openSocket(resumeGatewayUrl ?: GATEWAY_URL)
    }

    fun disconnect() {
        manuallyClosed = true
        reconnectJob?.cancel()
        heartbeatJob?.cancel()
        webSocket?.close(1000, "Déconnexion")
        webSocket = null
        onStatus("Déconnecté")
    }

    private fun openSocket(url: String) {
        heartbeatJob?.cancel()
        webSocket?.cancel()

        val request = Request.Builder()
            .url(url)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                onStatus("Gateway connecté")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handlePayload(JSONObject(text))
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, reason)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                heartbeatJob?.cancel()
                onStatus("Gateway fermé ($code)")
                scheduleReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                heartbeatJob?.cancel()
                Log.e("DiscordGatewayClient", "Erreur WebSocket", t)
                onStatus("Erreur Gateway : ${t.message ?: "inconnue"}")
                scheduleReconnect()
            }
        })
    }

    private fun handlePayload(payload: JSONObject) {
        val op = payload.optInt("op", -1)
        if (!payload.isNull("s")) {
            seq = payload.optInt("s")
        }

        when (op) {
            10 -> {
                val intervalMs = payload
                    .optJSONObject("d")
                    ?.optLong("heartbeat_interval", 41250L)
                    ?: 41250L
                startHeartbeat(intervalMs)

                val token = tokenProvider()?.trim().orEmpty()
                if (sessionId != null && seq != null) {
                    sendResume(token)
                } else {
                    sendIdentify(token)
                }
            }

            1 -> sendHeartbeat()
            7 -> {
                heartbeatJob?.cancel()
                webSocket?.close(4000, "Reconnect")
                scheduleReconnect(delayMs = 500L)
            }

            9 -> {
                val resumable = payload.optBoolean("d", false)
                if (!resumable) {
                    sessionId = null
                    seq = null
                    resumeGatewayUrl = null
                }
                scheduleReconnect(delayMs = 1500L)
            }

            0 -> {
                val eventName = payload.optString("t", "")
                val data = payload.optJSONObject("d") ?: return
                handleDispatch(eventName, data)
            }
        }
    }

    private fun handleDispatch(eventName: String, data: JSONObject) {
        when (eventName) {
            "READY" -> {
                sessionId = data.optString("session_id").takeIf { it.isNotBlank() }
                resumeGatewayUrl = data.optString("resume_gateway_url")
                    .takeIf { it.isNotBlank() }
                    ?.let { "$it/?v=10&encoding=json" }
                onStatus("Session prête")
            }

            "RESUMED" -> {
                onStatus("Session reprise")
            }

            "VOICE_STATE_UPDATE" -> {
                handleVoiceStateUpdate(data)
            }
        }
    }

    private fun handleVoiceStateUpdate(data: JSONObject) {
        val userId = data.optString("user_id")
        if (userId.isBlank()) return

        val guildId = data.optString("guild_id").ifBlank { "DM" }
        val newChannelId = if (data.isNull("channel_id")) null else data.optString("channel_id").takeIf { it.isNotBlank() }

        val key = "$guildId:$userId"
        val previous = voiceStates[key]
        val oldChannelId = previous?.channelId

        if (newChannelId == null) {
            voiceStates.remove(key)
        } else {
            voiceStates[key] = VoiceStateSnapshot(userId, guildId, newChannelId)
        }

        if (oldChannelId == newChannelId) return

        val memberObj = data.optJSONObject("member")
        val userObj = memberObj?.optJSONObject("user")
        val memberName = userObj?.optString("global_name")?.takeIf { it.isNotBlank() }
            ?: userObj?.optString("username")?.takeIf { it.isNotBlank() }
            ?: memberObj?.optString("nick")?.takeIf { it.isNotBlank() }
            ?: userId

        val channelLabel = when {
            oldChannelId == null && newChannelId != null -> "Rejoint #$newChannelId"
            oldChannelId != null && newChannelId == null -> "Quitté #$oldChannelId"
            else -> "Déplacé #$oldChannelId -> #$newChannelId"
        }

        val event = VoiceEvent(
            memberId = userId,
            memberName = memberName,
            guildId = guildId,
            guildName = guildId,
            channelId = newChannelId ?: oldChannelId.orEmpty(),
            channelName = channelLabel,
            memberHasConsented = TrackedMemberStore.isTracked(userId)
        )

        if (event.memberHasConsented) {
            onVoiceEvent(event)
        }
    }

    private fun sendIdentify(token: String) {
        val intents = (1 shl 0) or (1 shl 7)
        val payload = JSONObject().apply {
            put("op", 2)
            put("d", JSONObject().apply {
                put("token", normalizeToken(token))
                put("intents", intents)
                put("properties", JSONObject().apply {
                    put("os", "android")
                    put("browser", "DiscordVision")
                    put("device", "DiscordVision")
                })
            })
        }
        webSocket?.send(payload.toString())
    }

    private fun sendResume(token: String) {
        val payload = JSONObject().apply {
            put("op", 6)
            put("d", JSONObject().apply {
                put("token", normalizeToken(token))
                put("session_id", sessionId)
                put("seq", seq)
            })
        }
        webSocket?.send(payload.toString())
    }

    private fun startHeartbeat(intervalMs: Long) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            delay((intervalMs * 0.5).toLong())
            while (isActive) {
                sendHeartbeat()
                delay(intervalMs)
            }
        }
    }

    private fun sendHeartbeat() {
        val payload = JSONObject().apply {
            put("op", 1)
            put("d", seq ?: JSONObject.NULL)
        }
        webSocket?.send(payload.toString())
    }

    private fun scheduleReconnect(delayMs: Long = 3000L) {
        if (manuallyClosed) return
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(delayMs)
            if (!manuallyClosed && isActive) {
                openSocket(resumeGatewayUrl ?: GATEWAY_URL)
            }
        }
    }

    private fun normalizeToken(raw: String): String =
        raw.removePrefix("Bot ").trim()

    companion object {
        private const val GATEWAY_URL = "wss://gateway.discord.gg/?v=10&encoding=json"
    }
}
