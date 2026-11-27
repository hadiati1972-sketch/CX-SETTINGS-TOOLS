package com.celo.cxsettings

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var overlay: TextView? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val view = TextView(this).apply {
            text = "✚  CX\nRAM monitor"
            textSize = 16f
            setTextColor(AndroidColor.rgb(70,180,255))
            setBackgroundColor(AndroidColor.argb(210,7,17,31))
            setPadding(24,18,24,18)
        }
        overlay = view
        val type = if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply { gravity=Gravity.TOP or Gravity.START; x=80; y=220 }
        view.setOnTouchListener(object : android.view.View.OnTouchListener {
            private var sx=0f; private var sy=0f; private var wx=0; private var wy=0
            override fun onTouch(v: android.view.View, event: android.view.MotionEvent): Boolean {
                when(event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> { sx=event.rawX; sy=event.rawY; wx=params.x; wy=params.y; return true }
                    android.view.MotionEvent.ACTION_MOVE -> { params.x=wx+(event.rawX-sx).toInt(); params.y=wy+(event.rawY-sy).toInt(); wm.updateViewLayout(v,params); return true }
                }
                return true
            }
        })
        try { wm.addView(view,params) } catch (_: Exception) { stopSelf() }
    }
    override fun onDestroy() {
        overlay?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        overlay=null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
