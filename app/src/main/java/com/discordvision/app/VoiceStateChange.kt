package com.discordvision.app

class VoiceStateProcessor(
    private val onVoiceEvent: (VoiceEvent) -> Unit
) {

    private val currentChannels = mutableMapOf<String, String>()

    fun process(change: VoiceStateChange) {
        val memberId = change.memberId.trim()
        if (memberId.isBlank()) return

        val key = "${change.serverId}:$memberId"
        val previousChannelId = currentChannels[key]
        val newChannelId = change.channelId?.trim()?.takeIf { it.isNotBlank() }

        if (newChannelId == null) {
            currentChannels.remove(key)
        } else {
            currentChannels[key] = newChannelId
        }

        if (previousChannelId == newChannelId) return
        if (!TrackedMemberStore.isTracked(memberId)) return

        val transitionLabel = when {
            previousChannelId == null && newChannelId != null -> "Rejoint #$newChannelId"
            previousChannelId != null && newChannelId == null -> "Quitté #$previousChannelId"
            else -> "Déplacé #$previousChannelId -> #$newChannelId"
        }

        val event = VoiceEvent(
            memberId = memberId,
            memberName = memberId,
            guildId = change.serverId,
            guildName = change.serverId,
            channelId = newChannelId ?: previousChannelId.orEmpty(),
            channelName = transitionLabel,
            occurredAtMillis = change.receivedAtMillis,
            memberHasConsented = true
        )

        onVoiceEvent(event)
    }

    fun reset() {
        currentChannels.clear()
    }
}
