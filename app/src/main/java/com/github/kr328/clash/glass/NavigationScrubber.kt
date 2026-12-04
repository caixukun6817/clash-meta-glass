package com.github.kr328.clash.glass

import kotlin.math.roundToInt

/** Pixel geometry for a drag that previews a destination and commits only on release. */
internal class NavigationScrubber(private val itemCount: Int) {
    init { require(itemCount > 0) }

    var position: Float? = null
        private set
    private var itemWidth = 1f
    private var inset = 0f
    private var grabFraction = .5f
    private var rightToLeft = false

    fun begin(pointerX: Float, itemWidthPx: Float, insetPx: Float, displayedPosition: Float,
              rtl: Boolean = false): Float {
        require(itemWidthPx.isFinite() && itemWidthPx > 0f)
        require(insetPx.isFinite() && insetPx >= 0f)
        itemWidth = itemWidthPx
        inset = insetPx
        rightToLeft = rtl
        val current = displayedPosition.coerceIn(0f, (itemCount - 1).toFloat())
        val pointer = logicalPosition(pointerX)
        // Keep the original grab point when dragging the capsule; elsewhere, center it under the finger.
        grabFraction = if (pointer >= current && pointer <= current + 1f) pointer - current else .5f
        return (pointer - grabFraction).coerceIn(0f, (itemCount - 1).toFloat()).also { position = it }
    }

    fun move(pointerX: Float): Float? {
        if (position == null) return null
        return (logicalPosition(pointerX) - grabFraction)
            .coerceIn(0f, (itemCount - 1).toFloat()).also { position = it }
    }

    fun finish(): Int? = position?.roundToInt()?.coerceIn(0, itemCount - 1).also { cancel() }

    fun cancel() { position = null }

    private fun logicalPosition(pointerX: Float): Float {
        val logicalX = if (rightToLeft) itemWidth * itemCount + inset * 2f - pointerX else pointerX
        return (logicalX - inset) / itemWidth
    }
}
