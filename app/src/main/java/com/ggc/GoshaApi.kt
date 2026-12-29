package com.ggc

import java.net.HttpURLConnection
import java.net.URL

class GoshaApi(
    private val serverUrl: String,
    private val apiKey: String
) {
    fun checkConnection(): String {
        val connection = URL(
            "$serverUrl/health"
        ).openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            connection.inputStream.bufferedReader().use {
                it.readText()
            }
        } finally {
            connection.disconnect()
        }
    }

    fun getNextCommand(): String {
        val connection = URL(
            "$serverUrl/api/commands/next"
        ).openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.setRequestProperty("X-API-Key", apiKey)
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            connection.inputStream.bufferedReader().use {
                it.readText()
            }
        } finally {
            connection.disconnect()
        }
    }
}
