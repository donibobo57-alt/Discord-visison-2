package com.discordvision.app

data class VoiceEvent(
    val memberId: String,
    val memberName: String,
    val guildId: String,
    val guildName: String,
    val channelId: String,
    val channelName: String,
    val occurredAtMillis: Long = System.currentTimeMillis(),
    val memberHasConsented: Boolean = false
) {
    val channelUrl: String
        get() = "https://discord.com/channels/$guildId/$channelId"

    val isDisplayable: Boolean
        get() = memberHasConsented
}
