
package com.ggc

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import kotlin.random.Random

class GameBrain(
    serverUrl: String,
    apiKey: String
) {
    private val executor = Executors.newSingleThreadScheduledExecutor()
    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var running = false

    private var lastAction: GameAction? = null
    private var sameActionCount = 0

    fun think(
        observation: GameObservation,
        onDecision: (GameAction) -> Unit,
        onError: (String) -> Unit
    ) {
        if (running) return
        running = true

        executor.execute {
            try {
                val action = chooseAction()

                handler.post {
                    onDecision(action)
                    running = false
                }
            } catch (e: Exception) {
                handler.post {
                    onError(e.message ?: "Ошибка поведения")
                    running = false
                }
            }
        }
    }

    private fun chooseAction(): GameAction {
        val actions = listOf(
            GameAction.MOVE_FORWARD,
            GameAction.MOVE_LEFT,
            GameAction.MOVE_RIGHT,
            GameAction.MOVE_FORWARD_LEFT,
            GameAction.MOVE_FORWARD_RIGHT,
            GameAction.JUMP,
            GameAction.LOOK_AROUND
        )

        var next = actions.random()

        if (next == lastAction) {
            sameActionCount++
        } else {
            sameActionCount = 0
        }

        if (sameActionCount >= 2) {
            next = actions.filter { it != lastAction }.random()
            sameActionCount = 0
        }

        lastAction = next
        return next
    }

    fun close() {
        running = false
        executor.shutdownNow()
    }
}
