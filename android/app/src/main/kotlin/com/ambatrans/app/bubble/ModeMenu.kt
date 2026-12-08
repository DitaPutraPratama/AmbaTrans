package com.ambatrans.app.bubble

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout

/**
 * Long-press menu window next to the bubble. Shows one page at a time (built by [MenuPages]);
 * opening another page replaces the window. Touching outside closes it.
 */
class ModeMenu(private val context: Context, private val windowManager: WindowManager) {
    private val density = context.resources.displayMetrics.density
    private var view: View? = null

    val isShown: Boolean get() = view != null

    /** [bubble] is the bubble window in screen pixels; the menu opens on the side away from [edge]. */
    fun show(bubble: Bounds, edge: String, usable: Bounds, content: (Context) -> View) {
        dismiss()
        val themed = ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault_Light)
        val root = OutsideTouchFrame(themed) { dismiss() }
        val shadowRoom = (SHADOW_ROOM_DP * density).toInt()
        root.setPadding(shadowRoom, shadowRoom, shadowRoom, shadowRoom)
        root.addView(content(themed))
        // Long lists (languages) scroll inside a capped height.
        val maxHeight = (usable.height * MAX_HEIGHT_FRACTION).toInt()
        root.measure(
            View.MeasureSpec.UNSPECIFIED,
            View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST),
        )
        val w = root.measuredWidth
        val h = root.measuredHeight
        val gap = (GAP_DP * density).toInt()
        val onRight = edge == BubbleGeometry.EDGE_RIGHT
        val params = WindowManager.LayoutParams(
            w,
            h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (onRight) bubble.left - w - gap else bubble.right + gap
            y =
                (bubble.top + bubble.height / 2 - h / 2).coerceIn(
                    usable.top,
                    (usable.bottom - h).coerceAtLeast(usable.top),
                )
        }
        windowManager.addView(root, params)
        view = root
        // Grows out of the bubble's side.
        root.pivotX = if (onRight) w.toFloat() else 0f
        root.pivotY = h / 2f
        root.alpha = 0f
        root.scaleX = START_SCALE
        root.scaleY = START_SCALE
        root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(ENTER_MS).start()
    }

    fun dismiss() {
        view?.let { runCatching { windowManager.removeView(it) } }
        view = null
    }

    /** Closes the menu when the user touches anywhere else. */
    @SuppressLint("ViewConstructor")
    private class OutsideTouchFrame(context: Context, private val onOutside: () -> Unit) : FrameLayout(context) {
        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) {
                onOutside()
                return true
            }
            return super.dispatchTouchEvent(event)
        }
    }

    private companion object {
        const val GAP_DP = 8f
        const val SHADOW_ROOM_DP = 6f
        const val START_SCALE = 0.85f
        const val ENTER_MS = 150L
        const val MAX_HEIGHT_FRACTION = 0.7f
    }
}
