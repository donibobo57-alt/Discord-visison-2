package com.discordvision.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 16, 24)
    private val panel = Color.rgb(20, 29, 41)
    private val accent = Color.rgb(102, 230, 202)
    private val ink = Color.rgb(242, 245, 248)
    private val muted = Color.rgb(141, 152, 166)

    private lateinit var content: LinearLayout

    private var currentPage = "Accueil"

    private val events = mutableListOf(
        "Interface démarrée",
        "Mode aperçu activé",
        "Aucun compte Discord connecté"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showPage("Accueil")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun rounded(
        color: Int,
        radius: Int = 20,
        stroke: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()

            if (stroke != 0) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)

            typeface = Typeface.create(
                "sans-serif",
                if (bold) Typeface.BOLD else Typeface.NORMAL
            )

            setPadding(dp(4), dp(5), dp(4), dp(5))
        }
    }

    private fun makeButton(
        label: String,
        primary: Boolean = false,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f

            setTextColor(if (primary) bg else ink)

            background = rounded(
                if (primary) accent else Color.rgb(35, 47, 62),
                18
            )

            setOnClickListener {
                action()
            }
        }
    }

    private fun showPage(page: String) {

        currentPage = page

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(16), dp(18), dp(16), dp(12))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(
            makeText("DISCORD VISION", 20f, accent, true)
        )

        brand.addView(
            makeText("Centre de contrôle", 12f, muted)
        )

        header.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(
            makeButton("Profil • Aperçu") {
                addEvent("Profil ouvert")
            }
        )

        root.addView(header)

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(16), 0, dp(12))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        buildPage(page)
        addTerminal(root)

        setContentView(root)
    }

    private fun makeCard(
        title: String,
        subtitle: String? = null
    ): LinearLayout {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            background = rounded(
                panel,
                22,
                Color.rgb(44, 60, 77)
            )

            setPadding(
                dp(15),
                dp(12),
                dp(15),
                dp(12)
            )
        }

        box.addView(
            makeText(title, 16f, ink, true)
        )

        if (subtitle != null) {
            box.addView(
                makeText(subtitle, 12f, muted)
            )
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(10)

        content.addView(box, params)

        return box
    }

    private fun addNavigationCard(
        title: String,
        description: String,
        destination: String
    ) {

        val box = makeCard(title, description)

        box.addView(
            makeButton("Ouvrir →") {
                showPage(destination)
            }
        )
    }

    private fun buildPage(page: String) {

        when (page) {

            "Accueil" -> {

                content.addView(
                    makeText("Bienvenue", 25f, ink, true)
                )

                content.addView(
                    makeText(
                        "Ton espace de contrôle Discord Vision.",
                        14f,
                        muted
                    )
                )

                makeCard(
                    "État du système",
                    "Aperçu local • Connexion Discord non configurée"
                ).addView(
                    makeText(
                        "● Interface active",
                        13f,
                        accent,
                        true
                    )
                )

                addNavigationCard(
                    "Voice",
                    "Suivi vocal",
                    "Voice"
                )

                addNavigationCard(
                    "Messages",
                    "Événements accessibles",
                    "Messages"
                )

                addNavigationCard(
                    "Trackers",
                    "Gestion des suivis",
                    "Trackers"
                )

                addNavigationCard(
                    "Settings",
                    "Apparence et préférences",
                    "Settings"
                )
            }

            "Voice" -> {

                pageTitle("Voice", "Espace vocal")

                addNavigationCard(
                    "Voice Tracker",
                    "Événements vocaux",
                    "Voice Tracker"
                )

                addNavigationCard(
                    "Tracked Members",
                    "Membres suivis",
                    "Tracked Members"
                )

                addNavigationCard(
                    "Voice History",
                    "Historique vocal",
                    "Voice History"
                )
            }

            "Messages" -> {

                pageTitle(
                    "Messages",
                    "Événements autorisés"
                )

                addNavigationCard(
                    "Message Tracker",
                    "Suivi des événements",
                    "Message Tracker"
                )

                addNavigationCard(
                    "Message Events",
                    "Journal des événements",
                    "Message Events"
                )
            }

            "Trackers" -> {

                pageTitle(
                    "Trackers",
                    "Gestion des suivis"
                )

                addNavigationCard(
                    "Tracked Members",
                    "Membres suivis avec consentement",
                    "Tracked Members"
                )

                addNavigationCard(
                    "Voice Tracker",
                    "Module vocal",
                    "Voice Tracker"
                )

                addNavigationCard(
                    "Message Tracker",
                    "Module messages",
                    "Message Tracker"
                )
            }

            "Settings" -> {

                pageTitle(
                    "Settings",
                    "Préférences de l'application"
                )

                makeCard(
                    "Apparence",
                    "Thème sombre • Accent turquoise"
                ).addView(
                    makeButton("Ajouter un événement test") {
                        addEvent("Test visuel ajouté")
                    }
                )

                makeCard(
                    "Connexion Discord",
                    "Connexion prévue avec une application bot officielle."
                )

                makeCard(
                    "Confidentialité",
                    "Les événements doivent être autorisés et accessibles."
                )
            }

            else -> {

                pageTitle(page, "Module en aperçu")

                makeCard(
                    "État",
                    "Module d'interface prêt."
                ).addView(
                    makeText(
                        "Les données affichées sont des exemples.",
                        12f,
                        muted
                    )
                )

                makeCard("Actions").addView(
                    makeButton("Ajouter un événement test") {
                        addEvent("$page : événement de démonstration")
                    }
                )
            }
        }

        content.addView(
            makeButton("← Retour à l'accueil") {
                showPage("Accueil")
            }
        )
    }

    private fun pageTitle(
        title: String,
        subtitle: String
    ) {

        content.addView(
            makeText(title, 25f, ink, true)
        )

        content.addView(
            makeText(subtitle, 13f, muted)
        )
    }

    private fun addTerminal(root: LinearLayout) {

        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            background = rounded(
                Color.rgb(7, 12, 18),
                18,
                Color.rgb(43, 61, 75)
            )

            setPadding(
                dp(12),
                dp(8),
                dp(12),
                dp(8)
            )
        }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            makeText("TERMINAL", 12f, accent, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(
            makeText("APERÇU", 10f, muted, true)
        )

        shell.addView(header)

        events.takeLast(3).forEach {
            shell.addView(
                makeText("› $it", 10f, muted)
            )
        }

        root.addView(
            shell,
            LinearLayout.LayoutParams(-1, -2)
        )
    }

    private fun addEvent(message: String) {

        events.add(message)

        if (events.size > 30) {
            events.removeAt(0)
        }

        showPage(currentPage)
    }
}
