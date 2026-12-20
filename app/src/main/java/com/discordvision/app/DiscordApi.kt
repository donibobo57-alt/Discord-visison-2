package com.discordvision.app

import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DiscordApi {

    private val client = OkHttpClient()

    suspend fun checkUserToken(rawToken: String): String {
        return withContext(Dispatchers.IO) {
            val token = rawToken.removePrefix("Bot ").trim()

            val request = Request.Builder()
                .url("https://discord.com/api/v10/users/@me")
                .header("Authorization", token)
                .header("User-Agent", "DiscordVision/1.0")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val body = response.body?.string().orEmpty()
                        "Connexion réussie : $body"
                    }
                    401 -> "Token invalide."
                    403 -> "Accès refusé."
                    else -> "Erreur Discord : ${response.code}"
                }
            }
        }
    }
}
