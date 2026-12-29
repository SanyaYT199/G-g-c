
package com.ggc

class GameActionExecutor(
    private val controller: GameController,
    private val screenWidth: Int,
    private val screenHeight: Int
) {
    private fun x(r: Float) = screenWidth * r
    private fun y(r: Float) = screenHeight * r

    fun execute(action: GameAction): Boolean {
        return when (action) {
            GameAction.LOOK_AROUND -> {
                controller.releaseJoystick()
                controller.swipe(x(0.75f), y(0.55f), x(0.90f), y(0.55f), 700)
            }

            GameAction.MOVE_FORWARD -> move(0f, -0.12f)
            GameAction.MOVE_BACKWARD -> move(0f, 0.12f)
            GameAction.MOVE_LEFT -> move(-0.12f, 0f)
            GameAction.MOVE_RIGHT -> move(0.12f, 0f)

            GameAction.MOVE_FORWARD_LEFT -> move(-0.09f, -0.09f)
            GameAction.MOVE_FORWARD_RIGHT -> move(0.09f, -0.09f)
            GameAction.MOVE_BACKWARD_LEFT -> move(-0.09f, 0.09f)
            GameAction.MOVE_BACKWARD_RIGHT -> move(0.09f, 0.09f)

            GameAction.JUMP -> {
                controller.releaseJoystick()
                controller.tap(x(0.91f), y(0.78f))
            }

            GameAction.STOP,
            GameAction.WAIT -> {
                controller.releaseJoystick()
                true
            }

            GameAction.CHAT,
            GameAction.INTERACT -> false
        }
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
