
package com.ggc

import android.os.Handler
import android.os.Looper

class GameActionExecutor(
    private val controller: GameController,
    private val screenWidth: Int,
    private val screenHeight: Int
) {
    private val handler = Handler(Looper.getMainLooper())

    private fun x(r: Float) = screenWidth * r
    private fun y(r: Float) = screenHeight * r

    fun execute(action: GameAction): Boolean {
        return when (action) {

            // Поворот камеры
            GameAction.LOOK_AROUND -> {
                controller.releaseJoystick()
                controller.swipe(
                    x(0.75f), y(0.55f),
                    x(0.90f), y(0.55f),
                    500
                )
            }

            // Взгляд вверх и вниз
            GameAction.LOOK_UP -> lookVertical(true)
            GameAction.LOOK_DOWN -> lookVertical(false)

            // Передвижение
            GameAction.MOVE_FORWARD -> move(0f, -0.12f)
            GameAction.MOVE_BACKWARD -> move(0f, 0.12f)

            GameAction.MOVE_LEFT,
            GameAction.MOVE_FORWARD_LEFT -> turnThenMove(true, false)

            GameAction.MOVE_RIGHT,
            GameAction.MOVE_FORWARD_RIGHT -> turnThenMove(false, false)

            GameAction.MOVE_BACKWARD_LEFT -> turnThenMove(true, true)
            GameAction.MOVE_BACKWARD_RIGHT -> turnThenMove(false, true)

            // Прыжок
            GameAction.JUMP -> {
                controller.releaseJoystick()
                controller.tap(x(0.91f), y(0.78f))
            }

            // Подобрать или отпустить предмет
            GameAction.INTERACT -> {
                controller.releaseJoystick()
                controller.tap(x(0.86f), y(0.30f))
            }

            // Остановка
            GameAction.STOP,
            GameAction.WAIT -> {
                controller.releaseJoystick()
                true
            }

            // Чат обрабатывается отдельно
            GameAction.CHAT -> false
        }
    }

    private fun lookVertical(up: Boolean): Boolean {
        controller.releaseJoystick()

        return if (up) {
            controller.swipe(
                x(0.82f), y(0.70f),
                x(0.82f), y(0.45f),
                400
            )
        } else {
            controller.swipe(
                x(0.82f), y(0.45f),
                x(0.82f), y(0.70f),
                400
            )
        }
    }

    private fun turnThenMove(
        left: Boolean,
        backward: Boolean
    ): Boolean {
        controller.releaseJoystick()

        val startX = if (left) 0.90f else 0.75f
        val endX = if (left) 0.75f else 0.90f

        val accepted = controller.swipe(
            x(startX),
            y(0.55f),
            x(endX),
            y(0.55f),
            400
        )

        if (!accepted) return false

        handler.postDelayed({
            if (backward) {
                move(0f, 0.12f)
            } else {
                move(0f, -0.12f)
            }
        }, 500)

        return true
    }

    private fun move(dx: Float, dy: Float): Boolean {
        val centerX = x(0.14f)
        val centerY = y(0.78f)

        return controller.holdJoystick(
            centerX,
            centerY,
            centerX + screenWidth * dx,
            centerY + screenHeight * dy
        )
    }
}
