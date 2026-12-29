
package com.ggc

import org.json.JSONObject

class GameCommandParser {
    fun parse(response: String): GameAction {
        return try {
            when (JSONObject(response).optString("action").uppercase()) {
                "LOOK_AROUND" -> GameAction.LOOK_AROUND
                "MOVE_FORWARD" -> GameAction.MOVE_FORWARD
                "MOVE_BACKWARD" -> GameAction.MOVE_BACKWARD
                "MOVE_LEFT" -> GameAction.MOVE_LEFT
                "MOVE_RIGHT" -> GameAction.MOVE_RIGHT
                "MOVE_FORWARD_LEFT" -> GameAction.MOVE_FORWARD_LEFT
                "MOVE_FORWARD_RIGHT" -> GameAction.MOVE_FORWARD_RIGHT
                "MOVE_BACKWARD_LEFT" -> GameAction.MOVE_BACKWARD_LEFT
                "MOVE_BACKWARD_RIGHT" -> GameAction.MOVE_BACKWARD_RIGHT
                "JUMP" -> GameAction.JUMP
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
