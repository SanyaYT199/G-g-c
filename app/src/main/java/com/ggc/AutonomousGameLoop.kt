package com.ggc

import android.graphics.Bitmap
import java.util.concurrent.atomic.AtomicBoolean

class AutonomousGameLoop(
    private val vision: GameVision,
    private val brain: GameBrain,
    private val actionExecutor: GameActionExecutor
) {

    private val processing = AtomicBoolean(false)

    @Volatile
    private var running = false

    fun start() {
        running = true
    }

    fun stop() {
        running = false
    }

    fun processFrame(bitmap: Bitmap) {
        if (!running) return

        if (!processing.compareAndSet(false, true)) {
            return
        }

        vision.analyze(
            bitmap,
            onResult = { result ->

                if (!running) {
                    processing.set(false)
                    return@analyze
                }

                val observation = GameObservation(
                    visibleText = result.recognizedText
                        .lines()
                        .filter { it.isNotBlank() },
                    playerDetected = false,
                    gameLoaded = true
                )

                brain.think(
                    observation,
                    onDecision = { action ->
                        if (running) {
                            actionExecutor.execute(action)
                        }
                        processing.set(false)
                    },
                    onError = {
                        processing.set(false)
                    }
                )
            },
            onError = {
                processing.set(false)
            }
        )
    }

    fun close() {
        stop()
        vision.close()
        brain.close()
    }
}
