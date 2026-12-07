package com.arrowbot.app

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: LinearLayout? = null
    private var status: TextView? = null
    private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (panel == null) showPanel()
        return START_STICKY
    }

    private fun showPanel() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val p = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(0xEE17191F.toInt())
        }
        val heading = TextView(this).apply {
            text = "ARROW BOT  ·  ⋮"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Статус: остановлен"
            textSize = 12f
            setTextColor(0xFFBBBBBB.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }
        val start = Button(this).apply {
            text = "▶ START"
            setOnClickListener {
                running = true
                status?.text = "Статус: запущен"
                // Распознавание экрана и цикл команд подключаются на следующем этапе.
            }
        }
        val stop = Button(this).apply {
            text = "■ STOP"
            setOnClickListener {
                running = false
                status?.text = "Статус: остановлен"
            }
        }
        val close = Button(this).apply {
            text = "Скрыть"
            setOnClickListener { stopSelf() }
        }
        p.addView(heading); p.addView(status); p.addView(start); p.addView(stop); p.addView(close)
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 18; y = 120 }
        wm.addView(p, params)
        panel = p
    }

    override fun onDestroy() {
        running = false
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }
}
