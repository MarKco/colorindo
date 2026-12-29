package it.marcozanetti.colorindo.ui

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import it.marcozanetti.colorindo.MainViewModel
import it.marcozanetti.colorindo.R
import it.marcozanetti.colorindo.model.ColorUtils
import it.marcozanetti.colorindo.model.UiState
import it.marcozanetti.colorindo.util.ImageExporter
import kotlinx.coroutines.launch

private val iconPalette = listOf(
    0xFFFFEB3B, 0xFF00E5FF, 0xFFD500F9, 0xFFFF3D00, 0xFF00C853,
    0xFFFF1744, 0xFF1A237E, 0xFF00B8D4, 0xFFFFC400, 0xFFAA00FF,
).map { it.toInt() }

private val BUTTON_SIZE = 56.dp
private val ICON_SIZE = 44.dp
// Room reserved above/below the text for the two button rows.
private val BUTTON_ROWS_PADDING = PaddingValues(vertical = 88.dp)

private enum class Dialog { NONE, TEXT, FONT, BACKGROUND, TEXT_COLOR, STYLE }

@Composable
fun MainScreen(state: UiState, viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    var dialog by remember { mutableStateOf(Dialog.NONE) }

    // Icon tint is re-picked only when the background changes.
    val iconTint = remember(state.backgroundColor, state.useGradient) {
        Color(ColorUtils.pickIconTint(iconPalette, state.backgrounds))
    }

    // Keep status/navigation bar icons readable on the current background.
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val light = ColorUtils.luminance(state.backgroundColor) > 0.4
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    suspend fun capture() = layer.toImageBitmap().asAndroidBitmap()
    val savedMsg = stringResource(R.string.image_saved)
    val failedMsg = stringResource(R.string.image_save_failed)
    val snackbar = remember { SnackbarHostState() }
    val resetDoneMsg = stringResource(R.string.reset_done)
    val undoLabel = stringResource(R.string.undo)
    val chooserTitle = stringResource(R.string.share_chooser_title)

    Box(Modifier.fillMaxSize()) {
        Artwork(
            state = state,
            layer = layer,
            contentPadding = BUTTON_ROWS_PADDING,
            onBackgroundClick = viewModel::randomizeBackground,
            onTextClick = viewModel::randomizeTextColor,
            
        )

        // Buttons: overlaid so they are not part of the exported picture.
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(vertical = 12.dp)) {
            ButtonRow(Modifier.align(Alignment.TopCenter)) {
                ActionButton(Icons.Filled.Edit, R.string.edit_text, iconTint) { dialog = Dialog.TEXT }
                ActionButton(Icons.Filled.FontDownload, R.string.select_font, iconTint) { dialog = Dialog.FONT }
                ActionButton(
                    Icons.Filled.TextFields,
                    if (state.isUppercase) R.string.switch_to_lowercase else R.string.switch_to_uppercase,
                    iconTint,
                ) { viewModel.setIsUppercase(!state.isUppercase) }
                ActionButton(Icons.Filled.Restore, R.string.reset, iconTint) {
                    val previous = viewModel.resetAll()
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(resetDoneMsg, undoLabel, duration = SnackbarDuration.Long)
                        if (result == SnackbarResult.ActionPerformed && previous != null) viewModel.restore(previous)
                    }
                }
            }
            ButtonRow(Modifier.align(Alignment.BottomCenter)) {
                ActionButton(Icons.Filled.Palette, R.string.change_background_color, iconTint) { dialog = Dialog.BACKGROUND }
                ActionButton(Icons.Filled.FormatColorText, R.string.change_text_color, iconTint) { dialog = Dialog.TEXT_COLOR }
                ActionButton(Icons.Filled.Tune, R.string.style, iconTint) { dialog = Dialog.STYLE }
                if (ImageExporter.canSaveToGallery) {
                    ActionButton(Icons.Filled.Save, R.string.save_image, iconTint) {
                        scope.launch {
                            val ok = runCatching { ImageExporter.saveToGallery(context, capture()) }.getOrDefault(false)
                            Toast.makeText(context, if (ok) savedMsg else failedMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                ActionButton(Icons.Filled.Share, R.string.share_image, iconTint) {
                    scope.launch {
                        runCatching { ImageExporter.share(context, capture(), chooserTitle) }
                            .onFailure { Toast.makeText(context, failedMsg, Toast.LENGTH_SHORT).show() }
                    }
                }
            }
        }

        // Above the lower row of buttons.
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(bottom = 80.dp))
    }

    when (dialog) {
        Dialog.NONE -> Unit
        Dialog.TEXT -> TextDialog(
            initial = state.text,
            onConfirm = { viewModel.changeText(it); dialog = Dialog.NONE },
            onDismiss = { dialog = Dialog.NONE },
        )
        Dialog.FONT -> FontDialog(
            selectedIndex = state.fontIndex,
            onSelect = { viewModel.setSelectedFontIndex(it); dialog = Dialog.NONE },
            onDismiss = { dialog = Dialog.NONE },
        )
        Dialog.BACKGROUND -> ColorPickerDialog(
            onColorSelected = { viewModel.changeBackgroundColor(it); dialog = Dialog.NONE },
            onDismiss = { dialog = Dialog.NONE },
        )
        Dialog.TEXT_COLOR -> ColorPickerDialog(
            onColorSelected = { viewModel.changeTextColor(it); dialog = Dialog.NONE },
            onDismiss = { dialog = Dialog.NONE },
        )
        Dialog.STYLE -> StyleDialog(
            state = state,
            onHarmony = viewModel::setHarmony,
            onGradient = viewModel::setGradient,
            onShadow = viewModel::setShadow,
            onOutline = viewModel::setOutline,
            onTilt = viewModel::setTilt,
            onDismiss = { dialog = Dialog.NONE },
        )
    }
}

@Composable
private fun ButtonRow(modifier: Modifier, content: @Composable () -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

@Composable
private fun ActionButton(icon: ImageVector, descriptionRes: Int, tint: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(BUTTON_SIZE)) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(descriptionRes),
            modifier = Modifier.size(ICON_SIZE),
            tint = tint,
        )
    }
}
