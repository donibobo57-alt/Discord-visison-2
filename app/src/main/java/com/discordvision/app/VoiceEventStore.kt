package com.discordvision.app

object VoiceEventStore {

    private val events = mutableListOf<VoiceEvent>()

    @Synchronized
    fun add(event: VoiceEvent) {
        if (!event.memberHasConsented) return

        events.removeAll {
            it.memberId == event.memberId &&
            it.guildId == event.guildId
        }

        events.add(event)
    }

    @Synchronized
    fun getAll(): List<VoiceEvent> {
        return events.toList()
            .sortedByDescending { it.occurredAtMillis }
    }

    @Synchronized
    fun clear() {
        events.clear()
    }
}
