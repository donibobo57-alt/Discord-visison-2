package com.discordvision.app

import org.json.JSONObject

object GatewayIdentify {

    fun createPayload(token: String): String {
        val normalizedToken = token.removePrefix("Bot ").trim()
        require(normalizedToken.isNotBlank()) {
            "Le token est obligatoire."
        }

        val properties = JSONObject()
            .put("os", "Android")
            .put("browser", "DiscordVision")
            .put("device", "DiscordVision")

        val data = JSONObject()
            .put("token", normalizedToken)
            .put("intents", DiscordGatewayConfig.REQUIRED_INTENTS)
            .put("properties", properties)

        return JSONObject()
            .put("op", GatewayOpcode.IDENTIFY)
            .put("d", data)
            .toString()
    }
}
