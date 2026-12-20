package com.discordvision.app

object VoiceEventFormatter {

    fun format(event: VoiceEvent): String {
        if (!TrackedMemberStore.isTracked(event.memberId)) {
            return "[VOICE EVENT] Membre non suivi (${event.memberId})."
        }

        return """
            [VOICE EVENT]
            Membre : ${event.memberName} (${event.memberId})
            Serveur : ${event.guildName}
            Salon : ${event.channelName}
            État : En vocal
            Lien : ${event.channelUrl}
            ------------------------------
        """.trimIndent()
    }

    fun formatAll(events: List<VoiceEvent>): String {
        val trackedEvents = events
            .filter { TrackedMemberStore.isTracked(it.memberId) }
            .sortedByDescending { it.occurredAtMillis }

        if (trackedEvents.isEmpty()) {
            return "[VOICE] Aucun événement suivi."
        }

        return trackedEvents.joinToString("\n\n") {
            format(it)
        }
    }
}
