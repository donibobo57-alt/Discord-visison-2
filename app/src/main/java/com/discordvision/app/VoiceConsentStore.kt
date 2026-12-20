package com.discordvision.app

object TrackedMemberStore {

    private val trackedMembers = mutableSetOf<String>()

    @Synchronized
    fun track(memberId: String) {
        val cleanId = memberId.trim()
        if (cleanId.isNotBlank()) {
            trackedMembers.add(cleanId)
        }
    }

    @Synchronized
    fun untrack(memberId: String) {
        trackedMembers.remove(memberId.trim())
    }

    @Synchronized
    fun isTracked(memberId: String): Boolean {
        return memberId.trim() in trackedMembers
    }

    @Synchronized
    fun getTrackedMembers(): Set<String> {
        return trackedMembers.toSet()
    }

    @Synchronized
    fun clear() {
        trackedMembers.clear()
    }
}
