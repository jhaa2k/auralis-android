package com.vexo.studio.ui.screens

/** The widths refer to measured content, after padding/insets, not device screen width. */
internal object LibraryWorkspaceGrid {
    fun savedPresetColumns(width: Float): Int = when {
        !width.isFinite() || width < 260f -> 1
        width < 515f -> 2
        width < 690f -> 3
        else -> 4
    }

    fun settingsColumns(width: Float, fontScale: Float): Int {
        if (!width.isFinite() || width < 280f) return 1
        val scale = if (fontScale.isFinite()) fontScale.coerceAtLeast(1f) else 1f
        val effectiveWidth = width / scale
        return when {
            effectiveWidth < 280f -> 1
            effectiveWidth < 580f -> 2
            else -> 3
        }
    }

    /** Large categories have a purposeful wide span rather than randomized layout. */
    fun settingsSpan(columns: Int, featured: Boolean): Int = if (featured) minOf(2, columns.coerceAtLeast(1)) else 1

    fun <T> settingsRows(entries: List<T>, columns: Int, featured: (T) -> Boolean): List<List<T>> = buildList {
        val slots = columns.coerceAtLeast(1)
        var remaining = slots
        var row = mutableListOf<T>()
        for (entry in entries) {
            val span = settingsSpan(slots, featured(entry))
            if (span > remaining) {
                add(row.toList())
                row = mutableListOf()
                remaining = slots
            }
            row.add(entry)
            remaining -= span
        }
        if (row.isNotEmpty()) add(row.toList())
    }
}
