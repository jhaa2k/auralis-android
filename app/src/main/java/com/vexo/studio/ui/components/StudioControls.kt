package com.vexo.studio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.HelpOutline
import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vexo.studio.model.PropertyDescriptor
import com.vexo.studio.model.PropertyRegistry
import com.vexo.studio.ui.theme.LocalVexoPalette
import kotlin.math.roundToInt

/** Main Auralis editor control chrome. Values and gestures continue to share the engine-backed controls. */
internal val LocalAuralisControlChrome = staticCompositionLocalOf { false }

@Composable
private fun InspectorControlLabel(label: String, modifier: Modifier = Modifier) {
    val palette = LocalVexoPalette.current
    val text = inspectorControlLabel(label)
    if (LocalAuralisControlChrome.current) {
        MaterialText(text, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary,
            modifier = modifier.then(inspectorLabelSemantics(label)), maxLines = 2, overflow = TextOverflow.Ellipsis)
    } else {
        Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary,
            modifier = modifier.then(inspectorLabelSemantics(label)), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun inspectorLabelSemantics(label: String): Modifier =
    if (inspectorControlLabel(label) != label) Modifier.clearAndSetSemantics { contentDescription = label }
    else Modifier

/**
 * Transport-style slider with rounded track, tick marks and ring thumb
 * - Default value tick marker on the track
 * - Double-tap anywhere on track OR label to reset to default
 * - Tap numeric readout for exact keyboard editing
 * - Optional accessible property help dialog
 */
@Composable
fun StudioSlider(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    defaultValue: Float,
    units: String = "",
    step: Float = 0.01f,
    helpText: String? = null,
    showHelpIcon: Boolean = true,
    onValueChange: (Float) -> Unit,
    onCommit: () -> Unit = {}
) {
    val palette = LocalVexoPalette.current
    val editorial = LocalAuralisControlChrome.current
    val currentChange by rememberUpdatedState(onValueChange)
    val currentCommit by rememberUpdatedState(onCommit)
    var showNumericDialog by rememberSaveable { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    HoldFullscreenOverlay(showNumericDialog || showHelpDialog)

    val clamped = SliderValuePolicy.safe(value,min,max,defaultValue)

    val inputStep = SliderValuePolicy.inputStep(step)
    val numericValue = SliderValuePolicy.format(clamped, inputStep)
    fun commitValue(next: Float) {
        if (next != clamped) {
            currentChange(next)
            currentCommit()
        }
    }
    val decrementEnabled = clamped > min
    val incrementEnabled = clamped < max

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        if (editorial) HorizontalDivider(color = palette.border.copy(alpha = .48f))
        Row(
            modifier = Modifier.fillMaxWidth().then(if (editorial) Modifier.padding(top = 2.dp) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(defaultValue, min, max) {
                        detectTapGestures(onDoubleTap = {
                            currentChange(SliderValuePolicy.safe(defaultValue, min, max, min))
                            currentCommit()
                        })
                    }
            ) {
                InspectorControlLabel(label, Modifier.weight(1f, fill = false))
                if (showHelpIcon && !helpText.isNullOrBlank()) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Outlined.HelpOutline,
                        contentDescription = "Help for $label",
                        tint = palette.textSecondary,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(role=Role.Button) { showHelpDialog = true }
                    )
                }
            }

            val formatted = if (units.isEmpty()) numericValue else "$numericValue $units"
            Box(
                modifier = Modifier
                    .then(if (editorial) Modifier.heightIn(min = 40.dp) else Modifier
                        .border(1.dp, palette.border, palette.shape).background(palette.glassPanel, palette.shape))
                    .clickable(role = Role.Button, onClickLabel = "Enter exact value") { showNumericDialog = true }
                    .semantics { contentDescription = "Edit $label value: $formatted" }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                if (editorial) MaterialText(formatted, style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace, color = palette.accent)
                else Text(formatted, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumericStepButton(false, "Decrease $label", decrementEnabled) {
                commitValue(SliderValuePolicy.nudge(clamped, inputStep, -1, min, max))
            }
            CompactStudioSlider(
                label = label,
                value = clamped,
                onChange = { currentChange(it) },
                modifier = Modifier.weight(1f).height(StudioLayoutPolicy.sliderTouchHeight(palette.controlScale).dp),
                min = min,
                max = max,
                step = inputStep,
                defaultValue = defaultValue,
                onCommit = { currentCommit() }
            )
            NumericStepButton(true, "Increase $label", incrementEnabled) {
                commitValue(SliderValuePolicy.nudge(clamped, inputStep, 1, min, max))
            }
        }
    }

    if (showNumericDialog) {
        var input by rememberSaveable { mutableStateOf(numericValue) }
        val exact = SliderValuePolicy.exactInput(input, min, max)
        val nudgeBase = SliderValuePolicy.safe(SliderValuePolicy.parse(input) ?: clamped, min, max, defaultValue)
        val stepLabel = SliderValuePolicy.format(inputStep, inputStep)
        val focusManager = LocalFocusManager.current
        fun applyExact() {
            val next = exact ?: return
            focusManager.clearFocus()
            commitValue(next)
            showNumericDialog = false
        }
        fun adjust(direction: Int) {
            val next = SliderValuePolicy.nudge(nudgeBase, inputStep, direction, min, max)
            input = SliderValuePolicy.format(next, inputStep)
        }
        AlertDialog(
            onDismissRequest = { showNumericDialog = false },
            title = { Text(label.uppercase(), style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Range: ${SliderValuePolicy.format(min, inputStep)}–${SliderValuePolicy.format(max, inputStep)} $units",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it.take(32) },
                        label = { Text("Exact value") },
                        singleLine = true,
                        isError = exact == null && input.isNotBlank(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { applyExact() }),
                        supportingText = if (exact == null && input.isNotBlank()) {
                            { Text("Enter a number within the range.") }
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(enabled = nudgeBase > min, onClick = { adjust(-1) }) { Text("−$stepLabel") }
                        TextButton(onClick = { input = SliderValuePolicy.format(SliderValuePolicy.safe(defaultValue, min, max, min), inputStep) }) { Text("RESET") }
                        TextButton(enabled = nudgeBase < max, onClick = { adjust(1) }) { Text("+$stepLabel") }
                    }
                }
            },
            confirmButton = { TextButton(enabled = exact != null, onClick = ::applyExact) { Text("APPLY") } },
            dismissButton = { TextButton(onClick = { showNumericDialog = false }) { Text("CANCEL") } }
        )
    }

    if (showHelpDialog && !helpText.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(label.uppercase(), style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "$helpText\n\nDefault: $defaultValue $units\nRange: $min – $max\nTip: Double-tap slider to reset.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("CLOSE") }
            }
        )
    }
}

/** The icon is visually compact without making adjacent controls harder to tap. */
@Composable
internal fun NumericStepButton(increase: Boolean, action: String, enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalVexoPalette.current
    Box(
        Modifier.size(48.dp)
            .clip(palette.buttonShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = action },
        contentAlignment = Alignment.Center
    ) {
        val editorial = LocalAuralisControlChrome.current
        Box(
            Modifier.size(24.dp).clip(palette.buttonShape).then(if (editorial) Modifier else Modifier
                .background(if (enabled) palette.panelElevated else Color.Transparent)
                .border(1.dp, palette.border.copy(alpha = if (enabled) 1f else .4f), palette.buttonShape)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (increase) Icons.Filled.Add else Icons.Filled.Remove,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = (if (editorial) palette.accent else palette.textPrimary).copy(alpha = if (enabled) 1f else .32f)
            )
        }
    }
}

@Composable
fun RegisteredSlider(
    descriptorKey: String,
    value: Float,
    showHelpIcon: Boolean = true,
    onValueChange: (Float) -> Unit,
    onCommit: () -> Unit = {}
) {
    val desc: PropertyDescriptor = PropertyRegistry.descriptors[descriptorKey]
        ?: PropertyDescriptor(descriptorKey, descriptorKey, "", value, 0f, 10f, 0.1f, "")
    StudioSlider(
        label = desc.label,
        value = value,
        min = desc.min,
        max = desc.max,
        defaultValue = desc.defaultValue,
        units = desc.units,
        step = desc.step,
        helpText = desc.help,
        showHelpIcon = showHelpIcon,
        onValueChange = onValueChange,
        onCommit = onCommit
    )
}

@Composable
fun StudioToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalVexoPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value=checked,role=Role.Switch,onValueChange=onCheckedChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val editorial = LocalAuralisControlChrome.current
        if (editorial) {
            Row(Modifier.weight(1f).heightIn(min = 36.dp).padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                InspectorControlLabel(label)
            }
            MaterialText(if (checked) "On" else "Off",
                modifier = Modifier.background(if (checked) palette.accent.copy(alpha = .12f) else palette.panelElevated, palette.buttonShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace,
                color = if (checked) palette.accent else palette.textSecondary)
        } else {
        Text(
            text = inspectorControlLabel(label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            modifier=Modifier.weight(1f).padding(end=8.dp).then(inspectorLabelSemantics(label))
        )
        Switch(checked=checked,onCheckedChange=null,colors=SwitchDefaults.colors(
            checkedThumbColor=palette.accentOn,checkedTrackColor=palette.accent,checkedBorderColor=palette.accent,
            uncheckedThumbColor=palette.textSecondary,uncheckedTrackColor=palette.panelElevated,uncheckedBorderColor=palette.border
        ))
        }
    }
}

@Composable
fun <T> StudioChipSelector(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    val palette = LocalVexoPalette.current
    val editorial = LocalAuralisControlChrome.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        if (editorial) {
            InspectorControlLabel(label)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                options.forEach { opt ->
                    val active = opt == selected
                    Column(Modifier.width(IntrinsicSize.Max).selectable(active, role = Role.RadioButton) { onSelect(opt) }) {
                        Box(Modifier.heightIn(min = 44.dp).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                            MaterialText(optionLabel(opt), style = MaterialTheme.typography.labelMedium,
                                color = if (active) palette.accent else palette.textSecondary, maxLines = 1)
                        }
                        HorizontalDivider(color = if (active) palette.accent else palette.border.copy(alpha = .54f))
                    }
                }
            }
            return@Column
        }
        Text(
            text = inspectorControlLabel(label).uppercase(),
            modifier = inspectorLabelSemantics(label),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                val isSelected = opt == selected
                Box(
                    modifier = Modifier
                        .border(1.dp, if (isSelected) palette.accent else palette.border, palette.buttonShape)
                        .background(if (isSelected) palette.accent else palette.glassPanel, palette.buttonShape)
                        .selectable(selected=isSelected,role=Role.RadioButton,onClick={onSelect(opt)})
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = optionLabel(opt).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) palette.accentOn else palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun StudioColorPickerRow(label:String,argb:Int,onColorChange:(Int)->Unit){
    val palette=LocalVexoPalette.current
    var open by remember{mutableStateOf(false)}
    HoldFullscreenOverlay(open)
    Row(Modifier.fillMaxWidth().clip(palette.shape).clickable{open=true}.padding(vertical=6.dp,horizontal=2.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        if (LocalAuralisControlChrome.current) {
            InspectorControlLabel(label, Modifier.weight(1f))
            MaterialText("#%08X".format(argb), style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace, color = palette.accent)
            ColorSwatch(argb, Modifier.width(31.dp).height(18.dp))
        } else {
            Text(inspectorControlLabel(label),style=MaterialTheme.typography.labelSmall,color=palette.textSecondary,modifier=Modifier.weight(1f).then(inspectorLabelSemantics(label)))
            Text("#%08X".format(argb),style=MaterialTheme.typography.labelSmall,color=palette.textPrimary)
            ColorSwatch(argb,Modifier.size(32.dp))
        }
    }
    if(open)StudioColorWheelDialog(label,argb,{onColorChange(it);open=false},{open=false})
}

@Composable
private fun ColorSwatch(argb:Int,modifier:Modifier=Modifier){
    val p=LocalVexoPalette.current
    Canvas(modifier.clip(p.shape).border(1.dp,p.border,p.shape)){
        val cell=6.dp.toPx()
        for(y in 0..(size.height/cell).toInt())for(x in 0..(size.width/cell).toInt())drawRect(if((x+y)%2==0)Color(0xFFCCCCCC) else Color(0xFF777777),Offset(x*cell,y*cell),Size(cell,cell))
        drawRect(Color(argb))
    }
}

@Composable
private fun StudioColorWheelDialog(label:String,argb:Int,onApply:(Int)->Unit,onCancel:()->Unit){
    val p=LocalVexoPalette.current
    val initial=remember(argb){FloatArray(3).also{android.graphics.Color.colorToHSV(argb,it)}}
    var hue by rememberSaveable(argb){mutableStateOf(initial[0])}
    var saturation by rememberSaveable(argb){mutableStateOf(initial[1])}
    var value by rememberSaveable(argb){mutableStateOf(initial[2])}
    var alpha by rememberSaveable(argb){mutableStateOf(((argb ushr 24)and 255)/255f)}
    var hex by rememberSaveable(argb){mutableStateOf("%08X".format(argb))}
    val draft=android.graphics.Color.HSVToColor((alpha*255).roundToInt(),floatArrayOf(hue,saturation,value))
    fun sync(){hex="%08X".format(android.graphics.Color.HSVToColor((alpha*255).roundToInt(),floatArrayOf(hue,saturation,value)))}
    fun updateColor(color: Int) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color, hsv)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
        alpha = ((color ushr 24) and 255) / 255f
    }
    fun parseHex(input: String): Int? {
        val digits = input.trim().removePrefix("#")
        if (digits.length != 6 && digits.length != 8) return null
        if (!digits.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
        val color = digits.toLong(16).toInt()
        return if (digits.length == 6) color or 0xFF000000.toInt() else color
    }
    val parsed = parseHex(hex)
    val accentPreset = if (LocalAuralisControlChrome.current) p.accent.toArgb() else 0xFFA1E9D5.toInt()
    val presets=listOf(0xFFFFFFFF.toInt(),accentPreset,0xFF38BDF8.toInt(),0xFFF59E0B.toInt(),0xFFEF4444.toInt(),0xFFA855F7.toInt(),0xFF10B981.toInt(),0xFF000000.toInt(),0)
    val choose by rememberUpdatedState<(Offset,Float,Float)->Unit>({position,w,h->
        val dx=position.x-w*.5f;val dy=position.y-h*.5f;val radius=minOf(w,h)*.43f
        hue=((atan2(dy,dx)*180f/PI.toFloat())+360f)%360f
        saturation=(sqrt(dx*dx+dy*dy)/radius.coerceAtLeast(1f)).coerceIn(0f,1f)
        sync()
    })
    AlertDialog(onDismissRequest=onCancel,title={Text(label)},text={
        BoxWithConstraints(Modifier.fillMaxWidth().heightIn(max = 490.dp)) {
            val wheelSize = minOf(176.dp, maxWidth)
            val focusManager = LocalFocusManager.current
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val rainbow=listOf(Color.Red,Color.Yellow,Color.Green,Color.Cyan,Color.Blue,Color.Magenta,Color.Red)
                    Canvas(Modifier.size(wheelSize).pointerInput(Unit){detectTapGestures{choose(it,size.width.toFloat(),size.height.toFloat())}}.pointerInput(Unit){
                        detectDragGestures(onDragStart={choose(it,size.width.toFloat(),size.height.toFloat())}){change,_->choose(change.position,size.width.toFloat(),size.height.toFloat());change.consume()}
                    }){
                        val radius=size.minDimension*.43f
                        drawCircle(Brush.sweepGradient(rainbow,center),radius,center)
                        drawCircle(Brush.radialGradient(listOf(Color.White,Color.Transparent),center,radius),radius,center)
                        if(value<1f)drawCircle(Color.Black.copy(alpha=1f-value),radius,center)
                        val radians=hue*PI.toFloat()/180f
                        val mark=center+Offset(cos(radians),sin(radians))*radius*saturation
                        drawCircle(Color.Black,8.dp.toPx(),mark,style=Stroke(3.dp.toPx()))
                        drawCircle(Color.White,8.dp.toPx(),mark,style=Stroke(1.5.dp.toPx()))
                    }
                    StudioSlider("Hue",hue,0f,359.9f,0f,"°",.1f,onValueChange={hue=it;sync()})
                    StudioSlider("Saturation",saturation,0f,1f,1f,"",.01f,onValueChange={saturation=it;sync()})
                    StudioSlider("Brightness",value,0f,1f,1f,"",.01f,onValueChange={value=it;sync()})
                    StudioSlider("Opacity",alpha,0f,1f,1f,"",.01f,onValueChange={alpha=it;sync()})
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                        Column(Modifier.weight(1f)){Text("Original",style=MaterialTheme.typography.labelSmall);ColorSwatch(argb,Modifier.fillMaxWidth().height(32.dp))}
                        Column(Modifier.weight(1f)){Text("New",style=MaterialTheme.typography.labelSmall);ColorSwatch(draft,Modifier.fillMaxWidth().height(32.dp))}
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                        presets.forEach{col->ColorSwatch(col,Modifier.size(29.dp).clickable { updateColor(col); sync() })}
                    }
                }
                OutlinedTextField(
                    value = hex,
                    onValueChange = { input ->
                        hex = input
                        parseHex(input)?.let(::updateColor)
                    },
                    label = { Text("HEX · RRGGBB / AARRGGBB") },
                    singleLine = true,
                    isError = parsed == null,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    },confirmButton={TextButton(enabled=parsed!=null,onClick={parsed?.let(onApply)}){Text("APPLY")}},dismissButton={TextButton(onClick=onCancel){Text("CANCEL")}})
}
