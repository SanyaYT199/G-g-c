package com.ggc

enum class GameAction {
    LOOK_AROUND,
    MOVE_FORWARD,
    MOVE_BACKWARD,
    MOVE_LEFT,
    MOVE_RIGHT,
    STOP,
    CHAT,
    INTERACT,
    WAIT
}

data class GameObservation(
    val visibleText: List<String> = emptyList(),
    val playerDetected: Boolean = false,
    val gameLoaded: Boolean = false
)

class GameDecisionEngine {

    fun decide(observation: GameObservation): GameAction {
        if (!observation.gameLoaded) {
            return GameAction.WAIT
        }

        val text = observation.visibleText
            .joinToString(" ")
            .lowercase()

        if ("connect" in text || "подключ" in text) {
            return GameAction.WAIT
        }

        if (!observation.playerDetected) {
            return GameAction.LOOK_AROUND
        }

        return GameAction.MOVE_FORWARD
    }
}
