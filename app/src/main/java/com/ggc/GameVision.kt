package com.ggc

import android.graphics.Bitmap

data class VisionResult(
    val screenInfo: ScreenInfo,
    val recognizedText: String,
    val timestamp: Long
)

class GameVision {

    private val analyzer = ScreenAnalyzer()
    private val textRecognizer = ScreenTextRecognizer()

    fun analyze(
        bitmap: Bitmap,
        onResult: (VisionResult) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val screenInfo = analyzer.analyze(bitmap)

        textRecognizer.recognize(
            bitmap,
            onResult = { text ->
                onResult(
                    VisionResult(
                        screenInfo = screenInfo,
                        recognizedText = text,
                        timestamp = System.currentTimeMillis()
                    )
                )
            },
            onError = onError
        )
    }

    fun close() {
        textRecognizer.close()
    }
}
