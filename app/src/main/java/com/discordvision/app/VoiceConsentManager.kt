package com.discordvision.app

class VoiceConsentManager(
    private val repository: VoiceConsentRepository
) {

    fun request(
        memberId: String,
        guildId: String
    ): VoiceConsentRequest {
        return repository.createRequest(
            memberId = memberId,
            guildId = guildId
        )
    }

    fun accept(
        memberId: String,
        guildId: String,
        actorId: String,
        expiresAtMillis: Long? = null
    ): VoiceConsentRequest {
        val updated = requireRequest(memberId, guildId).accept(actorId)
        repository.updateRequest(
            request = updated,
            expiresAtMillis = expiresAtMillis
        )
        return updated
    }

    fun refuse(
        memberId: String,
        guildId: String,
        actorId: String
    ): VoiceConsentRequest {
        val updated = requireRequest(memberId, guildId).refuse(actorId)
        repository.updateRequest(updated)
        return updated
    }

    fun revoke(
        memberId: String,
        guildId: String,
        actorId: String
    ): VoiceConsentRequest {
        val updated = requireRequest(memberId, guildId).revoke(actorId)
        repository.updateRequest(updated)
        return updated
    }

    fun hasConsent(
        memberId: String,
        guildId: String,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        return repository.hasValidConsent(
            memberId = memberId,
            guildId = guildId,
            now = now
        )
    }

    private fun requireRequest(
        memberId: String,
        guildId: String
    ): VoiceConsentRequest {
        return repository.getRequest(memberId, guildId)
            ?: throw IllegalStateException("Aucune demande trouvée.")
    }
}
