package com.discordvision.app

class VoiceDashboardController(
    private val dashboard: VoiceDashboardView,
    private val consentPolicy: VoiceConsentPolicy? = null
) {

    fun onConnected() {
        dashboard.updateStatus("Connecté")
    }

    fun onDisconnected() {
        dashboard.updateStatus("Déconnecté")
    }

    fun onConnectionError(message: String) {
        val cleanMessage = message.trim().ifEmpty { "inconnue" }
        dashboard.updateStatus("Erreur : $cleanMessage")
    }

    fun onVoiceEvent(event: VoiceEvent) {
        val allowed = consentPolicy?.canDisplayEvent(event)
            ?: (event.memberHasConsented && event.isDisplayable)

        if (!allowed) {
            return
        }

        dashboard.addVoiceEvent(event)
    }

    fun renderBuffer(buffer: VoiceTerminalBuffer) {
        dashboard.renderBuffer(buffer)
    }

    fun clear() {
        dashboard.clearDashboard()
    }
}
