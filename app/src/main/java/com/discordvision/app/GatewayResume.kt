package com.discordvision.app

import org.json.JSONObject

object GatewayResume {

    fun createPayload(
        token: String,
        sessionState: GatewaySessionState
    ): String {
        val normalizedToken = token.removePrefix("Bot ").trim()
        require(normalizedToken.isNotBlank()) {
            "Le token est obligatoire."
        }

        require(sessionState.canResume()) {
            "Aucune session valide à reprendre."
        }

        val data = JSONObject()
            .put("token", normalizedToken)
            .put("session_id", sessionState.sessionId)
            .put("seq", sessionState.sequence)

        return JSONObject()
            .put("op", GatewayOpcode.RESUME)
            .put("d", data)
            .toString()
    }
}
