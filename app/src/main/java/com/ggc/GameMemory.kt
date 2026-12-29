package com.ggc

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GameMemory(context: Context) {

    private val preferences = context.getSharedPreferences(
        "ggc_game_memory",
        Context.MODE_PRIVATE
    )

    fun remember(event: String) {
        val events = getEvents().toMutableList()

        events.add(
            JSONObject().apply {
                put("event", event)
                put("time", System.currentTimeMillis())
            }
        )

        while (events.size > 200) {
            events.removeAt(0)
        }

        val array = JSONArray()

        events.forEach {
            array.put(it)
        }

        preferences.edit()
            .putString("events", array.toString())
            .apply()
    }

    fun getEvents(): List<JSONObject> {
        val saved = preferences.getString("events", "[]")

        return try {
            val array = JSONArray(saved)
            (0 until array.length()).map {
                array.getJSONObject(it)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clear() {
        preferences.edit()
            .remove("events")
            .apply()
    }
}
