package com.vexo.studio.ui.components

/** Use measured workspace and preview widths to reserve space for essential controls. */
object StudioLayoutPolicy{
    fun previewZoom(current:Float,delta:Float):Float{
        val base=current.takeIf{it.isFinite()}?.coerceIn(.5f,3.5f)?:1f
        val factor=delta.takeIf{it.isFinite()&&it>0f}?:1f
        return (base.toDouble()*factor).coerceIn(.5,3.5).toFloat()
    }
    fun previewPan(current:Float,delta:Float):Float{
        val base=current.takeIf{it.isFinite()}?.coerceIn(-400f,400f)?:0f
        val change=delta.takeIf{it.isFinite()}?:0f
        return (base.toDouble()+change).coerceIn(-400.0,400.0).toFloat()
    }
    fun backdropRadius(radius:Float):Float=radius.takeIf{it.isFinite()}?.coerceIn(0f,4096f)?:0f
    fun compactToolbar(widthDp:Float,fontScale:Float=1f):Boolean = !widthDp.isFinite() || widthDp<380f || (fontScale.isFinite()&&fontScale>1.25f&&widthDp<460f)
    fun overflowHistory(widthDp:Float,fontScale:Float=1f):Boolean = !widthDp.isFinite() || widthDp<260f || (fontScale.isFinite()&&fontScale>1.25f&&widthDp<340f)
    fun compactTransport(widthDp:Float):Boolean = !widthDp.isFinite() || widthDp<300f
    fun compactVerticalWorkspace(heightDp:Float):Boolean = heightDp.isFinite()&&heightDp<400f
    fun compactWorkspaceTabs(widthDp:Float,fontScale:Float):Boolean =
        !widthDp.isFinite() || widthDp<320f || (fontScale.isFinite()&&fontScale>1.25f&&widthDp<400f)
    fun splitWorkspace(widthDp:Float,landscape:Boolean):Boolean =
        widthDp.isFinite() && widthDp>=560f && (landscape||widthDp>=720f)
    /** Respect the requested share when possible, while reserving room for both panes. */
    fun splitPreviewShare(widthDp:Float,requested:Float):Float{
        val share=requested.takeIf{it.isFinite()}?.coerceIn(.30f,.65f)?:.43f
        if(!widthDp.isFinite()||widthDp<560f)return share
        val usable=widthDp-1f
        return share.coerceIn(240f/usable,1f-280f/usable)
    }
    /** Landscape phones reserve a narrow tool rail and prioritize the canvas. */
    fun landscapeEditor(widthDp:Float,landscape:Boolean):Boolean = landscape&&widthDp.isFinite()&&widthDp>=560f
    fun landscapePreviewShare(availableWidthDp:Float):Float {
        if (!availableWidthDp.isFinite() || availableWidthDp <= 0f) return .55f
        // Narrow usable panes (e.g. cutouts or split-screen insets) need extra
        // inspector room. Above 500dp keep the original preview-first balance.
        val previewFloor = if (availableWidthDp >= 500f) .48f else .45f
        return (1f - 260f / availableWidthDp).coerceIn(previewFloor, .60f)
    }
    /** Four 48 dp transport actions plus at least 48 dp for the seek track. */
    internal fun landscapeTransport(widthDp: Float, fontScale: Float): LandscapeTransportMode {
        val font = fontScale.takeIf { it.isFinite() }?.coerceIn(1f, 2.5f) ?: 1f
        if (!widthDp.isFinite() || widthDp < 260f) return LandscapeTransportMode.STACKED
        val timeWidth = 58f * font
        return when {
            widthDp >= 260f + 2f * timeWidth -> LandscapeTransportMode.SINGLE_BOTH
            widthDp >= 260f + timeWidth -> LandscapeTransportMode.SINGLE_ELAPSED
            else -> LandscapeTransportMode.SINGLE_NO_TIMES
        }
    }
    fun compactNavigation(widthDp:Float,fontScale:Float):Boolean =
        !widthDp.isFinite() || widthDp<360f || (fontScale.isFinite()&&fontScale>1.2f&&widthDp<440f)
    fun sliderTouchHeight(scale:Float):Float =
        (40f*(scale.takeIf{it.isFinite()}?:1f).coerceIn(.85f,1.25f)).coerceAtLeast(40f)
}

internal enum class LandscapeTransportMode { STACKED, SINGLE_NO_TIMES, SINGLE_ELAPSED, SINGLE_BOTH }
