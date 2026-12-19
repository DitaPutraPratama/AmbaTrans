package com.ambatrans.app.bubble

/** Plain rectangle so geometry stays testable on the JVM (no android.graphics). */
data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

/** Position math for the bubble. All values are in pixels. */
object BubbleGeometry {
    const val EDGE_LEFT = "left"
    const val EDGE_RIGHT = "right"

    fun edgeFor(centerX: Int, screenWidth: Int): String = if (centerX < screenWidth / 2) EDGE_LEFT else EDGE_RIGHT

    fun snappedX(edge: String, size: Int, usable: Bounds): Int =
        if (edge == EDGE_LEFT) usable.left else usable.right - size

    fun yFor(fraction: Float, size: Int, usable: Bounds): Int {
        val range = (usable.height - size).coerceAtLeast(0)
        return usable.top + (fraction.coerceIn(0f, 1f) * range).toInt()
    }

    fun fractionFor(y: Int, size: Int, usable: Bounds): Float {
        val range = usable.height - size
        if (range <= 0) return 0f
        return ((y - usable.top).toFloat() / range).coerceIn(0f, 1f)
    }

    fun clampX(x: Int, size: Int, usable: Bounds): Int =
        x.coerceIn(usable.left, (usable.right - size).coerceAtLeast(usable.left))

    fun clampY(y: Int, size: Int, usable: Bounds): Int =
        y.coerceIn(usable.top, (usable.bottom - size).coerceAtLeast(usable.top))

    /** Centre of the dismiss target: horizontally centred, [bottomGap] px above the usable bottom. */
    fun dismissCenter(usable: Bounds, bottomGap: Int): Pair<Int, Int> =
        (usable.left + usable.width / 2) to (usable.bottom - bottomGap)

    /** True when two points are within [radius] px of each other. */
    fun isNear(ax: Int, ay: Int, bx: Int, by: Int, radius: Int): Boolean {
        val dx = (ax - bx).toLong()
        val dy = (ay - by).toLong()
        return dx * dx + dy * dy <= radius.toLong() * radius
    }

    /** Maximum width for a callout beside [bubble], staying [margin] px inside the opposite usable edge. */
    fun calloutMaxWidth(bubble: Bounds, edge: String, usable: Bounds, gap: Int, margin: Int, capWidth: Int): Int {
        val room = if (edge == EDGE_RIGHT) {
            bubble.left - gap - (usable.left + margin)
        } else {
            (usable.right - margin) - (bubble.right + gap)
        }
        return room.coerceAtLeast(1).coerceAtMost(capWidth)
    }

    /** Top-left position of a [width]x[height] callout beside [bubble], clamped inside [usable]. */
    fun calloutPosition(
        bubble: Bounds,
        edge: String,
        usable: Bounds,
        width: Int,
        height: Int,
        gap: Int,
    ): Pair<Int, Int> {
        val rawX = if (edge == EDGE_RIGHT) bubble.left - width - gap else bubble.right + gap
        val x = rawX.coerceIn(usable.left, (usable.right - width).coerceAtLeast(usable.left))
        val y = (bubble.top + bubble.height / 2 - height / 2).coerceIn(
            usable.top,
            (usable.bottom - height).coerceAtLeast(usable.top),
        )
        return x to y
    }
}
