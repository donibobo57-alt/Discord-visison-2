package com.discordvision.app

import org.json.JSONObject

data class GatewayMessage(
    val opcode: Int,
    val eventName: String?,
    val sequence: Long?,
    val data: JSONObject?
) {
    companion object {
        fun parse(json: String): GatewayMessage? {
            if (json.isBlank()) return null

            return try {
                val root = JSONObject(json)

                val rawEvent = root.optString("t", "").trim()
                val eventName = rawEvent.takeIf {
                    it.isNotEmpty() && !it.equals("null", ignoreCase = true)
                }

                val sequence = if (root.isNull("s")) {
                    null
                } else {
                    root.optLong("s")
                }

                GatewayMessage(
                    opcode = root.optInt("op", -1),
                    eventName = eventName,
                    sequence = sequence,
                    data = root.optJSONObject("d")
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
