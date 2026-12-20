package com.discordvision.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class VoiceTerminalView(
    context: Context
) : LinearLayout(context) {

    private val output = TextView(context)
    private val scrollView = ScrollView(context)

    init {
        orientation = VERTICAL
        setPadding(16, 16, 16, 16)
        setBackgroundColor(Color.rgb(12, 17, 29))

        output.apply {
            text = "DISCORD VISION TERMINAL\nEn attente d'événements..."
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(90, 220, 190))
            setPadding(12, 12, 12, 12)
            gravity = Gravity.START
            setTextIsSelectable(true)
        }

        scrollView.apply {
            isFillViewport = true
            addView(
                output,
                LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                )
            )
        }

        addView(
            scrollView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )
    }

    fun displayEvent(event: VoiceEvent) {
        val formatted = VoiceTerminalFormatter.format(event)
        if (formatted.isBlank()) return

        appendLineAndScroll("\n$formatted")
    }

    fun displayStatus(status: String) {
        val cleanStatus = status.trim()
        if (cleanStatus.isEmpty()) return

        appendLineAndScroll("\n[STATUS] $cleanStatus")
    }

    fun renderBuffer(buffer: VoiceTerminalBuffer) {
        val content = buffer.getFormattedOutput()
        post {
            output.text = if (content.isBlank()) {
                "DISCORD VISION TERMINAL\nAucun événement vocal actif."
            } else {
                "DISCORD VISION TERMINAL\n\n$content"
            }
            scrollToBottom()
        }
    }

    fun clearTerminal() {
        post {
            output.text = "DISCORD VISION TERMINAL\nTerminal vidé."
        }
    }

    private fun appendLineAndScroll(line: String) {
        post {
            output.append(line)
            scrollToBottom()
        }
    }

    private fun scrollToBottom() {
        scrollView.post {
            scrollView.fullScroll(FOCUS_DOWN)
        }
    }
}
