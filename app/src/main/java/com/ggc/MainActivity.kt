
package com.ggc

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.util.Base64
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : ComponentActivity() {

    companion object {
        private const val SERVER_URL =
            "https://chelikai-production.up.railway.app"

        private const val PREFS = "ggc_settings"
        private const val KEY_API = "api_key"
    }

    private lateinit var statusText: TextView
    private lateinit var apiKeyInput: EditText
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private lateinit var vision: GameVision
    private var brain: GameBrain? = null
    private var actionExecutor: GameActionExecutor? = null

    private val frameBusy = AtomicBoolean(false)

    @Volatile
    private var aiRunning = false

    private val screenCaptureLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK &&
                result.data != null
            ) {
                startScreenCapture(
                    result.resultCode,
                    result.data!!
                )
            } else {
                statusText.text =
                    "Разрешение на захват экрана отклонено"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vision = GameVision()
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
            text = "Гоша228к — игровой ИИ"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }

        apiKeyInput = EditText(this).apply {
            hint = "Введи GGC_API_KEY"
            inputType =
                InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)

            val savedKey = getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
            ).getString(KEY_API, "")

            setText(savedKey)
        }

        val saveKeyButton = Button(this).apply {
            text = "Сохранить API-ключ"
            setOnClickListener {
                saveApiKey()
            }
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
        layout.addView(apiKeyInput)
        layout.addView(saveKeyButton)
        layout.addView(accessibilityButton)
        layout.addView(startButton)
        layout.addView(stopButton)
        layout.addView(statusText)

        val scrollView = ScrollView(this).apply {
            addView(layout)
        }

        setContentView(scrollView)
    }

    private fun saveApiKey(): String? {
        val key = apiKeyInput.text.toString().trim()

        if (key.isBlank()) {
            statusText.text = "Сначала введи API-ключ"
            return null
        }

        getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit().putString(KEY_API, key).apply()

        statusText.text = "API-ключ сохранён на устройстве"
        return key
    }

    private fun startGosha() {
        val key = saveApiKey() ?: return

        val accessibility =
            GGCAccessibilityService.instance

        if (accessibility == null) {
            statusText.text =
                "Сначала включи службу G-G-C в настройках специальных возможностей"
            return
        }

        val manager = getSystemService(
            Context.MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

        screenCaptureLauncher.launch(
            manager.createScreenCaptureIntent()
        )
    }

    private fun startScreenCapture(
        resultCode: Int,
        data: Intent
    ) {
        val key = getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getString(KEY_API, "") ?: ""

        val accessibility =
            GGCAccessibilityService.instance

        if (key.isBlank() || accessibility == null) {
            statusText.text =
                "Не найден API-ключ или служба управления"
            return
        }

        val metrics = resources.displayMetrics

        brain?.close()

        brain = GameBrain(
            SERVER_URL,
            key
        )

        actionExecutor = GameActionExecutor(
            GameController(accessibility),
            metrics.widthPixels,
            metrics.heightPixels
        )

        val serviceIntent = Intent(
            this,
            ScreenCaptureService::class.java
        ).apply {
            putExtra(
                ScreenCaptureService.EXTRA_RESULT_CODE,
                resultCode
            )
            putExtra(
                ScreenCaptureService.EXTRA_RESULT_DATA,
                data
            )
        }

        try {
            aiRunning = true
            frameBusy.set(false)

            ScreenCaptureService.onFrameReceived = { bitmap ->
                processFrame(bitmap)
            }

            ContextCompat.startForegroundService(
                this,
                serviceIntent
            )

            statusText.text =
                "Гоша запущен. Ожидаю изображение экрана..."

            startButton.isEnabled = false
            stopButton.isEnabled = true

        } catch (error: Exception) {
            aiRunning = false
            ScreenCaptureService.onFrameReceived = null

            brain?.close()
            brain = null

            statusText.text =
                "Ошибка запуска: ${error.message}"
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val maxWidth = 768

        val scale = if (bitmap.width > maxWidth) {
            maxWidth.toFloat() / bitmap.width
        } else {
            1f
        }

        val newWidth = (bitmap.width * scale).toInt()
            .coerceAtLeast(1)

        val newHeight = (bitmap.height * scale).toInt()
            .coerceAtLeast(1)

        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                newWidth,
                newHeight,
                true
            )
        } else {
            bitmap
        }

        val output = ByteArrayOutputStream()

        resized.compress(
            Bitmap.CompressFormat.JPEG,
            55,
            output
        )

        if (resized !== bitmap) {
            resized.recycle()
        }

        return Base64.encodeToString(
            output.toByteArray(),
            Base64.NO_WRAP
        )
    }

    private fun processFrame(bitmap: Bitmap) {
        if (!aiRunning ||
            !frameBusy.compareAndSet(false, true)
        ) {
            if (!bitmap.isRecycled) bitmap.recycle()
            return
        }

        try {
            vision.analyze(
                bitmap,

                onResult = { result ->
                    if (!aiRunning) {
                        if (!bitmap.isRecycled) bitmap.recycle()
                        frameBusy.set(false)
                        return@analyze
                    }

                    val screenshot = try {
                        bitmapToBase64(bitmap)
                    } catch (error: Exception) {
                        if (!bitmap.isRecycled) bitmap.recycle()
                        frameBusy.set(false)

                        runOnUiThread {
                            statusText.text =
                                "Ошибка подготовки изображения: ${error.message}"
                        }
                        return@analyze
                    }

                    if (!bitmap.isRecycled) {
                        bitmap.recycle()
                    }

                    val observation = GameObservation(
                        visibleText = result.recognizedText
                            .lines()
                            .filter { it.isNotBlank() }
                            .take(80),
                        playerDetected = false,
                        gameLoaded = true,
                        screenshotBase64 = screenshot
                    )

                    val currentBrain = brain
                    val executor = actionExecutor

                    if (currentBrain == null || executor == null) {
                        frameBusy.set(false)
                        return@analyze
                    }

                    runOnUiThread {
                        statusText.text =
                            "Гоша изучает изображение..."
                    }

                    currentBrain.think(
                        observation,

                        onDecision = { action ->
                            if (aiRunning) {
                                executor.execute(action)

                                runOnUiThread {
                                    statusText.text =
                                        "Гоша работает\n" +
                                        "Действие: $action\n" +
                                        "Распознано строк: ${observation.visibleText.size}"
                                }
                            }

                            frameBusy.set(false)
                        },

                        onError = { error ->
                            runOnUiThread {
                                statusText.text =
                                    "Ошибка ИИ: $error"
                            }

                            frameBusy.set(false)
                        }
                    )
                },

                onError = { error ->
                    if (!bitmap.isRecycled) {
                        bitmap.recycle()
                    }

                    frameBusy.set(false)

                    runOnUiThread {
                        statusText.text =
                            "Ошибка распознавания: ${error.message}"
                    }
                }
            )
        } catch (error: Exception) {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }

            frameBusy.set(false)

            runOnUiThread {
                statusText.text =
                    "Ошибка анализа: ${error.message}"
            }
        }
    }

    private fun stopGosha() {
        aiRunning = false

        ScreenCaptureService.onFrameReceived = null

        stopService(
            Intent(this, ScreenCaptureService::class.java)
        )

        brain?.close()
        brain = null
        actionExecutor = null

        frameBusy.set(false)

        statusText.text = "Гоша остановлен"

        startButton.isEnabled = true
        stopButton.isEnabled = false
    }

    override fun onDestroy() {
        aiRunning = false

        ScreenCaptureService.onFrameReceived = null

        stopService(
            Intent(this, ScreenCaptureService::class.java)
        )

        brain?.close()
        brain = null

        vision.close()

        super.onDestroy()
    }
}
