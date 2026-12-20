package com.discordvision.app

import android.content.Context
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView

class VoiceEventListView(
    context: Context
) : ScrollView(context) {

    private val eventContainer = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(12, 12, 12, 12)
    }

    init {
        isFillViewport = true

        addView(
            eventContainer,
            LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    fun addEvent(event: VoiceEvent) {
        if (!event.memberHasConsented || !event.isDisplayable) {
            return
        }

        val cleanMemberId = event.memberId.trim()
        val cleanGuildId = event.guildId.trim()

        post {
            removeExistingCard(cleanMemberId, cleanGuildId)

            val card = VoiceEventCardView(context, event)
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }

            eventContainer.addView(card, 0, params)
            scrollTo(0, 0)
        }
    }

    fun renderEvents(events: List<VoiceEvent>) {
        post {
            eventContainer.removeAllViews()

            events
                .filter { it.memberHasConsented && it.isDisplayable }
                .distinctBy { "${it.guildId.trim()}:${it.memberId.trim()}" }
                .sortedByDescending { it.occurredAtMillis }
                .forEach { event ->
                    val card = VoiceEventCardView(context, event)
                    val params = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 12
                    }
                    eventContainer.addView(card, params)
                }
        }
    }

    fun clearEvents() {
        post {
            eventContainer.removeAllViews()
        }
    }

    fun getEventCount(): Int {
        return eventContainer.childCount
    }

    private fun removeExistingCard(
        memberId: String,
        guildId: String
    ) {
        for (i in eventContainer.childCount - 1 downTo 0) {
            val child = eventContainer.getChildAt(i) as? VoiceEventCardView ?: continue
            val tag = child.tag as? Pair<*, *>
            if (tag?.first == guildId && tag.second == memberId) {
                eventContainer.removeViewAt(i)
            }
        }
    }
}
