package com.edernascimento.autofarm

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.view.accessibility.AccessibilityEvent

class FarmAccessibilityService : AccessibilityService() {
    companion object {
        const val ACTION_SHOW = "com.edernascimento.autofarm.SHOW"
        const val ACTION_STOP = "com.edernascimento.autofarm.STOP"
    }
    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    @Volatile private var running = false

    override fun onServiceConnected() { super.onServiceConnected(); windowManager = getSystemService(WINDOW_SERVICE) as WindowManager }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* Próxima etapa: leitura/identificação da interface do jogo. */ }
    override fun onInterrupt() { stopFarm() }
    override fun onStartCommandCompat(action: String?) { }

    override fun onUnbind(intent: Intent?): Boolean { stopFarm(); removePanel(); return super.onUnbind(intent) }

    override fun onDestroy() { stopFarm(); removePanel(); super.onDestroy() }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) { ACTION_SHOW -> showPanel(); ACTION_STOP -> stopFarm() }
        return START_NOT_STICKY
    }

    private fun showPanel() {
        if (!Settings.canDrawOverlays(this) || panel != null) return
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12,12,12,12); setBackgroundColor(0xEE202020.toInt()) }
        layout.addView(Button(this).apply { text = "INICIAR"; setOnClickListener { startFarm() } })
        layout.addView(Button(this).apply { text = "PARAR"; setOnClickListener { stopFarm() } })
        layout.addView(Button(this).apply { text = "PARADA DE EMERGÊNCIA"; setOnClickListener { stopFarm(); removePanel() } })
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = 12; y = 180 }
        windowManager?.addView(layout, params); panel = layout
    }

    private fun startFarm() { running = true /* Segurança: não executa toques até a calibração e detecção de HP serem implementadas. */ }
    private fun stopFarm() { running = false; handler.removeCallbacksAndMessages(null) }
    private fun removePanel() { panel?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }; panel = null }

    private fun tap(x: Float, y: Float, durationMs: Long = 60L) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, durationMs)).build()
        dispatchGesture(gesture, null, null)
    }
}
