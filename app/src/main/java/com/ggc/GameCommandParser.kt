package com.ggc

import org.json.JSONObject

class GameCommandParser {

    fun parse(response: String): GameAction {
        return try {
            val json = JSONObject(response)

            when (
                json.optString("action").uppercase()
            ) {
                "LOOK_AROUND" -> GameAction.LOOK_AROUND
                "MOVE_FORWARD" -> GameAction.MOVE_FORWARD
                "MOVE_BACKWARD" -> GameAction.MOVE_BACKWARD
                "MOVE_LEFT" -> GameAction.MOVE_LEFT
                "MOVE_RIGHT" -> GameAction.MOVE_RIGHT
                "STOP" -> GameAction.STOP
                "CHAT" -> GameAction.CHAT
                "INTERACT" -> GameAction.INTERACT
                else -> GameAction.WAIT
            }
        } catch (_: Exception) {
            GameAction.WAIT
        }
    }
}
