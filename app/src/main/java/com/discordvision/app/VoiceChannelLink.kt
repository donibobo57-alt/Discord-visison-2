package com.discordvision.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

object VoiceChannelLink {

    fun create(
        guildId: String,
        channelId: String
    ): String? {
        val cleanGuildId = guildId.trim()
        val cleanChannelId = channelId.trim()

        if (cleanGuildId.isBlank() || cleanChannelId.isBlank()) {
            return null
        }

        return "https://discord.com/channels/$cleanGuildId/$cleanChannelId"
    }

    fun copy(
        context: Context,
        guildId: String,
        channelId: String
    ): Boolean {
        val link = create(guildId, channelId) ?: return false

        val clipboard = context.getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as? ClipboardManager ?: return false

        return try {
            val clip = ClipData.newPlainText(
                "Lien du salon Discord",
                link
            )
            clipboard.setPrimaryClip(clip)
            true
        } catch (_: Exception) {
            false
        }
    }
}
