package com.edernascimento.autofarm

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import android.view.accessibility.AccessibilityEvent

class FarmAccessibilityService : AccessibilityService() {
    companion object {
        const val ACTION_SHOW = "com.edernascimento.autofarm.SHOW"
        const val ACTION_STOP = "com.edernascimento.autofarm.STOP"
        private const val SLOT_COUNT = 6
    }

    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    private var selectedSlot = -1
    @Volatile private var running = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { }
    override fun onInterrupt() { stopFarm() }

    override fun onUnbind(intent: Intent?): Boolean {
        stopFarm()
        removePanel()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        stopFarm()
        removePanel()
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW -> showPanel()
            ACTION_STOP -> stopFarm()
        }
        return START_NOT_STICKY
    }

    private fun showPanel() {
        if (!Settings.canDrawOverlays(this) || panel != null) return

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0xEE202020.toInt())
        }

        val title = Button(this).apply {
            text = "SKILLS"
            isEnabled = false
        }
        layout.addView(title)

        for (row in 0 until 2) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (column in 0 until 3) {
                val index = row * 3 + column
                rowLayout.addView(createSkillSlot(index))
            }
            layout.addView(rowLayout)
        }

        layout.addView(Button(this).apply {
            text = "INICIAR"
            setOnClickListener { startFarm() }
        })
        layout.addView(Button(this).apply {
            text = "PARAR"
            setOnClickListener { stopFarm() }
        })
        layout.addView(Button(this).apply {
            text = "PARADA DE EMERGÊNCIA"
            setOnClickListener { stopFarm(); removePanel() }
        })

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 12
            y = 180
        }
        windowManager?.addView(layout, params)
        panel = layout
    }

    private fun createSkillSlot(index: Int): View {
        return Button(this).apply {
            text = " "
            contentDescription = "Espaço de skill ${index + 1}"
            minWidth = dp(52)
            minimumWidth = dp(52)
            minHeight = dp(52)
            minimumHeight = dp(52)
            setPadding(0, 0, 0, 0)
            background = GradientDrawable().apply {
                setColor(0xFF303030.toInt())
                setStroke(dp(2), 0xFFBDBDBD.toInt())
                cornerRadius = dp(5).toFloat()
            }
            setOnClickListener {
                selectedSlot = index
                Toast.makeText(
                    this@FarmAccessibilityService,
                    "Espaço ${index + 1} selecionado para configurar",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun startFarm() {
        if (selectedSlot < 0) {
            Toast.makeText(this, "Selecione um espaço de skill primeiro", Toast.LENGTH_SHORT).show()
            return
        }
        running = true
        Toast.makeText(this, "Espaço selecionado. Falta calibrar a posição da skill.", Toast.LENGTH_LONG).show()
    }

    private fun stopFarm() {
        running = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun removePanel() {
        panel?.let {
            try { windowManager?.removeView(it) } catch (_: Exception) { }
        }
        panel = null
    }

    private fun tap(x: Float, y: Float, durationMs: Long = 60L) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
