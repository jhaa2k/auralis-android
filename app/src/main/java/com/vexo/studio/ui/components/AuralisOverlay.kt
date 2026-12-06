package com.vexo.studio.ui.components

import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import com.vexo.studio.ui.theme.LocalVexoPalette

/** Keep Android's modal focus, back and IME behavior, but never darken the canvas. */
@Composable
internal fun AuralisClearDialogDim() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    DisposableEffect(window) {
        window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        window?.setDimAmount(0f)
        onDispose { }
    }
}

@Composable
internal fun AuralisFloatingOverlay(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalVexoPalette.current
    HoldFullscreenOverlay(true)
    Dialog(onDismissRequest = onDismissRequest) {
        AuralisClearDialogDim()
        Surface(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth().then(modifier),
            shape = RoundedCornerShape(20.dp),
            color = palette.panel,
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 8.dp,
        ) { Box { content() } }
    }
}

/** Same Material dialog actions and focus, with preview-safe backdrop treatment. */
@Composable
internal fun AuralisAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    val palette = LocalVexoPalette.current
    HoldFullscreenOverlay(true)
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            AuralisClearDialogDim()
            confirmButton()
        },
        modifier = modifier,
        dismissButton = dismissButton,
        title = title,
        text = text,
        shape = RoundedCornerShape(20.dp),
        containerColor = palette.panel,
    )
}
