package com.discordvision.app

object DiscordGatewayConfig {

    const val GATEWAY_URL =
        "wss://gateway.discord.gg/?v=10&encoding=json"

    // Intention nécessaire pour recevoir les informations
    // des serveurs et les changements d'état vocal.
    const val GUILDS_INTENT = 1 shl 0
    const val GUILD_VOICE_STATES_INTENT = 1 shl 7

    const val REQUIRED_INTENTS =
        GUILDS_INTENT or GUILD_VOICE_STATES_INTENT

    const val HEARTBEAT_INTERVAL_DEFAULT = 45_000L

    const val API_VERSION = 10
}
