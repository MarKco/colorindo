package it.marcozanetti.colorindo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import it.marcozanetti.colorindo.R
import it.marcozanetti.colorindo.model.Harmony
import it.marcozanetti.colorindo.model.UiState

@Composable
fun TextDialog(initial: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var input by remember { mutableStateOf(TextFieldValue(initial)) }
    val focusRequester = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_write_text)) },
        text = {
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
                input = input.copy(selection = TextRange(0, input.text.length))
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .focusRequester(focusRequester),
                minLines = 3,
                maxLines = 6,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Default),
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(input.text) }) { Text(stringResource(R.string.ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun FontDialog(selectedIndex: Int, onSelect: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_choose_font)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                fontOptions.forEachIndexed { idx, option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(idx) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = idx == selectedIndex, onClick = { onSelect(idx) })
                        Text(
                            option.name,
                            modifier = Modifier.padding(start = 8.dp),
                            fontFamily = option.family,
                            fontSize = 22.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun ColorPickerDialog(onColorSelected: (Int) -> Unit, onDismiss: () -> Unit) {
    val controller = rememberColorPickerController()
    var selectedColor by remember { mutableStateOf(Color.Red) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_choose_color)) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                HsvColorPicker(
                    modifier = Modifier
                        .size(260.dp)
                        .padding(8.dp),
                    controller = controller,
                    onColorChanged = { selectedColor = it.color },
                )
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .size(width = 80.dp, height = 40.dp)
                        .background(selectedColor, RoundedCornerShape(6.dp))
                        .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "#%06X".format(selectedColor.toArgb() and 0xFFFFFF),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onColorSelected(selectedColor.toArgb()) }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleDialog(
    state: UiState,
    onHarmony: (Harmony) -> Unit,
    onGradient: (Boolean) -> Unit,
    onShadow: (Boolean) -> Unit,
    onOutline: (Boolean) -> Unit,
    onTilt: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_style)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.palette_harmony), style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Harmony.entries.forEach { h ->
                        FilterChip(
                            selected = state.harmony == h,
                            onClick = { onHarmony(h) },
                            label = { Text(stringResource(h.labelRes())) },
                        )
                    }
                }
                SwitchRow(stringResource(R.string.effect_gradient), state.useGradient, onGradient)
                SwitchRow(stringResource(R.string.effect_shadow), state.shadow, onShadow)
                SwitchRow(stringResource(R.string.effect_outline), state.outline, onOutline)
                SwitchRow(stringResource(R.string.effect_tilt), state.tilt, onTilt)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) } },
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun Harmony.labelRes() = when (this) {
    Harmony.RANDOM -> R.string.harmony_random
    Harmony.COMPLEMENTARY -> R.string.harmony_complementary
    Harmony.ANALOGOUS -> R.string.harmony_analogous
    Harmony.TRIADIC -> R.string.harmony_triadic
}
