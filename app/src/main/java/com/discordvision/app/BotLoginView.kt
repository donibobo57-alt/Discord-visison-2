package com.discordvision.app

import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AccountLoginView(
    context: Context,
    private val onConnected: () -> Unit
) : LinearLayout(context) {

    private val config = AccountConfig(context)
    private val connection = AccountConnection()

    private val status = TextView(context)
    private val tokenInput = EditText(context)

    init {
        orientation = VERTICAL
        setPadding(32, 32, 32, 32)
        gravity = Gravity.CENTER_HORIZONTAL

        setBackgroundColor(Color.rgb(10, 16, 24))

        val title = TextView(context).apply {
            text = "CONNEXION DISCORD"
            textSize = 22f
            setTextColor(Color.rgb(102, 230, 202))
        }

        addView(title)

        tokenInput.apply {
            hint = "Token de ton compte Discord"
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }

        addView(
            tokenInput,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            )
        )

        val connectButton = Button(context).apply {
            text = "Connecter le compte"
            isAllCaps = false
        }

        addView(connectButton)

        status.apply {
            text = "Déconnecté"
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }

        addView(status)

        connectButton.setOnClickListener {
            connectButton.isEnabled = false
            status.text = "Vérification en cours..."

            val token = tokenInput.text.toString().trim()

            CoroutineScope(Dispatchers.Main).launch {
                val result = connection.connect(token)

                if (result.success) {
                    withContext(Dispatchers.IO) {
                        config.saveToken(token)
                    }

                    tokenInput.text.clear()
                    status.text = "Connecté : compte authentifié"
                    onConnected()
                } else {
                    status.text = result.message
                }

                connectButton.isEnabled = true
            }
        }
    }
}
