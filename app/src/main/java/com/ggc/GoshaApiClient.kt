
package com.ggc

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GoshaApiClient(
    serverUrl: String,
    private val apiKey: String
) {
    private val baseUrl = serverUrl.trimEnd('/')

    fun sendObservation(observation: GameObservation): String? {
        var connection: HttpURLConnection? = null

        return try {
            connection = URL("$baseUrl/game/observe")
                .openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 10000
            connection.readTimeout = 40000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-API-Key", apiKey)

            val body = JSONObject().apply {
                put("visibleText", JSONObject.wrap(observation.visibleText))
                put("playerDetected", observation.playerDetected)
                put("gameLoaded", observation.gameLoaded)
            }

            connection.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            stream?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
