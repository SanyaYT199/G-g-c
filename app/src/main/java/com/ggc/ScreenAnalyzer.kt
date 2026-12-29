package com.ggc

import android.graphics.Bitmap
import android.graphics.Color

data class ScreenInfo(
    val width: Int,
    val height: Int,
    val averageBrightness: Int,
    val centerColor: Int
)

class ScreenAnalyzer {

    fun analyze(bitmap: Bitmap): ScreenInfo {
        val width = bitmap.width
        val height = bitmap.height

        val centerX = width / 2
        val centerY = height / 2

        val centerColor = bitmap.getPixel(centerX, centerY)

        var brightnessSum = 0L
        var samples = 0

        val stepX = (width / 20).coerceAtLeast(1)
        val stepY = (height / 20).coerceAtLeast(1)

        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                val color = bitmap.getPixel(x, y)

                brightnessSum += (
                    Color.red(color) +
                    Color.green(color) +
                    Color.blue(color)
                ) / 3

                samples++
                x += stepX
            }
            y += stepY
        }

        val brightness = if (samples > 0) {
            (brightnessSum / samples).toInt()
        } else {
            0
        }

        return ScreenInfo(
            width = width,
            height = height,
            averageBrightness = brightness,
            centerColor = centerColor
        )
    }
}
