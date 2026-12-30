package com.rotex.carromaim

import android.app.Service
import android.content.Intent
import android.graphics.*
import android.os.IBinder
import android.view.*
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.*

class AimOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var drawing: AimView? = null
    private var mode = 0

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 8)
            setBackgroundColor(Color.argb(225, 20, 25, 35))
        }
        val header = TextView(this).apply {
            text = "CARROM AIM  ⋮  drag panel"
            setTextColor(Color.WHITE); textSize = 14f; setPadding(8, 6, 8, 6)
        }
        root.addView(header)
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val labels = listOf("Aim line", "Coin → pocket", "Bank shot")
        labels.forEachIndexed { i, label ->
            controls.addView(Button(this).apply {
                text = label
                textSize = 9f
                setOnClickListener { mode = i; drawing?.invalidate(); updateHint() }
            }, LinearLayout.LayoutParams(0, 44, 1f))
        }
        root.addView(controls)
        val hint = TextView(this).apply {
            tag = "hint"; textSize = 11f; setTextColor(Color.LTGRAY); setPadding(8, 4, 8, 4)
        }
        root.addView(hint)
        val close = Button(this).apply {
            text = "Close overlay"
            setOnClickListener { stopSelf() }
        }
        root.addView(close)
        drawing = AimView()
        root.addView(drawing, LinearLayout.LayoutParams(310, 230))
        panel = root

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 120 }
        wm.addView(root, params)
        header.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=params.x; oy=params.y; return true }
                    MotionEvent.ACTION_MOVE -> { params.x=ox+(e.rawX-sx).toInt(); params.y=oy+(e.rawY-sy).toInt(); wm.updateViewLayout(root, params); return true }
                }; return true
            }
        })
        updateHint()
    }

    private fun updateHint() {
        val h = (panel as? LinearLayout)?.findViewWithTag<TextView>("hint")
        h?.text = when(mode) {
            0 -> "Green line: striker → target. Drag the 2 green handles."
            1 -> "Blue line: target coin → pocket. Drag the 2 blue handles."
            else -> "Orange path: bank-shot guide via wall. Drag handles to adjust."
        }
    }
    override fun onDestroy() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    inner class AimView : View(this@AimOverlayService) {
        private val points = arrayOf(
            PointF(45f, 175f), PointF(140f, 85f),
            PointF(140f, 85f), PointF(270f, 35f),
            PointF(45f, 175f), PointF(285f, 175f)
        )
        private val paint = Paint(3)
        private var selected = -1
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            c.drawColor(Color.argb(75, 0, 0, 0))
            paint.style = Paint.Style.STROKE; paint.strokeWidth = 4f
            paint.color = when(mode) { 0 -> Color.GREEN; 1 -> Color.CYAN; else -> 0xFFFF9800.toInt() }
            if (mode == 2) {
                val a=points[4]; val b=points[5]
                val wallX = width - 18f
                val dx=b.x-a.x; val dy=b.y-a.y
                val t=if(abs(dx)<1f) 0.5f else ((wallX-a.x)/dx).coerceIn(0.1f,0.9f)
                val hitY=(a.y+dy*t).coerceIn(18f,height-18f)
                c.drawLine(a.x,a.y,wallX,hitY,paint)
                c.drawLine(wallX,hitY,b.x,b.y,paint)
                paint.style=Paint.Style.FILL; c.drawCircle(wallX,hitY,6f,paint)
                drawHandle(c,a); drawHandle(c,b)
            } else {
                val offset=if(mode==0) 0 else 2
                val a=points[offset]; val b=points[offset+1]
                c.drawLine(a.x,a.y,b.x,b.y,paint)
                drawHandle(c,a); drawHandle(c,b)
                paint.style=Paint.Style.STROKE
                val ang=atan2((b.y-a.y).toDouble(),(b.x-a.x).toDouble()).toFloat()
                val len=18f
                c.drawLine(b.x,b.y,b.x-len*cos(ang-0.5f),b.y-len*sin(ang-0.5f),paint)
                c.drawLine(b.x,b.y,b.x-len*cos(ang+0.5f),b.y-len*sin(ang+0.5f),paint)
            }
            paint.style=Paint.Style.FILL; paint.color=Color.WHITE; paint.textSize=11f
            c.drawText("Drag circles to set points",8f,16f,paint)
        }
        private fun drawHandle(c:Canvas,p:PointF) {
            paint.style=Paint.Style.FILL; paint.color=Color.WHITE; c.drawCircle(p.x,p.y,9f,paint)
            paint.color=Color.BLACK; c.drawCircle(p.x,p.y,4f,paint)
        }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            val ids=if(mode==0) intArrayOf(0,1) else if(mode==1) intArrayOf(2,3) else intArrayOf(4,5)
            when(e.action) {
                MotionEvent.ACTION_DOWN -> {
                    selected=ids.minByOrNull { hypot((points[it].x-e.x).toDouble(),(points[it].y-e.y).toDouble()) } ?: -1
                    return true
                }
                MotionEvent.ACTION_MOVE -> if(selected>=0) {
                    points[selected].x=e.x.coerceIn(8f,width-8f)
                    points[selected].y=e.y.coerceIn(22f,height-8f)
                    invalidate(); return true
                }
                MotionEvent.ACTION_UP -> { selected=-1; performClick(); return true }
            }; return true
        }
        override fun performClick(): Boolean { super.performClick(); return true }
    }
}
