package com.discordvision.app

import org.json.JSONObject

class VoiceEventListener(
    private val eventStore: VoiceEventStore,
    private val isMemberTracked: (String) -> Boolean = TrackedMemberStore::isTracked,
    private val onEvent: (VoiceEvent) -> Unit
) {

    fun handle(data: JSONObject) {
        val memberId = data.optString("user_id").trim()
        val guildId = data.optString("guild_id").trim()
        val channelId = if (data.isNull("channel_id")) {
            ""
        } else {
            data.optString("channel_id", "").trim()
        }

        if (memberId.isBlank() || guildId.isBlank()) {
            return
        }

        if (!isMemberTracked(memberId)) {
            return
        }

        val userObj = data
            .optJSONObject("member")
            ?.optJSONObject("user")

        val memberName = userObj
            ?.optString("global_name")
            ?.takeIf { it.isNotBlank() }
            ?: userObj
                ?.optString("username")
                ?.takeIf { it.isNotBlank() }
            ?: memberId

        val event = VoiceEvent(
            memberId = memberId,
            memberName = memberName,
            guildId = guildId,
            guildName = guildId,
            channelId = channelId,
            channelName = if (channelId.isBlank()) {
                "Aucun salon vocal"
            } else {
                "Salon vocal détecté"
            },
            occurredAtMillis = System.currentTimeMillis(),
            memberHasConsented = true,
            channelUrl = if (channelId.isNotBlank()) {
                "https://discord.com/channels/$guildId/$channelId"
            } else {
                null
            },
            isDisplayable = channelId.isNotBlank()
        )

        eventStore.add(event)
        onEvent(event)
    }
}
