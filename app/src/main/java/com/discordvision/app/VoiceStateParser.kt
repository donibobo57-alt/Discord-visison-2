package com.discordvision.app

import org.json.JSONObject

object VoiceStateParser {

    fun parseDispatch(
        payload: String,
        isTracked: (String) -> Boolean = TrackedMemberStore::isTracked
    ): VoiceStateChange? {
        return try {
            val root = JSONObject(payload)

            if (root.optString("t") != "VOICE_STATE_UPDATE") {
                return null
            }

            val data = root.optJSONObject("d") ?: return null

            val memberId = data.optString("user_id").trim()
            val serverId = data.optString("guild_id").trim()

            if (memberId.isBlank() || serverId.isBlank()) {
                return null
            }

            if (!isTracked(memberId)) {
                return null
            }

            val channelId = if (data.isNull("channel_id")) {
                null
            } else {
                data.optString("channel_id").trim().takeIf { it.isNotBlank() }
            }

            VoiceStateChange(
                memberId = memberId,
                serverId = serverId,
                channelId = channelId
            )
        } catch (_: Exception) {
            null
        }
    }
}
