package com.discordvision.app

object VoiceTerminalFormatter {

    fun format(event: VoiceEvent): String {
        if (!TrackedMemberStore.isTracked(event.memberId) || !event.isDisplayable) {
            return ""
        }

        return buildString {
            appendLine("════════════════════════")
            appendLine("[ VOICE EVENT ]")
            appendLine("Membre : ${event.memberName}")
            appendLine("Serveur : ${event.guildName}")
            appendLine("Salon : ${event.channelName}")
            appendLine("État : En vocal")
            appendLine("Lien : ${event.channelUrl ?: "Indisponible"}")
            appendLine("════════════════════════")
        }.trimEnd()
    }

    fun formatAll(events: List<VoiceEvent>): String {
        return events
            .filter { TrackedMemberStore.isTracked(it.memberId) && it.isDisplayable }
            .sortedByDescending { it.occurredAtMillis }
            .mapNotNull { format(it).takeIf { block -> block.isNotBlank() } }
            .joinToString("\n\n")
    }
}
