
package com.ggc

import android.content.Intent
import android.provider.Settings
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var vehicleButton: Button

    private var actionExecutor: GameActionExecutor? = null
    private var accessibility: GGCAccessibilityService? = null

    private val phrases = ChatPhraseLibrary()
    private val buildPlanner = BuildPlanner()
    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var running = false

    private var vehicleMode = false
    private var enteringVehicle = false
    private var actionsSinceBuild = 0
    private var buildPending = false
    private var actionsSinceLook = 0
    private var lastMovementAction: GameAction? = null

    private val movementActions = listOf(
        GameAction.MOVE_FORWARD,
        GameAction.MOVE_FORWARD,
        GameAction.MOVE_BACKWARD,
        GameAction.MOVE_LEFT,
        GameAction.MOVE_RIGHT,
        GameAction.MOVE_FORWARD_LEFT,
        GameAction.MOVE_FORWARD_RIGHT,
        GameAction.JUMP,
        GameAction.JUMP,
        GameAction.INTERACT,
        GameAction.INTERACT,
        GameAction.STOP
    )

    private val vehicleActions = listOf(
        GameAction.DRIVE_GAS,
        GameAction.DRIVE_GAS,
        GameAction.DRIVE_GAS,
        GameAction.DRIVE_LEFT,
        GameAction.DRIVE_RIGHT,
        GameAction.DRIVE_BRAKE,
        GameAction.HONK,
        GameAction.STOP_DRIVING
    )

    private val movementLoop = object : Runnable {
        override fun run() {
            if (!running) return

            val executor = actionExecutor

            if (executor == null) {
                handler.postDelayed(this, 1400)
                return
            }

            if (enteringVehicle) {
                statusText.text = "Гоша садится в транспорт..."

            } else if (vehicleMode) {
                val action = vehicleActions.random()
                val success = executor.execute(action)

                statusText.text =
                    "Гоша за рулём\n" +
                    "Действие: $action\n" +
                    "Управление: ${if (success) "выполнено" else "ошибка"}"

            } else if (buildPending) {
                val block = buildPlanner.nextBlock()
                val success = executor.selectBlock(block.index)

                buildPending = false

                statusText.text =
                    "Гоша строит\n" +
                    "Этап: ${block.stage}\n" +
                    "Блок: ${block.index + 1} из 40\n" +
                    "Шаг: ${block.step}\n" +
                    "Управление: ${if (success) "выполнено" else "ошибка"}"

            } else if (actionsSinceBuild >= 20) {
                val success = executor.execute(
                    GameAction.OPEN_BUILD_MENU
                )

                actionsSinceBuild = 0
                buildPending = true

                statusText.text =
                    "Гоша открывает меню строительства\n" +
                    "Управление: ${if (success) "выполнено" else "ошибка"}"

            } else {
                val action = if (actionsSinceLook >= 1) {
                    actionsSinceLook = 0

                    when (Random.nextInt(4)) {
                        0, 1 -> GameAction.LOOK_AROUND
                        2 -> GameAction.LOOK_UP
                        else -> GameAction.LOOK_DOWN
                    }
                } else {
                    actionsSinceLook++

                    movementActions
                        .filter { it != lastMovementAction }
                        .random()
                }

                if (action !in listOf(
                        GameAction.LOOK_AROUND,
                        GameAction.LOOK_UP,
                        GameAction.LOOK_DOWN
                    )
                ) {
                    lastMovementAction = action
                    actionsSinceBuild++
                }

                val success = executor.execute(action)

                val description = when (action) {
                    GameAction.JUMP -> "Гоша прыгает"
                    GameAction.INTERACT -> "Гоша взаимодействует с предметом"
                    GameAction.LOOK_AROUND -> "Гоша осматривается"
                    GameAction.LOOK_UP -> "Гоша смотрит вверх"
                    GameAction.LOOK_DOWN -> "Гоша смотрит вниз"
                    else -> "Гоша самостоятельно действует"
                }

                statusText.text =
                    "$description\n" +
                    "Действие: $action\n" +
                    "Фраз: ${phrases.total()}\n" +
                    "Управление: ${if (success) "выполнено" else "ошибка"}"
            }

            handler.postDelayed(this, 1400)
        }
    }

    private val chatLoop = object : Runnable {
        override fun run() {
            if (!running) return

            val message = phrases.nextPhrase()
            accessibility?.sendChatMessage(message)

            statusText.text = "Гоша пишет в чат:\n$message"

            handler.postDelayed(
                this,
                Random.nextLong(45000L, 90001L)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createInterface()
    }

    private fun createInterface() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "G-G-C"
            textSize = 30f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Гоша228к — автономный игрок"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }

        val accessibilityButton = Button(this).apply {
            text = "Включить управление экраном"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        }

        startButton = Button(this).apply {
            text = "Запустить Гошу"
            setOnClickListener {
                startGosha()
            }
        }

        vehicleButton = Button(this).apply {
            text = "Режим транспорта: выключен"
            isEnabled = false

            setOnClickListener {
                if (!vehicleMode && !enteringVehicle) {
                    vehicleMode = true
                    enteringVehicle = true

                    actionExecutor?.execute(GameAction.STOP)
                    buildPending = false

                    vehicleButton.isEnabled = false
                    vehicleButton.text = "Гоша садится..."

                    actionExecutor?.execute(GameAction.ENTER_VEHICLE)

                    statusText.text = "Гоша нажал кнопку посадки"

                    handler.postDelayed({
                        if (running && vehicleMode) {
                            enteringVehicle = false
                            vehicleButton.isEnabled = true
                            vehicleButton.text = "Режим транспорта: включён"
                            statusText.text = "Гоша готов ехать!"
                        }
                    }, 2000)

                } else if (vehicleMode) {
                    enteringVehicle = false
                    actionExecutor?.execute(GameAction.STOP_DRIVING)
                    vehicleMode = false

                    vehicleButton.text = "Режим транспорта: выключен"
                    vehicleButton.isEnabled = true
                    statusText.text = "Гоша вышел из режима транспорта"
                }
            }
        }

        stopButton = Button(this).apply {
            text = "Остановить"
            isEnabled = false
            setOnClickListener {
                stopGosha()
            }
        }

        statusText = TextView(this).apply {
            text = "Гоша готов к работе"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(accessibilityButton)
        layout.addView(startButton)
        layout.addView(vehicleButton)
        layout.addView(stopButton)
        layout.addView(statusText)

        setContentView(layout)
    }

    private fun startGosha() {
        val service = GGCAccessibilityService.instance

        if (service == null) {
            statusText.text =
                "Сначала включи службу G-G-C в настройках специальных возможностей"
            return
        }

        accessibility = service

        val metrics = resources.displayMetrics

        actionExecutor = GameActionExecutor(
            GameController(service),
            metrics.widthPixels,
            metrics.heightPixels,
            metrics.density
        )

        actionsSinceBuild = 0
        actionsSinceLook = 0
        lastMovementAction = null
        buildPending = false
        vehicleMode = false
        enteringVehicle = false
        buildPlanner.reset()
        running = true

        vehicleButton.text = "Режим транспорта: выключен"
        vehicleButton.isEnabled = true

        startButton.isEnabled = false
        stopButton.isEnabled = true

        statusText.text =
            "Гоша запущен\nФраз в библиотеке: ${phrases.total()}"

        handler.post(movementLoop)

        handler.postDelayed(
            chatLoop,
            Random.nextLong(45000L, 90001L)
        )
    }

    private fun stopGosha() {
        running = false
        vehicleMode = false
        enteringVehicle = false

        handler.removeCallbacks(movementLoop)
        handler.removeCallbacks(chatLoop)

        actionExecutor?.execute(GameAction.STOP)

        actionExecutor = null
        accessibility = null
        buildPending = false

        statusText.text = "Гоша остановлен"

        vehicleButton.text = "Режим транспорта: выключен"
        vehicleButton.isEnabled = false

        startButton.isEnabled = true
        stopButton.isEnabled = false
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        actionExecutor?.execute(GameAction.STOP)
        super.onDestroy()
    }
}
