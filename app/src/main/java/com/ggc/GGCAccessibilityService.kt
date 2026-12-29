
package com.ggc

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class GGCAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: GGCAccessibilityService? = null
            private set
    }

    private val handler = Handler(Looper.getMainLooper())

    @Volatile private var joystickHoldActive = false
    @Volatile private var joystickX = 0f
    @Volatile private var joystickY = 0f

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

        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(targetX, targetY)
        }

        val stroke = GestureDescription.StrokeDescription(
            path, 0L, 180L, true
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
        val continuing = joystickHoldActive

        val path = Path().apply {
            moveTo(joystickX, joystickY)
            lineTo(joystickX, joystickY)
        }

        val next = previous.continueStroke(
            path,
            0L,
            if (continuing) 1000L else 1L,
            continuing
        )

        val gesture = GestureDescription.Builder()
            .addStroke(next)
            .build()

        dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(
                    gestureDescription: GestureDescription
                ) {
                    if (continuing) {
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
                    path, 0L, 100L
                )
            )
            .build()

        return dispatchGameGesture(gesture)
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
                GestureDescription.StrokeDescription(
                    path, 0L, duration
                )
            )
            .build()

        return dispatchGameGesture(gesture)
    }

    // Поиск поля ввода
    private fun findEditableNodes(
        node: AccessibilityNodeInfo,
        result: MutableList<AccessibilityNodeInfo>
    ) {
        if (node.isEditable && node.isEnabled) {
            result.add(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findEditableNodes(child, result)
        }
    }

    // Ввод сообщения
    fun typeText(message: String): Boolean {
        val root = rootInActiveWindow ?: return false

        return try {
            val fields = mutableListOf<AccessibilityNodeInfo>()
            findEditableNodes(root, fields)

            val field = fields.firstOrNull() ?: return false

            val arguments = Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    message
                )
            }

            field.performAction(
                AccessibilityNodeInfo.ACTION_SET_TEXT,
                arguments
            )
        } catch (e: Exception) {
            Log.e("GGC", "Ошибка ввода текста", e)
            false
        }
    }

    // Открытие чата и отправка сообщения
    fun sendChatMessage(message: String) {
        val width = resources.displayMetrics.widthPixels
        val height = resources.displayMetrics.heightPixels

        tap(width * 0.072f, height * 0.134f)

        handler.postDelayed({
            val entered = typeText(message)

            if (entered) {
                handler.postDelayed({
                    tap(width * 0.958f, height * 0.336f)
                    Log.d("GGC", "Сообщение отправлено")
                }, 500)
            } else {
                Log.e(
                    "GGC",
                    "Не удалось найти поле ввода чата"
                )
            }
        }, 900)
    }

    override fun onAccessibilityEvent(
        event: AccessibilityEvent?
    ) {}

    override fun onInterrupt() {
        joystickHoldActive = false
    }

    override fun onDestroy() {
        joystickHoldActive = false
        handler.removeCallbacksAndMessages(null)

        if (instance === this) {
            instance = null
        }

        super.onDestroy()
    }
}
