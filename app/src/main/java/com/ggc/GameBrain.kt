
package com.ggc

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

class GameBrain(
    serverUrl: String,
    apiKey: String
) {

    private val api = GoshaApiClient(serverUrl, apiKey)
    private val parser = GameCommandParser()

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var busy = false

    fun think(
        observation: GameObservation,
        onDecision: (GameAction) -> Unit,
        onError: (String) -> Unit
    ) {
        synchronized(this) {
            if (busy) return
            busy = true
        }

        executor.execute {
            try {
                val response = api.sendObservation(observation)

                if (response == null) {
                    mainHandler.post {
                        onError("Не удалось связаться с сервером Гоши. Проверь подключение и API-ключ.")
                    }
                    return@execute
                }

                val action = parser.parse(response)

                mainHandler.post {
                    onDecision(action)
                }

            } catch (error: Exception) {
                mainHandler.post {
                    onError(error.message ?: "Ошибка ИИ")
                }
            } finally {
                synchronized(this) {
                    busy = false
                }
            }
        }
    }

    fun close() {
        executor.shutdownNow()
    }
}
