package com.ambatrans.app.bubble

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.ambatrans.app.R

/**
 * Touch-transparent callout next to the bubble for errors (quota exceeded, bad key, offline, etc.) and
 * quick confirmations, so messages still appear over other apps when Android blocks background Toasts.
 */
class BubbleNotice(
    private val context: Context,
    private val windowManager: WindowManager,
    private val handler: Handler,
) {
    private val density = context.resources.displayMetrics.density
    private val errorColor = ContextCompat.getColor(context, R.color.bubble_error)
    private val errorBg = ContextCompat.getColor(context, R.color.bubble_error_bg)
    private var view: View? = null
    private var hideRunnable: Runnable? = null

    val isShown: Boolean get() = view != null

    fun show(
        bubble: Bounds,
        edge: String,
        usable: Bounds,
        message: String,
        error: Boolean,
        durationMs: Long,
        onDismissed: () -> Unit = {},
    ) {
        dismiss()
        val themed = ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault_Light)
        val shadowRoom = dp(SHADOW_ROOM_DP)
        val root = FrameLayout(themed).apply {
            setPadding(shadowRoom, shadowRoom, shadowRoom, shadowRoom)
            contentDescription = message
        }
        root.addView(
            buildCard(themed, message, error),
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        val gap = dp(GAP_DP)
        val maxW = BubbleGeometry.calloutMaxWidth(
            bubble,
            edge,
            usable,
            gap,
            dp(EDGE_MARGIN_DP),
            dp(MAX_WIDTH_DP),
        )
        root.measure(
            View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(usable.height, View.MeasureSpec.AT_MOST),
        )
        val w = root.measuredWidth
        val h = root.measuredHeight
        val (cx, cy) = BubbleGeometry.calloutPosition(bubble, edge, usable, w, h, gap)
        val params = WindowManager.LayoutParams(
            w,
            h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = cx
            y = cy
        }
        windowManager.addView(root, params)
        view = root
        root.pivotX = if (edge == BubbleGeometry.EDGE_RIGHT) w.toFloat() else 0f
        root.pivotY = h / 2f
        root.alpha = 0f
        root.scaleX = START_SCALE
        root.scaleY = START_SCALE
        root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(ANIM_MS).start()
        val runnable = Runnable { fadeOut(root, onDismissed) }
        hideRunnable = runnable
        handler.postDelayed(runnable, durationMs)
    }

    fun dismiss() {
        hideRunnable?.let(handler::removeCallbacks)
        hideRunnable = null
        removeCurrent()
    }

    private fun fadeOut(target: View, onDismissed: () -> Unit) {
        if (view !== target) return
        target.animate().alpha(0f).setDuration(ANIM_MS).withEndAction {
            if (view === target) {
                removeCurrent()
                onDismissed()
            }
        }.start()
    }

    private fun removeCurrent() {
        view?.let {
            it.animate().cancel()
            runCatching { windowManager.removeViewImmediate(it) }
        }
        view = null
    }

    private fun buildCard(themed: Context, message: String, error: Boolean): View = LinearLayout(themed).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(PAD_H_DP), dp(PAD_V_DP), dp(PAD_H_DP), dp(PAD_V_DP))
        elevation = ELEVATION_DP * density
        background = GradientDrawable().apply {
            setColor(if (error) errorBg else Color.WHITE)
            cornerRadius = CORNER_DP * density
            val strokeWidth = if (error) dp(ERROR_STROKE_DP) else dp(INFO_STROKE_DP)
            setStroke(strokeWidth.coerceAtLeast(1), if (error) errorColor else INFO_BORDER_COLOR)
        }
        if (error) {
            addView(
                ImageView(themed).apply {
                    setImageResource(R.drawable.ic_error)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                },
                LinearLayout.LayoutParams(dp(ICON_DP), dp(ICON_DP)).apply {
                    marginEnd = dp(ICON_GAP_DP)
                },
            )
        }
        addView(
            TextView(themed).apply {
                text = message
                setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SP)
                setTextColor(if (error) errorColor else INFO_TEXT_COLOR)
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
    }

    private fun dp(value: Float): Int = (value * density).toInt()

    private companion object {
        const val GAP_DP = 8f
        const val EDGE_MARGIN_DP = 12f
        const val SHADOW_ROOM_DP = 6f
        const val MAX_WIDTH_DP = 252f
        const val PAD_H_DP = 12f
        const val PAD_V_DP = 10f
        const val CORNER_DP = 16f
        const val ELEVATION_DP = 3f
        const val ERROR_STROKE_DP = 1.5f
        const val INFO_STROKE_DP = 1f
        const val ICON_DP = 20f
        const val ICON_GAP_DP = 8f
        const val TEXT_SP = 14f
        const val START_SCALE = 0.85f
        const val ANIM_MS = 150L
        val INFO_TEXT_COLOR = Color.rgb(0x1F, 0x1F, 0x1F)
        val INFO_BORDER_COLOR = Color.rgb(0x75, 0x75, 0x75)
    }
}
