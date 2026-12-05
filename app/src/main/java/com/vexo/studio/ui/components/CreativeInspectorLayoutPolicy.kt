package com.vexo.studio.ui.components

import com.vexo.studio.model.AnchorMode
import kotlin.math.roundToInt

internal object CreativeInspectorLayoutPolicy {
    fun columns(widthDp: Float, fontScale: Float): Int {
        if (!widthDp.isFinite() || widthDp <= 0f) return 1
        val font = fontScale.takeIf { it.isFinite() }?.coerceAtLeast(1f) ?: 1f
        val minTileWidth = 108f * font
        return ((widthDp + 8f) / (minTileWidth + 8f)).toInt().coerceIn(1, 3)
    }

    /** Featured cards take a complete row. Pack other cards in order between them. */
    fun <T> rows(entries: List<T>, columns: Int, featured: (T) -> Boolean): List<List<T>> = buildList {
        val slots = columns.coerceIn(1, 3)
        val compact = mutableListOf<T>()
        fun flush() {
            if (compact.isEmpty()) return
            add(compact.toList())
            compact.clear()
        }
        entries.forEach { entry ->
            if (featured(entry)) {
                flush()
                add(listOf(entry))
            } else {
                compact.add(entry)
                if (compact.size == slots) flush()
            }
        }
        flush()
    }

    data class Tile<T>(val item: T, val span: Int)

    /** Keep section order, giving larger spans to deliberately chosen sections. */
    fun <T> spannedRows(
        entries: List<T>,
        columns: Int,
        span: (T, Int) -> Int
    ): List<List<Tile<T>>> = buildList {
        val slots = columns.coerceIn(1, 3)
        val row = mutableListOf<Tile<T>>()
        var used = 0
        fun flush() {
            if (row.isEmpty()) return
            add(row.toList())
            row.clear()
            used = 0
        }
        entries.forEach { item ->
            val size = span(item, slots).coerceIn(1, slots)
            if (used + size > slots) flush()
            row.add(Tile(item, size))
            used += size
            if (used == slots) flush()
        }
        flush()
    }

    fun axis(size: Int, anchor: AnchorMode): PixelAxis {
        val offset = when (anchor) {
            AnchorMode.START -> -.5f
            AnchorMode.CENTER, AnchorMode.UNSET -> 0f
            AnchorMode.END -> .5f
        }
        return PixelAxis(size.coerceAtLeast(1), offset)
    }

    /** Anchor-aware view of base transform coordinates; editing never changes the anchor or schema. */
    class PixelAxis internal constructor(private val size: Int, private val anchorOffset: Float) {
        val min = ((-1f + anchorOffset) * size).roundToInt()
        val max = ((2f + anchorOffset) * size).roundToInt()

        fun display(stored: Float): Int =
            ((stored.takeIf { it.isFinite() }?.coerceIn(-1f, 2f) ?: .5f) + anchorOffset)
                .times(size).roundToInt()

        fun toStored(pixels: Int): Float =
            (pixels.coerceIn(min, max) / size.toFloat() - anchorOffset).coerceIn(-1f, 2f)

        fun nudge(stored: Float, direction: Int): Float {
            val current = stored.takeIf { it.isFinite() }?.coerceIn(-1f, 2f) ?: .5f
            return (current + direction.coerceIn(-1, 1) / size.toFloat()).coerceIn(-1f, 2f)
        }
    }
}
