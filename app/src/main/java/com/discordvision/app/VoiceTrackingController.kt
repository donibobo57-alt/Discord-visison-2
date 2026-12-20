package com.discordvision.app

import org.json.JSONObject

class VoiceTrackingController(
    private val eventStore: VoiceEventStore,
    private val isMemberTracked: (String) -> Boolean = TrackedMemberStore::isTracked,
    private val onEvent: (VoiceEvent) -> Unit,
    private val onStatus: (String) -> Unit
) {

    private var gateway: DiscordGateway? = null

    private val eventListener = VoiceEventListener(
        eventStore = eventStore,
        isMemberTracked = isMemberTracked,
        onEvent = onEvent
    )

    fun trackMember(memberId: String) {
        val cleanId = memberId.trim()
        if (cleanId.isBlank()) return

        TrackedMemberStore.track(cleanId)
        onStatus("Membre suivi ajouté : $cleanId")
    }

    fun untrackMember(memberId: String) {
        val cleanId = memberId.trim()
        if (cleanId.isBlank()) return

        TrackedMemberStore.untrack(cleanId)
        onStatus("Membre retiré du suivi : $cleanId")
    }

    fun start(token: String) {
        if (gateway != null) {
            onStatus("Le suivi est déjà actif.")
            return
        }

        val connection = DiscordGateway(
            isMemberTracked = isMemberTracked,
            onVoiceStateUpdate = { data: JSONObject ->
                eventListener.handle(data)
            },
            onStatus = onStatus
        )

        gateway = connection
        connection.connect(token)
    }

    fun stop() {
        gateway?.disconnect()
        gateway = null
        onStatus("Suivi arrêté.")
    }
}
