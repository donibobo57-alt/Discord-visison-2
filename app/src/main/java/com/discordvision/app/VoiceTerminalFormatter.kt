
package com.discordvision.app

object VoiceTerminalFormatter {

    fun format(event: VoiceEvent): String {
        if (!event.memberHasConsented || !event.isDisplayable) {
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
        }
    }

    fun formatAll(events: List<VoiceEvent>): String {
        return events
            .filter {
                it.memberHasConsented && it.isDisplayable
            }
            .sortedByDescending {
                it.occurredAtMillis
            }
            .joinToString("\n") {
                format(it)
            }
    }
}
