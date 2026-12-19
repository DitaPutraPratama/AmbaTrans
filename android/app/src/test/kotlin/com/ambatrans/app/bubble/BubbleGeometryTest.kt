package com.ambatrans.app.bubble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleGeometryTest {
    private val usable = Bounds(0, 100, 1000, 2000)

    @Test
    fun `edge follows which half the centre is in`() {
        assertEquals("left", BubbleGeometry.edgeFor(100, 1000))
        assertEquals("right", BubbleGeometry.edgeFor(700, 1000))
        assertEquals("right", BubbleGeometry.edgeFor(500, 1000))
    }

    @Test
    fun `snapped x sits on the chosen edge`() {
        assertEquals(0, BubbleGeometry.snappedX("left", 150, usable))
        assertEquals(850, BubbleGeometry.snappedX("right", 150, usable))
    }

    @Test
    fun `y fraction round-trips and survives a taller screen`() {
        val y = BubbleGeometry.yFor(0.35f, 150, usable)
        assertEquals(0.35f, BubbleGeometry.fractionFor(y, 150, usable), 0.01f)
        val tall = Bounds(0, 0, 1000, 3000)
        assertEquals(0.35f, BubbleGeometry.fractionFor(BubbleGeometry.yFor(0.35f, 150, tall), 150, tall), 0.01f)
    }

    @Test
    fun `y and fraction are clamped`() {
        assertEquals(100, BubbleGeometry.yFor(-1f, 150, usable))
        assertEquals(1850, BubbleGeometry.yFor(2f, 150, usable))
        assertEquals(0f, BubbleGeometry.fractionFor(0, 150, usable), 0f)
        assertEquals(1f, BubbleGeometry.fractionFor(5000, 150, usable), 0f)
    }

    @Test
    fun `dismiss target sits centred above the bottom and catches nearby points`() {
        val (cx, cy) = BubbleGeometry.dismissCenter(usable, 200)
        assertEquals(500 to 1800, cx to cy)
        assertTrue(BubbleGeometry.isNear(cx + 60, cy + 80, cx, cy, 100))
        assertFalse(BubbleGeometry.isNear(cx + 80, cy + 80, cx, cy, 100))
    }

    @Test
    fun `callout width is capped on wide screens and shrinks to fit narrow ones`() {
        val right = Bounds(850, 500, 1000, 650)
        assertEquals(500, BubbleGeometry.calloutMaxWidth(right, "right", usable, gap = 20, margin = 30, capWidth = 500))
        assertEquals(800, BubbleGeometry.calloutMaxWidth(right, "right", usable, gap = 20, margin = 30, capWidth = 900))
        val left = Bounds(0, 500, 150, 650)
        assertEquals(800, BubbleGeometry.calloutMaxWidth(left, "left", usable, gap = 20, margin = 30, capWidth = 900))
    }

    @Test
    fun `callout opens on the inner side of the bubble and stays within usable bounds`() {
        val right = Bounds(850, 120, 1000, 270)
        assertEquals(530 to 100, BubbleGeometry.calloutPosition(right, "right", usable, 300, 250, gap = 20))
        val lowLeft = Bounds(0, 1850, 150, 2000)
        assertEquals(170 to 1750, BubbleGeometry.calloutPosition(lowLeft, "left", usable, 300, 250, gap = 20))
    }
}
