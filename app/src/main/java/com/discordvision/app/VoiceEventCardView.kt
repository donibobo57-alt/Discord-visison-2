package com.discordvision.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class VoiceEventCardView(
    context: Context,
    private val event: VoiceEvent
) : LinearLayout(context) {

    init {
        orientation = VERTICAL
        setPadding(20, 18, 20, 18)

        layoutParams = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 14
        }

        val backgroundShape = GradientDrawable().apply {
            setColor(Color.rgb(25, 34, 49))
            cornerRadius = 24f
            setStroke(1, Color.rgb(45, 65, 85))
        }

        background = backgroundShape

        val title = TextView(context).apply {
            text = event.memberName.ifBlank { event.memberId }
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val details = TextView(context).apply {
            text = """
                Serveur : ${event.guildName}
                Salon : ${event.channelName}
                État : En vocal
            """.trimIndent()

            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 12, 0, 12)
        }

        addView(title)
        addView(details)

        val hasValidLink = VoiceChannelLink.create(
            guildId = event.guildId,
            channelId = event.channelId.orEmpty()
        ) != null

        if (event.memberHasConsented && event.isDisplayable && hasValidLink) {
            addView(
                VoiceChannelLinkButton(context, event),
                LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }
}
