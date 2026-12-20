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

    private var voiceDashboard: VoiceDashboardView? = null

    private val consentRepository = VoiceConsentRepository()
    private val consentManager = VoiceConsentManager(consentRepository)
    private val consentPolicy = VoiceConsentPolicy(
        consentManager = consentManager,
        requireTrackedMember = true
    )
    private val terminalBuffer = VoiceTerminalBuffer(
        consentPolicy = consentPolicy,
        maxEvents = 100
    )
    private val eventStore = VoiceEventStore()

    private val trackingController by lazy {
        VoiceTrackingController(
            eventStore = eventStore,
            isMemberTracked = { memberId ->
                TrackedMemberStore.isTracked(memberId)
            },
            onEvent = { event ->
                val accepted = terminalBuffer.add(event)
                if (!accepted) return@VoiceTrackingController

                val line = "${event.memberName} → ${event.channelName}"
                events.add(line)

                runOnUiThread {
                    voiceDashboard?.addVoiceEvent(event)
                    if (currentPage != "Voice Tracker") {
                        showPage(currentPage)
                    }
                }
            },
            onStatus = { status ->
                events.add(status)
                runOnUiThread {
                    voiceDashboard?.updateStatus(status)
                    if (currentPage != "Voice Tracker") {
                        showPage(currentPage)
                    }
                }
            }
        )
    }

    private val events = mutableListOf(
        "Interface démarrée",
        "Mode aperçu activé"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showPage("Accueil")
    }

    override fun onDestroy() {
        trackingController.stop()
        voiceDashboard = null
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(20).toFloat()
        }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        typeface = Typeface.create(
            "sans-serif",
            if (bold) Typeface.BOLD else Typeface.NORMAL
        )
        setPadding(dp(4), dp(5), dp(4), dp(5))
    }

    private fun makeButton(
        label: String,
        action: () -> Unit
    ) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(ink)
        background = rounded(Color.rgb(35, 47, 62))
        setOnClickListener { action() }
    }

    private fun showPage(page: String) {
        currentPage = page
        voiceDashboard = null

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

        brand.addView(makeText("DISCORD VISION", 20f, accent, true))
        brand.addView(makeText("Centre de contrôle", 12f, muted))

        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(makeButton("Accueil") { showPage("Accueil") })

        root.addView(header)

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(16), 0, dp(12))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        buildPage(page)
        addTerminal(root)

        setContentView(root)
    }

    private fun makeCard(
        title: String,
        subtitle: String
    ): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel)
            setPadding(dp(15), dp(12), dp(15), dp(12))
        }

        box.addView(makeText(title, 16f, ink, true))
        box.addView(makeText(subtitle, 12f, muted))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(10)

        content.addView(box, params)
        return box
    }

    private fun addNavigation(
        title: String,
        description: String,
        destination: String
    ) {
        makeCard(title, description).addView(
            makeButton("Ouvrir →") { showPage(destination) }
        )
    }

    private fun buildPage(page: String) {
        when (page) {
            "Accueil" -> {
                content.addView(makeText("Bienvenue", 25f, ink, true))
                content.addView(makeText("Ton espace Discord Vision.", 14f, muted))

                addNavigation("Voice", "Espace vocal", "Voice")
                addNavigation("Messages", "Événements autorisés", "Messages")
                addNavigation("Trackers", "Gestion des suivis", "Trackers")
                addNavigation("Settings", "Paramètres de l'application", "Settings")
            }

            "Settings" -> {
                pageTitle("Settings", "Configuration de l'application")
                addNavigation("Connexion du bot Discord", "Configurer un bot officiel Discord", "Connexion Discord")
                makeCard("Apparence", "Thème sombre et accent turquoise.")
                makeCard("Confidentialité", "Les événements vocaux doivent être limités aux membres ayant accepté le suivi.")
                makeCard("Sécurité", "Ne partage jamais le token du bot.")
            }

            "Connexion Discord" -> {
                pageTitle("Connexion Discord", "Authentification du bot officiel")
                content.addView(
                    BotLoginView(this) {
                        events.add("Bot Discord connecté")
                        showPage("Accueil")
                    },
                    LinearLayout.LayoutParams(-1, -2)
                )
            }

            "Voice" -> {
                pageTitle("Voice", "Espace vocal")
                addNavigation("Voice Tracker", "Tableau de bord des événements vocaux", "Voice Tracker")
                addNavigation("Tracked Members", "Gestion des membres ayant accepté", "Tracked Members")
                addNavigation("Voice History", "Historique des événements autorisés", "Voice History")
            }

            "Voice Tracker" -> {
                pageTitle("Voice Tracker", "Tableau de bord vocal")

                val dashboard = VoiceDashboardView(this).also {
                    voiceDashboard = it
                }

                content.addView(dashboard, LinearLayout.LayoutParams(-1, dp(520)))
                dashboard.renderBuffer(terminalBuffer)
                dashboard.updateStatus(events.lastOrNull() ?: "En attente de connexion")
            }

            "Messages" -> {
                pageTitle("Messages", "Événements accessibles")
                addNavigation("Message Tracker", "Suivi des événements", "Message Tracker")
                addNavigation("Message Events", "Journal des événements", "Message Events")
            }

            "Trackers" -> {
                pageTitle("Trackers", "Gestion des suivis")
                addNavigation("Tracked Members", "Membres suivis avec leur accord", "Tracked Members")
                addNavigation("Voice Tracker", "Module vocal", "Voice Tracker")
                addNavigation("Message Tracker", "Module messages", "Message Tracker")
            }

            else -> {
                pageTitle(page, "Module en préparation")
                makeCard("État du module", "Interface créée. Fonctionnalités réelles à développer.")
            }
        }
    }

    private fun pageTitle(title: String, subtitle: String) {
        content.addView(makeText(title, 25f, ink, true))
        content.addView(makeText(subtitle, 13f, muted))
    }

    private fun addTerminal(root: LinearLayout) {
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(7, 12, 18))
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        shell.addView(makeText("TERMINAL • APERÇU", 12f, accent, true))
        events.takeLast(3).forEach {
            shell.addView(makeText("› $it", 10f, muted))
        }

        root.addView(shell, LinearLayout.LayoutParams(-1, -2))
    }
}
