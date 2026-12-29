
package com.ggc

import android.graphics.Path
import android.accessibilityservice.GestureDescription

class GameController(
    private val service: GGCAccessibilityService
) {

    fun tap(x: Float, y: Float): Boolean {
        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(path, 0L, 100L)
            )
            .build()

        return service.dispatchGameGesture(gesture)
    }

    fun swipe(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        duration: Long = 500
    ): Boolean {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(path, 0L, duration)
            )
            .build()

        return service.dispatchGameGesture(gesture)
    }

    fun holdJoystick(
        startX: Float,
        startY: Float,
        targetX: Float,
        targetY: Float
    ): Boolean {
        return service.startJoystickHold(
            startX, startY, targetX, targetY
        )
    }

    fun releaseJoystick() {
        service.stopJoystickHold()
    }
}
