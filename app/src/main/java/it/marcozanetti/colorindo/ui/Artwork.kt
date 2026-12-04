package it.marcozanetti.colorindo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.marcozanetti.colorindo.model.ColorUtils
import it.marcozanetti.colorindo.model.UiState

private const val TILT_DEGREES = -6f

/**
 * The picture: background (solid or gradient) + styled text. [layer] records it so it can be exported
 * as an image without the on-screen buttons.
 */
@Composable
fun Artwork(
    state: UiState,
    layer: GraphicsLayer,
    contentPadding: androidx.compose.foundation.layout.PaddingValues,
    onBackgroundClick: () -> Unit,
    onTextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundBrush = if (state.useGradient) {
        Brush.verticalGradient(listOf(Color(state.backgroundColor), Color(ColorUtils.gradientEnd(state.backgroundColor))))
    } else {
        SolidColor(Color(state.backgroundColor))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
            }
            .background(backgroundBrush)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                onBackgroundClick()
            }
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        StyledText(state = state, onClick = onTextClick)
    }
}

@Composable
private fun StyledText(state: UiState, onClick: () -> Unit) {
    val text = if (state.isUppercase) state.text.uppercase() else state.text.lowercase()
    val fontFamily = fontOptions[state.fontIndex.coerceIn(fontOptions.indices)].family
    val textColor = Color(state.textColor)
    val outlineColor = if (ColorUtils.contrastRatio(state.textColor, 0xFF000000.toInt()) >=
        ColorUtils.contrastRatio(state.textColor, 0xFFFFFFFF.toInt())
    ) Color.Black else Color.White

    val minFont = 24.sp
    val maxFont = 96.sp
    val base = TextStyle(
        fontFamily = fontFamily,
        textAlign = TextAlign.Center,
        lineHeight = ((minFont.value + maxFont.value) / 2 * 1.5f).sp,
    )
    val shadow = if (state.shadow) Shadow(Color.Black.copy(alpha = 0.55f), Offset(5f, 6f), 10f) else null
    val autoSize = TextAutoSize.StepBased(minFontSize = minFont, maxFontSize = maxFont)
    val outlineWidth: Dp = 6.dp

    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .then(if (state.tilt) Modifier.rotate(TILT_DEGREES) else Modifier)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (state.outline) {
            val strokePx = with(androidx.compose.ui.platform.LocalDensity.current) { outlineWidth.toPx() }
            // Bottom layer: the stroke (carries the shadow); the fill is drawn on top.
            BasicText(
                text = text,
                style = base.copy(
                    color = outlineColor,
                    shadow = shadow,
                    drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round),
                ),
                autoSize = autoSize,
            )
        }
        BasicText(
            text = text,
            style = base.copy(color = textColor, shadow = if (state.outline) null else shadow),
            autoSize = autoSize,
        )
    }
}
