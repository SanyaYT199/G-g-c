
package com.ggc

import android.os.Handler
import android.os.Looper

class GameActionExecutor(
    private val controller: GameController,
    private val screenWidth: Int,
    private val screenHeight: Int,
    private val density: Float = 1f
) {

    private val handler = Handler(Looper.getMainLooper())

    private fun x(r: Float) = screenWidth * r
    private fun y(r: Float) = screenHeight * r

    private fun cm(value: Float): Float {
        return value * 160f / 2.54f * density
    }

    fun execute(action: GameAction): Boolean {
        return when (action) {
            GameAction.LOOK_AROUND -> lookAround()
            GameAction.LOOK_UP -> lookVertical(true)
            GameAction.LOOK_DOWN -> lookVertical(false)

            GameAction.MOVE_FORWARD -> move(0f, -0.12f)
            GameAction.MOVE_BACKWARD -> move(0f, 0.12f)

            GameAction.MOVE_LEFT,
            GameAction.MOVE_FORWARD_LEFT ->
                turnThenMove(true, false)

            GameAction.MOVE_RIGHT,
            GameAction.MOVE_FORWARD_RIGHT ->
                turnThenMove(false, false)

            GameAction.MOVE_BACKWARD_LEFT ->
                turnThenMove(true, true)

            GameAction.MOVE_BACKWARD_RIGHT ->
                turnThenMove(false, true)

            GameAction.JUMP -> jump()

            GameAction.INTERACT -> {
                controller.releaseJoystick()
                handler.postDelayed({
                    controller.tap(x(0.86f), y(0.30f))
                }, 200)
                true
            }

            GameAction.OPEN_BUILD_MENU -> openBuildMenu()

            GameAction.PLACE_BLOCK -> selectBlock(0)

            GameAction.ENTER_VEHICLE -> {
                controller.releaseJoystick()
                controller.enterVehicle()
            }

            GameAction.DRIVE_GAS ->
                controller.drive(gas = true)

            GameAction.DRIVE_BRAKE ->
                controller.drive(brake = true)

            GameAction.DRIVE_LEFT ->
                controller.drive(left = true)

            GameAction.DRIVE_RIGHT ->
                controller.drive(right = true)

            GameAction.STOP_DRIVING -> {
                controller.stopDriving()
                true
            }

            GameAction.HONK -> controller.honk()

            GameAction.STOP,
            GameAction.WAIT -> {
                controller.releaseJoystick()
                controller.stopDriving()
                true
            }

            GameAction.CHAT -> false
        }
    }

    // Поворот камеры в правой центральной области.
    private fun lookAround(): Boolean {
        controller.releaseJoystick()

        handler.postDelayed({
            controller.swipe(
                x(0.62f), y(0.52f),
                x(0.98f), y(0.52f),
                1000
            )
        }, 200)

        return true
    }

    // Вертикальное движение камеры в той же области.
    private fun lookVertical(up: Boolean): Boolean {
        controller.releaseJoystick()

        handler.postDelayed({
            if (up) {
                controller.swipe(
                    x(0.82f), y(0.76f),
                    x(0.82f), y(0.28f),
                    900
                )
            } else {
                controller.swipe(
                    x(0.82f), y(0.28f),
                    x(0.82f), y(0.76f),
                    900
                )
            }
        }, 200)

        return true
    }

    private fun jump(): Boolean {
        controller.releaseJoystick()

        val jumpX = screenWidth - cm(5f)
        val jumpY = screenHeight - cm(2f)

        handler.postDelayed({
            controller.press(
                jumpX.coerceIn(0f, screenWidth.toFloat()),
                jumpY.coerceIn(0f, screenHeight.toFloat()),
                350L
            )
        }, 200)

        return true
    }

    private fun openBuildMenu(): Boolean {
        controller.releaseJoystick()

        val leftOffset = cm(5f)
        val topOffset = cm(4f)

        handler.postDelayed({
            controller.tap(
                leftOffset.coerceIn(0f, screenWidth.toFloat()),
                topOffset.coerceIn(0f, screenHeight.toFloat())
            )
        }, 200)

        return true
    }

    fun selectBlock(index: Int): Boolean {
        if (index !in 0..39) return false

        controller.releaseJoystick()

        val column = index % 8
        val row = index / 8

        val left = 10f * density
        val top = 50f * density

        val menuWidth = screenWidth * 0.60f
        val menuHeight = screenHeight * 0.60f

        val gridTop = top + menuHeight * 0.05f
        val gridHeight = menuHeight * 0.95f

        val cellWidth = menuWidth / 8f
        val cellHeight = gridHeight / 5f

        val tapX = left + cellWidth * (column + 0.5f)
        val tapY = gridTop + cellHeight * (row + 0.5f)

        handler.postDelayed({
            controller.tap(tapX, tapY)
        }, 200)

        return true
    }

    private fun turnThenMove(
        left: Boolean,
        backward: Boolean
    ): Boolean {
        controller.releaseJoystick()

        val startX = if (left) 0.98f else 0.62f
        val endX = if (left) 0.62f else 0.98f

        handler.postDelayed({
            controller.swipe(
                x(startX), y(0.52f),
                x(endX), y(0.52f),
                1000
            )
        }, 200)

        handler.postDelayed({
            if (backward) {
                move(0f, 0.12f)
            } else {
                move(0f, -0.12f)
            }
        }, 1300)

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
