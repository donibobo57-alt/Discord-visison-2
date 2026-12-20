package com.discordvision.app

enum class ConsentStatus {
    PENDING,
    ACCEPTED,
    REFUSED,
    REVOKED
}

data class VoiceConsentRequest(
    val memberId: String,
    val guildId: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val status: ConsentStatus = ConsentStatus.PENDING
) {

    fun accept(actorId: String): VoiceConsentRequest {
        require(actorId == memberId) {
            "Seul le membre concerné peut accepter."
        }

        require(status == ConsentStatus.PENDING) {
            "Cette demande n'est plus en attente."
        }

        return copy(status = ConsentStatus.ACCEPTED)
    }

    fun refuse(actorId: String): VoiceConsentRequest {
        require(actorId == memberId) {
            "Seul le membre concerné peut refuser."
        }

        require(status == ConsentStatus.PENDING) {
            "Cette demande n'est plus en attente."
        }

        return copy(status = ConsentStatus.REFUSED)
    }

    fun revoke(actorId: String): VoiceConsentRequest {
        require(actorId == memberId) {
            "Seul le membre concerné peut retirer son accord."
        }

        require(status == ConsentStatus.ACCEPTED || status == ConsentStatus.PENDING) {
            "Impossible de révoquer cette demande dans son état actuel."
        }

        return copy(status = ConsentStatus.REVOKED)
    }

    fun toConsentRecord(
        grantedAtMillis: Long = System.currentTimeMillis(),
        expiresAtMillis: Long? = null
    ): VoiceConsentRecord? {
        if (status != ConsentStatus.ACCEPTED) return null

        return VoiceConsentRecord(
            memberId = memberId,
            guildId = guildId,
            grantedAtMillis = grantedAtMillis,
            expiresAtMillis = expiresAtMillis
        )
    }
}
