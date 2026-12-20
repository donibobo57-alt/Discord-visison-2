package com.discordvision.app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class DiscordGateway(
    private val isMemberTracked: (String) -> Boolean = TrackedMemberStore::isTracked,
    private val onVoiceStateUpdate: (JSONObject) -> Unit,
    private val onStatus: (String) -> Unit
) {

    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var socket: WebSocket? = null
    private var heartbeat: GatewayHeartbeat? = null
    private var router: GatewayEventRouter? = null
    private var reconnectJob: Job? = null

    private var activeToken: String? = null
    @Volatile
    private var manuallyClosed = false

    private val sessionState = GatewaySessionState()

    fun connect(token: String) {
        val cleanToken = token.removePrefix("Bot ").trim()
        if (cleanToken.isBlank()) {
            onStatus("Token manquant.")
            return
        }

        if (socket != null) {
            onStatus("Une connexion existe déjà.")
            return
        }

        activeToken = cleanToken
        manuallyClosed = false
        reconnectJob?.cancel()

        val targetUrl = if (sessionState.canResume()) {
            normalizeGatewayUrl(sessionState.resumeGatewayUrl)
        } else {
            DiscordGatewayConfig.GATEWAY_URL
        }

        val request = Request.Builder()
            .url(targetUrl)
            .build()

        onStatus("Connexion au Gateway Discord...")

        socket = client.newWebSocket(
            request,
            object : WebSocketListener() {

                override fun onOpen(
                    webSocket: WebSocket,
                    response: Response
                ) {
                    onStatus("WebSocket connecté.")

                    val newHeartbeat = GatewayHeartbeat(webSocket) {
                        sessionState.sequence
                    }
                    heartbeat = newHeartbeat

                    router = GatewayEventRouter(
                        sessionState = sessionState,
                        heartbeat = newHeartbeat,
                        isMemberTracked = isMemberTracked,
                        onVoiceStateUpdate = onVoiceStateUpdate,
                        sendIdentify = {
                            val payload = GatewayIdentify.createPayload(cleanToken)
                            webSocket.send(payload)
                        },
                        sendResume = {
                            val payload = GatewayResume.createPayload(cleanToken, sessionState)
                            webSocket.send(payload)
                        },
                        onReconnectRequested = {
                            webSocket.close(4000, "Reconnexion demandée")
                        }
                    )

                    onStatus("En attente de HELLO...")
                }

                override fun onMessage(
                    webSocket: WebSocket,
                    text: String
                ) {
                    router?.handle(text)
                }

                override fun onClosing(
                    webSocket: WebSocket,
                    code: Int,
                    reason: String
                ) {
                    webSocket.close(code, reason)
                }

                override fun onFailure(
                    webSocket: WebSocket,
                    t: Throwable,
                    response: Response?
                ) {
                    cleanup()
                    onStatus("Erreur Gateway : ${t.message ?: "inconnue"}")
                    scheduleReconnect()
                }

                override fun onClosed(
                    webSocket: WebSocket,
                    code: Int,
                    reason: String
                ) {
                    cleanup()
                    onStatus("Connexion fermée : $code")
                    scheduleReconnect()
                }
            }
        )
    }

    fun disconnect() {
        manuallyClosed = true
        reconnectJob?.cancel()
        cleanup()
        sessionState.clearSession()
        onStatus("Déconnecté.")
    }

    private fun scheduleReconnect(delayMillis: Long = 3_000L) {
        if (manuallyClosed) return
        val token = activeToken ?: return

        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(delayMillis)
            if (!manuallyClosed && socket == null) {
                connect(token)
            }
        }
    }

    private fun cleanup() {
        heartbeat?.close()
        heartbeat = null

        router = null

        socket?.close(1000, "Fermeture")
        socket = null

        sessionState.resetConnection()
    }

    private fun normalizeGatewayUrl(rawUrl: String?): String {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return DiscordGatewayConfig.GATEWAY_URL
        return if (trimmed.contains("?")) trimmed else "$trimmed/?v=${DiscordGatewayConfig.API_VERSION}&encoding=json"
    }
}
