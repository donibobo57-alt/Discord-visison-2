package com.discordvision.app

object VoiceEventFilter {

    fun filterConsentedEvents(
        events: List<VoiceEvent>
    ): List<VoiceEvent> {
        return events
            .filter { it.memberHasConsented }
            .sortedByDescending { it.occurredAtMillis }
    }

    fun latestConsentedEvent(
        events: List<VoiceEvent>
    ): VoiceEvent? {
        return filterConsentedEvents(events).firstOrNull()
    }
}
