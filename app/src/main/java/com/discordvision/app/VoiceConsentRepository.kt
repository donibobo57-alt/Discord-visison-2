package com.discordvision.app

class VoiceConsentRepository(
    private val syncTrackedMembers: (memberId: String, tracked: Boolean) -> Unit = { id, tracked ->
        if (tracked) TrackedMemberStore.track(id) else TrackedMemberStore.untrack(id)
    }
) {

    private val requests = mutableMapOf<String, VoiceConsentRequest>()
    private val records = mutableMapOf<String, VoiceConsentRecord>()

    private fun key(
        memberId: String,
        guildId: String
    ): String = "${guildId.trim()}:${memberId.trim()}"

    @Synchronized
    fun createRequest(
        memberId: String,
        guildId: String
    ): VoiceConsentRequest {
        val cleanMemberId = memberId.trim()
        val cleanGuildId = guildId.trim()
        require(cleanMemberId.isNotBlank())
        require(cleanGuildId.isNotBlank())

        val request = VoiceConsentRequest(
            memberId = cleanMemberId,
            guildId = cleanGuildId
        )

        requests[key(cleanMemberId, cleanGuildId)] = request
        return request
    }

    @Synchronized
    fun getRequest(
        memberId: String,
        guildId: String
    ): VoiceConsentRequest? {
        return requests[key(memberId, guildId)]
    }

    @Synchronized
    fun updateRequest(
        request: VoiceConsentRequest,
        expiresAtMillis: Long? = null
    ) {
        val k = key(request.memberId, request.guildId)
        requests[k] = request

        when (request.status) {
            ConsentStatus.ACCEPTED -> {
                val record = request.toConsentRecord(expiresAtMillis = expiresAtMillis)
                if (record != null) {
                    records[k] = record
                }
                syncTrackedMembers(request.memberId.trim(), true)
            }

            ConsentStatus.REVOKED, ConsentStatus.REFUSED -> {
                records[k]?.let { records[k] = it.revoke() }
                if (!hasAnyValidConsentForMember(request.memberId)) {
                    syncTrackedMembers(request.memberId.trim(), false)
                }
            }

            ConsentStatus.PENDING -> Unit
        }
    }

    @Synchronized
    fun hasValidConsent(
        memberId: String,
        guildId: String,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        val k = key(memberId, guildId)
        val request = requests[k] ?: return false
        if (request.status != ConsentStatus.ACCEPTED) return false

        val record = records[k] ?: return true
        return record.isValid(now)
    }

    @Synchronized
    fun deleteRequest(
        memberId: String,
        guildId: String
    ) {
        val cleanMemberId = memberId.trim()
        val k = key(cleanMemberId, guildId)
        requests.remove(k)
        records.remove(k)

        if (!hasAnyValidConsentForMember(cleanMemberId)) {
            syncTrackedMembers(cleanMemberId, false)
        }
    }

    @Synchronized
    fun clear() {
        val previousMembers = requests.values.map { it.memberId.trim() }.toSet()
        requests.clear()
        records.clear()
        previousMembers.forEach { syncTrackedMembers(it, false) }
    }

    private fun hasAnyValidConsentForMember(
        memberId: String,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        val cleanId = memberId.trim()
        return requests.keys.any { k ->
            val parts = k.split(":", limit = 2)
            parts.size == 2 && parts[1] == cleanId && hasValidConsent(cleanId, parts[0], now)
        }
    }
}
