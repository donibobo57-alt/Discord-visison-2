package com.discordvision.app

import android.content.Context
import android.graphics.Color
import android.widget.Button
import android.widget.Toast

class VoiceChannelLinkButton(
    context: Context,
    private val event: VoiceEvent
) : Button(context) {

    init {
        text = "Copier le lien du salon"
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(25, 170, 155))
        setPadding(24, 14, 24, 14)

        val link = VoiceChannelLink.create(
            guildId = event.guildId,
            channelId = event.channelId.orEmpty()
        )

        isEnabled =
            event.memberHasConsented &&
                event.isDisplayable &&
                link != null

        setOnClickListener {
            val copied = VoiceChannelLink.copy(
                context = context,
                guildId = event.guildId,
                channelId = event.channelId.orEmpty()
            )

            Toast.makeText(
                context,
                if (copied) {
                    "Lien copié !"
                } else {
                    "Impossible de copier le lien."
                },
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
