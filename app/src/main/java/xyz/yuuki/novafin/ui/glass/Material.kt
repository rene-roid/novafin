package xyz.yuuki.novafin.ui.glass

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.yuuki.glass.controls.GlassChip
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.theme.GlassTheme
import androidx.compose.material3.AlertDialog as MAlertDialog
import androidx.compose.material3.Checkbox as MCheckbox
import androidx.compose.material3.CircularProgressIndicator as MCircularProgressIndicator
import androidx.compose.material3.DropdownMenu as MDropdownMenu
import androidx.compose.material3.DropdownMenuItem as MDropdownMenuItem
import androidx.compose.material3.HorizontalDivider as MHorizontalDivider
import androidx.compose.material3.Icon as MIcon
import androidx.compose.material3.IconButton as MIconButton
import androidx.compose.material3.LinearProgressIndicator as MLinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet as MModalBottomSheet
import androidx.compose.material3.OutlinedButton as MOutlinedButton
import androidx.compose.material3.OutlinedTextField as MOutlinedTextField
import androidx.compose.material3.RadioButton as MRadioButton
import androidx.compose.material3.Slider as MSlider
import androidx.compose.material3.Switch as MSwitch
import androidx.compose.material3.TextButton as MTextButton
import androidx.compose.material3.AssistChip as MAssistChip
import androidx.compose.material3.FilledTonalButton as MFilledTonalButton
import androidx.compose.material3.FilledTonalIconButton as MFilledTonalIconButton
import androidx.compose.material3.FilterChip as MFilterChip
import xyz.yuuki.glass.material3.AlertDialog as GAlertDialog
import xyz.yuuki.glass.material3.Checkbox as GCheckbox
import xyz.yuuki.glass.material3.CircularProgressIndicator as GCircularProgressIndicator
import xyz.yuuki.glass.material3.DropdownMenu as GDropdownMenu
import xyz.yuuki.glass.material3.DropdownMenuItem as GDropdownMenuItem
import xyz.yuuki.glass.material3.HorizontalDivider as GHorizontalDivider
import xyz.yuuki.glass.material3.Icon as GIcon
import xyz.yuuki.glass.material3.IconButton as GIconButton
import xyz.yuuki.glass.material3.LinearProgressIndicator as GLinearProgressIndicator
import xyz.yuuki.glass.material3.ModalBottomSheet as GModalBottomSheet
import xyz.yuuki.glass.material3.OutlinedButton as GOutlinedButton
import xyz.yuuki.glass.material3.OutlinedTextField as GOutlinedTextField
import xyz.yuuki.glass.material3.RadioButton as GRadioButton
import xyz.yuuki.glass.material3.Slider as GSlider
import xyz.yuuki.glass.material3.Switch as GSwitch
import xyz.yuuki.glass.material3.TextButton as GTextButton

// Material's names, drawn by whichever style is in use. Screens import these instead of androidx.compose.material3's.

private typealias Slot = @Composable () -> Unit

@Composable
fun Icon(imageVector: ImageVector, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) =
    if (isGlass) GIcon(imageVector, contentDescription, modifier, tint) else MIcon(imageVector, contentDescription, modifier, tint)

@Composable
fun IconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: Slot) =
    if (isGlass) GIconButton(onClick, modifier, enabled, content = content) else MIconButton(onClick, modifier, enabled, content = content)

@Composable
fun FilledTonalIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: Slot) =
    if (isGlass) GIconButton(onClick, modifier, enabled, IconButtonDefaults.iconButtonColors(containerColor = GlassTheme.palette.fill), content = content)
    else MFilledTonalIconButton(onClick, modifier, enabled, content = content)

@Composable
fun TextButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) = if (isGlass) GTextButton(onClick, modifier, enabled, contentPadding = contentPadding, content = content)
else MTextButton(onClick, modifier, enabled, contentPadding = contentPadding, content = content)

/** [colors] is for Classic: the glass has its own. */
@Composable
fun OutlinedButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, colors: ButtonColors? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding, content: @Composable RowScope.() -> Unit,
) = if (isGlass) GOutlinedButton(onClick, modifier, enabled, content = content)
else MOutlinedButton(onClick, modifier, enabled, colors = colors ?: ButtonDefaults.outlinedButtonColors(), contentPadding = contentPadding, content = content)

@Composable
fun FilledTonalButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) =
    if (isGlass) GOutlinedButton(onClick, modifier, enabled, content = content) else MFilledTonalButton(onClick, modifier, enabled, content = content)

/** A chip: a filter when [selected] says whether it's on, else an action. With [remove] tapping takes it away, and that's what it says. [shape] is Classic's. */
@Composable
fun Chip(
    label: String, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean? = null, icon: ImageVector? = null,
    remove: String? = null, shape: Shape = FilterChipDefaults.shape,
) {
    if (isGlass) return GlassChip(label, onClick, if (remove == null) modifier else modifier.semantics { contentDescription = remove }, selected, icon ?: GlassIcons.Close.takeIf { remove != null })
    if (remove != null) return InputChip(true, onClick, { Text(label) }, modifier, trailingIcon = { MIcon(Icons.Rounded.Close, remove, Modifier.size(18.dp)) })
    val leading: Slot? = icon?.let { { MIcon(it, null, Modifier.size(18.dp)) } }
    if (selected != null) MFilterChip(selected, onClick, { Text(label) }, modifier, leadingIcon = leading, shape = shape)
    else MAssistChip(onClick, { Text(label) }, modifier, leadingIcon = leading, shape = shape)
}

@Composable
fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    if (isGlass) GSwitch(checked, onCheckedChange, modifier, enabled = enabled) else MSwitch(checked, onCheckedChange, modifier, enabled = enabled)

@Composable
fun Checkbox(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    if (isGlass) GCheckbox(checked, onCheckedChange, modifier, enabled) else MCheckbox(checked, onCheckedChange, modifier, enabled)

@Composable
fun RadioButton(selected: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    if (isGlass) GRadioButton(selected, onClick, modifier, enabled) else MRadioButton(selected, onClick, modifier, enabled)

/** [colors] is for Classic: the glass has its own. */
@Composable
fun Slider(
    value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0, onValueChangeFinished: (() -> Unit)? = null, colors: SliderColors? = null,
) = if (isGlass) GSlider(value, onValueChange, modifier, enabled, valueRange, steps, onValueChangeFinished)
else MSlider(value, onValueChange, modifier, enabled, valueRange, steps, onValueChangeFinished, colors ?: SliderDefaults.colors())

@Composable
fun OutlinedTextField(
    value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, label: Slot? = null, placeholder: Slot? = null,
    leadingIcon: Slot? = null, trailingIcon: Slot? = null, supportingText: Slot? = null, isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None, keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default, singleLine: Boolean = false, shape: Shape = OutlinedTextFieldDefaults.shape,
) = if (isGlass) GOutlinedTextField(
    value, onValueChange, modifier, enabled, label = label, placeholder = placeholder, leadingIcon = leadingIcon, trailingIcon = trailingIcon,
    supportingText = supportingText, isError = isError, visualTransformation = visualTransformation, keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions, singleLine = singleLine,
) else MOutlinedTextField(
    value, onValueChange, modifier, enabled, label = label, placeholder = placeholder, leadingIcon = leadingIcon, trailingIcon = trailingIcon,
    supportingText = supportingText, isError = isError, visualTransformation = visualTransformation, keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions, singleLine = singleLine, shape = shape,
)

@Composable
fun CircularProgressIndicator(modifier: Modifier = Modifier, color: Color = Color.Unspecified, strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth) =
    if (isGlass) GCircularProgressIndicator(modifier, if (color == Color.Unspecified) GlassTheme.palette.text2 else color, strokeWidth)
    else MCircularProgressIndicator(modifier, if (color == Color.Unspecified) ProgressIndicatorDefaults.circularColor else color, strokeWidth)

/** How far along something is, in a ring: Material's in both styles. */
@Composable
fun CircularProgressIndicator(progress: () -> Float, modifier: Modifier = Modifier, strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth) =
    MCircularProgressIndicator(progress, modifier, strokeWidth = strokeWidth)

@Composable
fun LinearProgressIndicator(
    progress: () -> Float, modifier: Modifier = Modifier, color: Color = ProgressIndicatorDefaults.linearColor,
    trackColor: Color = ProgressIndicatorDefaults.linearTrackColor, gapSize: Dp = 0.dp, drawStopIndicator: DrawScope.() -> Unit = {},
) = if (isGlass) GLinearProgressIndicator(progress, modifier, color, trackColor)
else MLinearProgressIndicator(progress, modifier, color, trackColor, gapSize = gapSize, drawStopIndicator = drawStopIndicator)

@Composable
fun HorizontalDivider(modifier: Modifier = Modifier, thickness: Dp = DividerDefaults.Thickness, color: Color = DividerDefaults.color) =
    if (isGlass) GHorizontalDivider(modifier) else MHorizontalDivider(modifier, thickness, color)

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit, confirmButton: Slot, modifier: Modifier = Modifier, dismissButton: Slot? = null, icon: Slot? = null,
    title: Slot? = null, text: Slot? = null,
) = if (isGlass) GAlertDialog(onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text)
else MAlertDialog(onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text)

/** [containerColor] is Classic's: the glass has its own. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit, modifier: Modifier = Modifier, sheetState: SheetState = rememberModalBottomSheetState(),
    containerColor: Color? = null, content: @Composable ColumnScope.() -> Unit,
) = if (isGlass) GModalBottomSheet(onDismissRequest, modifier, sheetState, content = content)
else MModalBottomSheet(onDismissRequest, modifier, sheetState, containerColor = containerColor ?: BottomSheetDefaults.ContainerColor, content = content)

@Composable
fun DropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    if (isGlass) GDropdownMenu(expanded, onDismissRequest, modifier, content = content) else MDropdownMenu(expanded, onDismissRequest, modifier, content = content)

@Composable
fun DropdownMenuItem(text: Slot, onClick: () -> Unit, modifier: Modifier = Modifier, leadingIcon: Slot? = null, trailingIcon: Slot? = null, enabled: Boolean = true) =
    if (isGlass) GDropdownMenuItem(text, onClick, modifier, leadingIcon, trailingIcon, enabled) else MDropdownMenuItem(text, onClick, modifier, leadingIcon, trailingIcon, enabled)
