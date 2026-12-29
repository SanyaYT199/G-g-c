package com.ggc

enum class GameAction {
    LOOK_AROUND,
    LOOK_UP,
    LOOK_DOWN,

    MOVE_FORWARD,
    MOVE_BACKWARD,
    MOVE_LEFT,
    MOVE_RIGHT,
    MOVE_FORWARD_LEFT,
    MOVE_FORWARD_RIGHT,
    MOVE_BACKWARD_LEFT,
    MOVE_BACKWARD_RIGHT,

    JUMP,
    STOP,
    CHAT,
    INTERACT,

    OPEN_BUILD_MENU,
    PLACE_BLOCK,

    WAIT
}

data class GameObservation(
    val visibleText: List<String> = emptyList(),
    val playerDetected: Boolean = false,
    val gameLoaded: Boolean = false,
    val screenshotBase64: String? = null
)

class GameDecisionEngine {

    fun decide(observation: GameObservation): GameAction {
        if (!observation.gameLoaded) {
            return GameAction.WAIT
        }

        if (!observation.playerDetected) {
            return GameAction.LOOK_AROUND
        }

        return GameAction.MOVE_FORWARD
    }
}
