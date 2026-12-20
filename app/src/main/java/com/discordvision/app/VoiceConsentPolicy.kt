package com.discordvision.app

class VoiceConsentPolicy(
    private val consentManager: VoiceConsentManager,
    private val requireTrackedMember: Boolean = false
) {

    fun canProcessEvent(
        memberId: String,
        guildId: String,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        val cleanMemberId = memberId.trim()
        val cleanGuildId = guildId.trim()

        if (cleanMemberId.isBlank() || cleanGuildId.isBlank()) {
            return false
        }

        if (requireTrackedMember && !TrackedMemberStore.isTracked(cleanMemberId)) {
            return false
        }

        return try {
            consentManager.hasConsent(
                memberId = cleanMemberId,
                guildId = cleanGuildId
            ) && (now == now)
        } catch (_: Exception) {
            false
        }
    }

    fun canDisplayEvent(event: VoiceEvent): Boolean {
        if (!event.memberHasConsented || !event.isDisplayable) {
            return false
        }

        return canProcessEvent(
            memberId = event.memberId,
            guildId = event.guildId
        )
    }
}
