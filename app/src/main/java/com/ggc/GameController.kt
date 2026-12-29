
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
                GestureDescription.StrokeDescription(path, 0L, 120L)
            )
            .build()

        return service.dispatchGameGesture(gesture)
    }

    fun press(x: Float, y: Float, duration: Long = 250L): Boolean {
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x + 1f, y + 1f)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(path, 0L, duration)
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

    fun drive(
        gas: Boolean = false,
        brake: Boolean = false,
        left: Boolean = false,
        right: Boolean = false
    ): Boolean {
        return service.startVehicleHold(
            gas = gas,
            brake = brake,
            left = left,
            right = right
        )
    }

    fun stopDriving() {
        service.stopVehicleHold()
    }

    fun enterVehicle(): Boolean {
        return tap(2230f, 1280f)
    }

    fun honk(): Boolean {
        return tap(2030f, 1460f)
    }
}
