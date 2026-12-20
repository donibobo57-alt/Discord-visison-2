package com.discordvision.app

import org.json.JSONObject

class GatewayEventRouter(
    private val sessionState: GatewaySessionState,
    private val heartbeat: GatewayHeartbeat,
    private val isMemberTracked: (String) -> Boolean = TrackedMemberStore::isTracked,
    private val onVoiceStateUpdate: (JSONObject) -> Unit,
    private val sendIdentify: () -> Unit,
    private val sendResume: () -> Unit = sendIdentify,
    private val onReconnectRequested: () -> Unit = {}
) {

    fun handle(payload: String) {
        val message = GatewayMessage.parse(payload) ?: return
        val data = message.data

        when (message.opcode) {
            GatewayOpcode.HELLO -> {
                val interval = data
                    ?.optLong("heartbeat_interval", 0L)
                    ?: 0L

                if (interval > 0L) {
                    heartbeat.start(interval)
                    if (sessionState.canResume()) {
                        sendResume()
                    } else {
                        sendIdentify()
                    }
                }
            }

            GatewayOpcode.HEARTBEAT_ACK -> {
                sessionState.markHeartbeatAcknowledged()
            }

            GatewayOpcode.DISPATCH -> {
                val sequence = message.sequence
                if (sequence != null && sequence >= 0L) {
                    sessionState.updateSequence(sequence)
                }

                when (message.eventName) {
                    "READY" -> {
                        val readyData = data ?: return
                        sessionState.saveSession(
                            readyData.optString("session_id"),
                            readyData.optString("resume_gateway_url")
                        )
                        sessionState.markReady()
                    }

                    "RESUMED" -> {
                        sessionState.markReady()
                    }

                    "VOICE_STATE_UPDATE" -> {
                        val voiceData = data ?: return
                        val memberId = voiceData.optString("user_id").trim()

                        if (memberId.isNotBlank() && isMemberTracked(memberId)) {
                            onVoiceStateUpdate(voiceData)
                        }
                    }
                }
            }

            GatewayOpcode.RECONNECT -> {
                heartbeat.stopHeartbeat()
                sessionState.resetConnection()
                onReconnectRequested()
            }

            GatewayOpcode.INVALID_SESSION -> {
                heartbeat.stopHeartbeat()
                val resumable = message.data?.let { false } ?: false
                if (!resumable) {
                    sessionState.clearSession()
                } else {
                    sessionState.resetConnection()
                }
                onReconnectRequested()
            }
        }
    }
}
