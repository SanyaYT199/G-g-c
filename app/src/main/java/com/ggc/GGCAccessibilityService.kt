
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

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d("GGC", "Управление подключено")
    }

    fun dispatchGameGesture(
        gesture: GestureDescription
    ): Boolean {
        return dispatchGesture(
            gesture,
            null,
            null
        )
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
        Log.d("GGC", "Управление прервано")
    }

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }

        super.onDestroy()
    }
}
