package it.marcozanetti.colorindo.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ColorUtilsTest {
    private val black = 0xFF000000.toInt()
    private val white = 0xFFFFFFFF.toInt()

    @Test
    fun contrastBlackWhiteIs21() {
        assertEquals(21.0, ColorUtils.contrastRatio(black, white), 0.01)
        assertEquals(1.0, ColorUtils.contrastRatio(white, white), 0.0001)
    }

    @Test
    fun hsvRoundTrip() {
        val rnd = Random(1)
        repeat(200) {
            val c = ColorUtils.randomColor(rnd)
            val (h, s, v) = ColorUtils.toHsv(c)
            assertEquals(c, ColorUtils.fromHsv(h, s, v))
        }
    }

    @Test
    fun complementaryIsOppositeHue() {
        val red = ColorUtils.rgb(255, 0, 0)
        val rnd = Random(2)
        repeat(50) {
            val c = ColorUtils.harmonicColor(red, Harmony.COMPLEMENTARY, rnd, against = emptyList<Int>().ifEmpty { listOf(black) })
            val (h, s, _) = ColorUtils.toHsv(c)
            if (s > 0.2f) assertTrue("hue $h", h in 160f..200f)
        }
    }

    @Test
    fun harmonicTextAlwaysReadable() {
        val rnd = Random(3)
        for (harmony in Harmony.entries) {
            repeat(500) {
                val bg = ColorUtils.randomColor(rnd)
                val text = ColorUtils.harmonicColor(bg, harmony, rnd)
                assertTrue(
                    "bg=${bg.toString(16)} text=${text.toString(16)}",
                    ColorUtils.contrastRatio(bg, text) >= ColorUtils.MIN_CONTRAST,
                )
            }
        }
    }

    @Test
    fun randomBackgroundKeepsTheTextReadable() {
        val rnd = Random(5)
        repeat(500) { i ->
            val state = UiState(backgroundColor = black, textColor = ColorUtils.randomColor(rnd), useGradient = i % 2 == 0)
            val next = state.withReadableBackground(rnd)
            val best = next.backgrounds.minOf { ColorUtils.contrastRatio(next.textColor, it) }
            // Where no color can do for both ends of a gradient, black or white is the best there is.
            assertTrue("$next", best >= ColorUtils.MIN_CONTRAST || next.textColor == black || next.textColor == white)
            if (!state.useGradient) assertTrue(best >= ColorUtils.MIN_CONTRAST)
        }
    }

    @Test
    fun gradientEndDiffersFromBackground() {
        val rnd = Random(4)
        repeat(100) {
            val bg = ColorUtils.randomColor(rnd)
            assertTrue(ColorUtils.gradientEnd(bg) != bg)
        }
    }

    @Test
    fun iconTintFallsBackToBlackOrWhite() {
        val tint = ColorUtils.pickIconTint(listOf(white), listOf(white))
        assertEquals(black, tint)
    }
}
