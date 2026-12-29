package com.ggc

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.util.Log

class GGCAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("GGC", "Служба управления подключена")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Позже добавим обработку событий.
    }

    override fun onInterrupt() {
        Log.d("GGC", "Служба управления прервана")
    }
}
