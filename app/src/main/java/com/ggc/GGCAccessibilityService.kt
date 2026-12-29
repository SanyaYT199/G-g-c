
package com.ggc

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class GGCAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: GGCAccessibilityService? = null
            private set
    }

    @Volatile
    private var joystickHoldActive = false

    @Volatile
    private var joystickX = 0f

    @Volatile
    private var joystickY = 0f

    @Volatile
    private var joystickStrokeEndTime = 180L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d("GGC", "Управление подключено")
    }

    fun dispatchGameGesture(
        gesture: GestureDescription
    ): Boolean {
        return dispatchGesture(gesture, null, null)
    }

    fun startJoystickHold(
        startX: Float,
        startY: Float,
        targetX: Float,
        targetY: Float
    ): Boolean {

        joystickHoldActive = true
        joystickX = targetX
        joystickY = targetY
        joystickStrokeEndTime = 180L

        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(targetX, targetY)
        }

        val stroke = GestureDescription.StrokeDescription(
            path,
            0L,
            180L,
            true
        )

        val gesture = GestureDescription.Builder()
            .addStroke(stroke)
            .build()

        return dispatchGesture(
            gesture,
            object : GestureResultCallback() {

                override fun onCompleted(
                    gestureDescription: GestureDescription
                ) {
                    continueJoystickHold(stroke)
                }

                override fun onCancelled(
                    gestureDescription: GestureDescription
                ) {
                    joystickHoldActive = false
                }
            },
            null
        )
    }

    private fun continueJoystickHold(
        previous: GestureDescription.StrokeDescription
    ) {

        val shouldContinue = joystickHoldActive
        val duration = if (shouldContinue) 1000L else 1L
        val startTime = joystickStrokeEndTime

        val path = Path().apply {
            moveTo(joystickX, joystickY)
            lineTo(joystickX, joystickY)
        }

        val next = previous.continueStroke(
            path,
            startTime,
            duration,
            shouldContinue
        )

        joystickStrokeEndTime = startTime + duration

        val gesture = GestureDescription.Builder()
            .addStroke(next)
            .build()

        dispatchGesture(
            gesture,
            object : GestureResultCallback() {

                override fun onCompleted(
                    gestureDescription: GestureDescription
                ) {
                    if (shouldContinue) {
                        continueJoystickHold(next)
                    } else {
                        joystickHoldActive = false
                    }
                }

                override fun onCancelled(
                    gestureDescription: GestureDescription
                ) {
                    joystickHoldActive = false
                }
            },
            null
        )
    }

    fun stopJoystickHold() {
        joystickHoldActive = false
    }

    fun tap(x: Float, y: Float): Boolean {

        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path,
                    0L,
                    100L
                )
            )
            .build()

        return dispatchGameGesture(gesture)
    }

    override fun onAccessibilityEvent(
        event: AccessibilityEvent?
    ) {
    }

    override fun onInterrupt() {
        joystickHoldActive = false
        Log.d("GGC", "Управление прервано")
    }

    override fun onDestroy() {
        joystickHoldActive = false

        if (instance === this) {
            instance = null
        }

        super.onDestroy()
    }
}
