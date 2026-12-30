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

    @Volatile
    private var joystickHoldActive = false

    @Volatile
    private var joystickX = 0f

    @Volatile
    private var joystickY = 0f

    private data class VehicleTouch(
        val x: Float,
        val y: Float,
        val stroke: GestureDescription.StrokeDescription
    )

    @Volatile
    private var vehicleHoldActive = false

    private var vehicleTouches = emptyList<VehicleTouch>()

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
        stopVehicleHold()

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
                    Log.w("GGC", "Удержание движения отменено")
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

    fun startVehicleHold(
        gas: Boolean = false,
        brake: Boolean = false,
        left: Boolean = false,
        right: Boolean = false
    ): Boolean {

        if (left && right) return false
        if (gas && brake) return false

        val points = mutableListOf<Pair<Float, Float>>()

        // Опущенные координаты газа и заднего хода.
        if (gas) points.add(2700f to 1500f)
        if (brake) points.add(2700f to 1600f)

        if (left) points.add(400f to 1440f)
        if (right) points.add(750f to 1440f)

        if (points.isEmpty()) return false

        stopJoystickHold()
        stopVehicleHold()

        vehicleHoldActive = true

        val touches = points.map { point ->
            val path = Path().apply {
                moveTo(point.first, point.second)
                lineTo(point.first, point.second)
            }

            val stroke = GestureDescription.StrokeDescription(
                path, 0L, 180L, true
            )

            VehicleTouch(
                point.first,
                point.second,
                stroke
            )
        }

        vehicleTouches = touches

        val builder = GestureDescription.Builder()

        touches.forEach {
            builder.addStroke(it.stroke)
        }

        return dispatchGesture(
            builder.build(),
            object : GestureResultCallback() {
                override fun onCompleted(
                    gestureDescription: GestureDescription
                ) {
                    continueVehicleHold(touches)
                }

                override fun onCancelled(
                    gestureDescription: GestureDescription
                ) {
                    vehicleHoldActive = false
                    vehicleTouches = emptyList()
                    Log.w("GGC", "Удержание транспорта отменено")
                }
            },
            null
        )
    }

    private fun continueVehicleHold(
        previousTouches: List<VehicleTouch>
    ) {
        val continuing = vehicleHoldActive

        val nextTouches = previousTouches.map { touch ->
            val path = Path().apply {
                moveTo(touch.x, touch.y)
                lineTo(touch.x, touch.y)
            }

            VehicleTouch(
                touch.x,
                touch.y,
                touch.stroke.continueStroke(
                    path,
                    0L,
                    if (continuing) 1000L else 1L,
                    continuing
                )
            )
        }

        val builder = GestureDescription.Builder()

        nextTouches.forEach {
            builder.addStroke(it.stroke)
        }

        dispatchGesture(
            builder.build(),
            object : GestureResultCallback() {
                override fun onCompleted(
                    gestureDescription: GestureDescription
                ) {
                    if (continuing) {
                        vehicleTouches = nextTouches
                        continueVehicleHold(nextTouches)
                    } else {
                        vehicleHoldActive = false
                        vehicleTouches = emptyList()
                    }
                }

                override fun onCancelled(
                    gestureDescription: GestureDescription
                ) {
                    vehicleHoldActive = false
                    vehicleTouches = emptyList()
                }
            },
            null
        )
    }

    fun stopVehicleHold() {
        vehicleHoldActive = false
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

    private fun tapWithCallback(
        x: Float,
        y: Float,
        onCompleted: () -> Unit,
        onFailed: () -> Unit
    ) {
        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path, 0L, 120L
                )
            )
            .build()

        val accepted = dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(
                    gestureDescription: GestureDescription
                ) {
                    onCompleted()
                }

                override fun onCancelled(
                    gestureDescription: GestureDescription
                ) {
                    onFailed()
                }
            },
            null
        )

        if (!accepted) onFailed()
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

    fun sendChatMessage(message: String) {
        stopJoystickHold()
        stopVehicleHold()

        val width = resources.displayMetrics.widthPixels
        val height = resources.displayMetrics.heightPixels

        tapWithCallback(
            width * 0.072f,
            height * 0.134f,

            onCompleted = {
                handler.postDelayed({
                    val entered = typeText(message)

                    if (!entered) {
                        Log.e("GGC", "Не удалось ввести сообщение")
                        return@postDelayed
                    }

                    handler.postDelayed({
                        tapWithCallback(
                            width * 0.958f,
                            height * 0.336f,
                            onCompleted = {
                                Log.d("GGC", "Отправка выполнена")
                            },
                            onFailed = {
                                Log.e("GGC", "Не удалось отправить")
                            }
                        )
                    }, 700)
                }, 900)
            },

            onFailed = {
                Log.e("GGC", "Не удалось открыть чат")
            }
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
        joystickHoldActive = false
        vehicleHoldActive = false
    }

    override fun onDestroy() {
        joystickHoldActive = false
        vehicleHoldActive = false
        vehicleTouches = emptyList()

        handler.removeCallbacksAndMessages(null)

        if (instance === this) {
            instance = null
        }

        super.onDestroy()
    }
}
