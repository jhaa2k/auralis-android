package com.vexo.studio.engine.scene

import com.vexo.studio.model.LayerTiming

enum class TimelineDragMode { MOVE, TRIM_START, TRIM_END }

object TimelineEditing {
    fun editSnapped(t: LayerTiming, delta: Long, duration: Long, mode: TimelineDragMode, fps: Int): LayerTiming {
        if (delta == 0L) return t
        val anchor = if (mode == TimelineDragMode.TRIM_END) t.endMs.takeIf { it > 0 } ?: duration else t.startMs
        val target = LayerPropertyAnimation.snap((anchor + delta).coerceIn(0L, duration.coerceAtLeast(0L)), fps)
        return edit(t, target - anchor, duration, mode)
    }

    fun edit(t: LayerTiming, delta: Long, duration: Long, mode: TimelineDragMode): LayerTiming {
        if (delta == 0L) return t
        val total = duration.coerceAtLeast(1L)
        val minLength = minOf(100L, total)
        val start = t.startMs.coerceIn(0L, total - minLength)
        val openEnd = t.endMs == 0L
        val end = (if (openEnd) total else t.endMs).coerceIn(start + minLength, total)
        val (newStart, newEnd) = when (mode) {
            TimelineDragMode.MOVE -> {
                // An open clip follows the project end, so moving it only changes its start.
                if (openEnd) return t.copy(startMs = (start + delta).coerceIn(0L, total - minLength))
                val shift = delta.coerceIn(-start, total - end)
                start + shift to end + shift
            }
            TimelineDragMode.TRIM_START -> (start + delta).coerceIn(0L, end - minLength) to end
            TimelineDragMode.TRIM_END -> start to (end + delta).coerceIn(start + minLength, total)
        }
        return t.copy(startMs = newStart, endMs = if (openEnd && newEnd == total) 0L else newEnd)
    }
}
