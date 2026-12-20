package com.discordvision.app

class AccountConnection {

    private val discordApi = DiscordApi()

    suspend fun connect(token: String): ConnectionResult {
        if (token.isBlank()) {
            return ConnectionResult(false, "Entre le token de ton compte.")
        }

        return try {
            val result = discordApi.checkUserToken(token)

            if (result.startsWith("Connexion réussie")) {
                ConnectionResult(true, "Compte authentifié.")
            } else {
                ConnectionResult(false, result)
            }
        } catch (exception: Exception) {
            ConnectionResult(
                false,
                "Impossible de joindre Discord : ${exception.message ?: "erreur réseau"}"
            )
        }
    }
}

data class ConnectionResult(
    val success: Boolean,
    val message: String
)
