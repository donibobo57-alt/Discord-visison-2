package com.discordvision.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class VoiceDashboardView(
    context: Context
) : LinearLayout(context) {

    private val eventList = VoiceEventListView(context)
    private val terminal = VoiceTerminalView(context)
    private val statusText = TextView(context)

    init {
        orientation = VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        setBackgroundColor(Color.rgb(12, 17, 27))

        val title = TextView(context).apply {
            text = "SURVEILLANCE VOCALE"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        statusText.apply {
            text = "État : déconnecté"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(8), 0, dp(16))
        }

        val eventsTitle = createSectionTitle("ÉVÉNEMENTS")
        val terminalTitle = createSectionTitle("TERMINAL")

        addView(title)
        addView(statusText)
        addView(eventsTitle)

        addView(
            eventList,
            LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        addView(terminalTitle)

        addView(
            terminal,
            LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(220)
            )
        )
    }

    private fun createSectionTitle(value: String): TextView {
        return TextView(context).apply {
            text = value
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(100, 170, 255))
            setPadding(0, dp(12), 0, dp(8))
        }
    }

    fun updateStatus(message: String) {
        val cleanMessage = message.trim()
        if (cleanMessage.isEmpty()) return

        post {
            statusText.text = "État : $cleanMessage"
            terminal.displayStatus(cleanMessage)
        }
    }

    fun addVoiceEvent(event: VoiceEvent) {
        if (!event.memberHasConsented || !event.isDisplayable) {
            return
        }

        eventList.addEvent(event)
        terminal.displayEvent(event)
    }

    fun renderBuffer(buffer: VoiceTerminalBuffer) {
        val events = buffer.getAll()
        eventList.renderEvents(events)
        terminal.renderBuffer(buffer)
    }

    fun clearDashboard() {
        eventList.clearEvents()
        terminal.clearTerminal()
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
