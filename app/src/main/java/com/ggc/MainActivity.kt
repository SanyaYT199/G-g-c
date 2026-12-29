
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

class MainActivity : ComponentActivity() {

    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private var brain: GameBrain? = null
    private var actionExecutor: GameActionExecutor? = null

    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var running = false

    private val behaviorLoop = object : Runnable {
        override fun run() {
            if (!running) return

            val currentBrain = brain ?: return

            currentBrain.think(
                GameObservation(gameLoaded = true),

                onDecision = { action ->
                    if (!running) return@think

                    val success = actionExecutor?.execute(action) ?: false

                    statusText.text =
                        "Гоша самостоятельно действует\n" +
                        "Действие: $action\n" +
                        "Управление: ${if (success) "выполнено" else "ошибка"}"

                    handler.postDelayed(this, 1800)
                },

                onError = { error ->
                    statusText.text = "Ошибка: $error"
                    handler.postDelayed(this, 2500)
                }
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
        layout.addView(stopButton)
        layout.addView(statusText)

        setContentView(layout)
    }

    private fun startGosha() {
        val accessibility = GGCAccessibilityService.instance

        if (accessibility == null) {
            statusText.text =
                "Сначала включи службу G-G-C в настройках специальных возможностей"
            return
        }

        val metrics = resources.displayMetrics

        brain?.close()

        brain = GameBrain("", "")

        actionExecutor = GameActionExecutor(
            GameController(accessibility),
            metrics.widthPixels,
            metrics.heightPixels
        )

        running = true

        startButton.isEnabled = false
        stopButton.isEnabled = true

        statusText.text = "Гоша выбирает первое действие..."

        handler.post(behaviorLoop)
    }

    private fun stopGosha() {
        running = false
        handler.removeCallbacks(behaviorLoop)

        actionExecutor?.execute(GameAction.STOP)

        brain?.close()
        brain = null
        actionExecutor = null

        statusText.text = "Гоша остановлен"

        startButton.isEnabled = true
        stopButton.isEnabled = false
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(behaviorLoop)

        brain?.close()
        brain = null

        super.onDestroy()
    }
}
