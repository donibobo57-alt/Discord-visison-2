package com.discordvision.app

data class VoiceConsentRecord(
    val memberId: String,
    val guildId: String,
    val grantedAtMillis: Long,
    val expiresAtMillis: Long? = null,
    val revokedAtMillis: Long? = null
) {

    fun isValid(now: Long = System.currentTimeMillis()): Boolean {
        if (memberId.isBlank() || guildId.isBlank()) {
            return false
        }

        if (revokedAtMillis != null) {
            return false
        }

        if (grantedAtMillis > now) {
            return false
        }

        return expiresAtMillis == null || expiresAtMillis > now
    }

    fun revoke(now: Long = System.currentTimeMillis()): VoiceConsentRecord {
        return copy(revokedAtMillis = now)
    }
}
