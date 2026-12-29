package com.ggc

import android.content.Context

class GameSessionCoordinator(
    context: Context,
    private val executor: GameActionExecutor
) {

    private val decisionEngine = GameDecisionEngine()

    private val memory = GameMemory(
        context.applicationContext
    )

    fun processObservation(
        observation: GameObservation
    ): GameAction {

        val action = decisionEngine.decide(observation)

        memory.remember(
            "Наблюдение: ${observation.visibleText.joinToString()} " +
            "| Игрок обнаружен: ${observation.playerDetected} " +
            "| Действие: $action"
        )

        executor.execute(action)

        return action
    }

    fun getMemory(): List<String> {
        return memory.getEvents().map {
            it.optString("event")
        }
    }

    fun clearMemory() {
        memory.clear()
    }
}
