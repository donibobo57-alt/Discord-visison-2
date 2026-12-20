package com.discordvision.app

class GatewaySessionState {

    var sequence: Long? = null
        private set

    var sessionId: String? = null
        private set

    var resumeGatewayUrl: String? = null
        private set

    var isReady: Boolean = false
        private set

    var awaitingHeartbeatAck: Boolean = false
        private set

    fun updateSequence(newSequence: Long?) {
        if (newSequence != null && newSequence >= 0L) {
            sequence = newSequence
        }
    }

    fun saveSession(
        newSessionId: String?,
        newResumeGatewayUrl: String?
    ) {
        val cleanSessionId = newSessionId?.trim()
        if (!cleanSessionId.isNullOrEmpty()) {
            sessionId = cleanSessionId
        }

        val cleanResumeUrl = newResumeGatewayUrl?.trim()
        if (!cleanResumeUrl.isNullOrEmpty()) {
            resumeGatewayUrl = cleanResumeUrl
        }
    }

    fun markReady() {
        isReady = true
    }

    fun markHeartbeatSent() {
        awaitingHeartbeatAck = true
    }

    fun markHeartbeatAcknowledged() {
        awaitingHeartbeatAck = false
    }

    fun resetConnection() {
        isReady = false
        awaitingHeartbeatAck = false
        sequence = null
    }

    fun clearSession() {
        resetConnection()
        sessionId = null
        resumeGatewayUrl = null
    }

    fun canResume(): Boolean {
        return !sessionId.isNullOrBlank() &&
            !resumeGatewayUrl.isNullOrBlank() &&
            sequence != null
    }
}
