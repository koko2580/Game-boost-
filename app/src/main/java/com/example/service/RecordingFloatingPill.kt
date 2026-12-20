package com.example.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.example.data.ScreenRecorderProUtils
import kotlin.math.abs

/**
 * Lightweight draggable floating pill shown during countdown & active screen recording
 * when SYSTEM_ALERT_WINDOW permission is granted.
 */
class RecordingFloatingPill(
    private val context: Context,
    private val onPauseResume: () -> Unit,
    private val onBookmark: () -> Unit,
    private val onStop: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var rootView: LinearLayout? = null
    private var dotView: View? = null
    private var timerText: TextView? = null
    private var pauseBtn: ImageButton? = null
    private var bookmarkBtn: ImageButton? = null
    private var params: WindowManager.LayoutParams? = null
    private var attached = false

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics
    ).toInt()

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (attached) return
        if (!Settings.canDrawOverlays(context)) return

        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(24).toFloat()
            setColor(Color.argb(232, 11, 14, 24))
            setStroke(dp(1), Color.argb(180, 255, 36, 56))
        }

        val dot = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(10), dp(10)).apply {
                marginEnd = dp(6)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(255, 36, 56))
            }
        }
        dotView = dot

        val label = TextView(context).apply {
            text = "00:00"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            paint.isFakeBoldText = true
            setPadding(0, 0, dp(6), 0)
        }
        timerText = label

        val pBtn = createIconButton(android.R.drawable.ic_media_pause, "Pause or Resume") {
            onPauseResume()
        }
        pauseBtn = pBtn

        val bBtn = createIconButton(android.R.drawable.btn_star_big_off, "Add Highlight Bookmark") {
            onBookmark()
        }
        bookmarkBtn = bBtn

        val sBtn = createIconButton(android.R.drawable.ic_delete, "Stop Recording", Color.rgb(255, 72, 92)) {
            onStop()
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg
            setPadding(dp(12), dp(2), dp(4), dp(2))
            elevation = dp(8).toFloat()
            addView(dot)
            addView(label)
            addView(pBtn)
            addView(bBtn)
            addView(sBtn)
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(16)
            y = dp(96)
        }
        params = lp

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        container.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x
                    startY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (touchX - event.rawX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > 4 || abs(dy) > 4) {
                        lp.x = (startX + dx).coerceAtLeast(0)
                        lp.y = (startY + dy).coerceAtLeast(dp(24))
                        runCatching { windowManager.updateViewLayout(container, lp) }
                    }
                    true
                }
                else -> false
            }
        }

        val added = runCatching {
            windowManager.addView(container, lp)
            true
        }.getOrDefault(false)
        if (added) {
            rootView = container
            attached = true
        }
    }

    fun update(elapsedSeconds: Long, isPaused: Boolean, countdownSeconds: Int, bookmarkCount: Int) {
        if (!attached) return
        val isCountdown = countdownSeconds > 0
        timerText?.text = when {
            isCountdown -> "IN ${countdownSeconds}s"
            isPaused -> "PAUSE ${ScreenRecorderProUtils.formatElapsed(elapsedSeconds)}"
            bookmarkCount > 0 -> "${ScreenRecorderProUtils.formatElapsed(elapsedSeconds)} ★$bookmarkCount"
            else -> ScreenRecorderProUtils.formatElapsed(elapsedSeconds)
        }
        val dotColor = when {
            isCountdown -> Color.rgb(255, 179, 0)
            isPaused -> Color.rgb(0, 229, 255)
            else -> Color.rgb(255, 36, 56)
        }
        (dotView?.background as? GradientDrawable)?.setColor(dotColor)
        pauseBtn?.visibility = if (isCountdown) View.GONE else View.VISIBLE
        bookmarkBtn?.visibility = if (isCountdown) View.GONE else View.VISIBLE
        pauseBtn?.setImageResource(
            if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause
        )
    }

    fun dismiss() {
        if (!attached) return
        rootView?.let { runCatching { windowManager.removeView(it) } }
        rootView = null
        dotView = null
        timerText = null
        pauseBtn = null
        bookmarkBtn = null
        params = null
        attached = false
    }

    private fun createIconButton(
        resId: Int,
        contentDesc: String,
        tint: Int = Color.WHITE,
        onClick: () -> Unit
    ): ImageButton {
        val touchPx = dp(48)
        return ImageButton(context).apply {
            layoutParams = LinearLayout.LayoutParams(touchPx, touchPx)
            setImageResource(resId)
            setColorFilter(tint)
            contentDescription = contentDesc
            background = null
            setPadding(dp(11), dp(11), dp(11), dp(11))
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            setOnClickListener { onClick() }
        }
    }
}
