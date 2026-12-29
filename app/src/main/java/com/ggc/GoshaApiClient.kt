package com.ggc

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GoshaApiClient(
    private val serverUrl: String
) {

    fun sendObservation(
        observation: GameObservation
    ): String? {

        return try {
            val connection =
                URL("$serverUrl/game/observe")
                    .openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 10000
            connection.readTimeout = 15000
            connection.doOutput = true
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            val body = JSONObject().apply {
                put("visibleText", JSONObject.wrap(
                    observation.visibleText
                ))
                put("playerDetected", observation.playerDetected)
                put("gameLoaded", observation.gameLoaded)
            }

            connection.outputStream.use {
                it.write(body.toString().toByteArray())
            }

            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader().use {
                    it.readText()
                }
            } else {
                null
            }.also {
                connection.disconnect()
            }

        } catch (_: Exception) {
            null
        }
    }
}
