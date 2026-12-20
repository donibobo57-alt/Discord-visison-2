package com.discordvision.app

class VoiceTerminalBuffer(
    private val consentPolicy: VoiceConsentPolicy,
    private val maxEvents: Int = 100
) {

    private val events = mutableListOf<VoiceEvent>()

    init {
        require(maxEvents > 0) {
            "La capacité doit être supérieure à zéro."
        }
    }

    @Synchronized
    fun add(event: VoiceEvent): Boolean {
        if (!consentPolicy.canDisplayEvent(event)) {
            return false
        }

        val cleanMemberId = event.memberId.trim()
        val cleanGuildId = event.guildId.trim()

        events.removeAll {
            it.memberId.trim() == cleanMemberId &&
                it.guildId.trim() == cleanGuildId
        }

        events.add(event)

        while (events.size > maxEvents) {
            events.removeAt(0)
        }

        return true
    }

    @Synchronized
    fun getAll(): List<VoiceEvent> {
        return events.toList()
            .sortedByDescending { it.occurredAtMillis }
    }

    @Synchronized
    fun getFormattedOutput(): String {
        return VoiceTerminalFormatter.formatAll(getAll())
    }

    @Synchronized
    fun clear() {
        events.clear()
    }

    @Synchronized
    fun size(): Int {
        return events.size
    }
}
