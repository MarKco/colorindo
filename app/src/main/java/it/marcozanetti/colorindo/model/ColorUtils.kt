package it.marcozanetti.colorindo.model

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

/** Pure-Kotlin color helpers on ARGB ints (no android.* so they are unit-testable on the JVM). */
object ColorUtils {
    const val MIN_CONTRAST = 3.0
    private const val MAX_TRIES = 200
    private const val BLACK = 0xFF000000.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()

    fun randomColor(rnd: Random = Random): Int = rgb(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256))

    /**
     * A random color with a contrast of at least [MIN_CONTRAST] against every color in [against]. Black or white, whichever
     * reads better, if chance finds none.
     */
    private fun randomReadableColor(rnd: Random, against: List<Int>): Int {
        fun worst(c: Int) = against.minOf { contrastRatio(c, it) }
        repeat(MAX_TRIES) {
            val color = randomColor(rnd)
            if (worst(color) >= MIN_CONTRAST) return color
        }
        return listOf(BLACK, WHITE).maxBy { worst(it) }
    }

    fun rgb(r: Int, g: Int, b: Int): Int = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    fun luminance(color: Int): Double {
        fun channel(v: Int): Double {
            val n = v / 255.0
            return if (n <= 0.03928) n / 12.92 else ((n + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel((color shr 16) and 0xFF) +
            0.7152 * channel((color shr 8) and 0xFF) +
            0.0722 * channel(color and 0xFF)
    }

    /** WCAG contrast ratio, 1.0..21.0. */
    fun contrastRatio(c1: Int, c2: Int): Double {
        val l1 = luminance(c1)
        val l2 = luminance(c2)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    /** Returns [hue 0..360, saturation 0..1, value 0..1]. */
    fun toHsv(color: Int): FloatArray {
        val r = ((color shr 16) and 0xFF) / 255f
        val g = ((color shr 8) and 0xFF) / 255f
        val b = (color and 0xFF) / 255f
        val mx = max(r, max(g, b))
        val mn = min(r, min(g, b))
        val d = mx - mn
        val h = when {
            d == 0f -> 0f
            mx == r -> 60f * (((g - b) / d) % 6f)
            mx == g -> 60f * ((b - r) / d + 2f)
            else -> 60f * ((r - g) / d + 4f)
        }
        return floatArrayOf((h + 360f) % 360f, if (mx == 0f) 0f else d / mx, mx)
    }

    fun fromHsv(hue: Float, saturation: Float, value: Float): Int {
        val h = ((hue % 360f) + 360f) % 360f / 60f
        val s = saturation.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)
        val c = v * s
        val x = c * (1f - abs(h % 2f - 1f))
        val m = v - c
        val (r, g, b) = when (h.toInt()) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        fun ch(f: Float) = ((f + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
        return rgb(ch(r), ch(g), ch(b))
    }

    /** Second color of the background gradient: same family, hue shifted and a different lightness. */
    fun gradientEnd(background: Int): Int {
        val (h, s, v) = toHsv(background)
        val newV = if (v > 0.5f) v - 0.3f else v + 0.3f
        return fromHsv(h + 40f, max(s, 0.35f), newV)
    }

    /**
     * A color harmonic with [base] according to [harmony] (any color, for RANDOM). The result keeps a
     * contrast of at least [MIN_CONTRAST] against every color in [against] when that is possible.
     */
    fun harmonicColor(
        base: Int,
        harmony: Harmony,
        rnd: Random = Random,
        against: List<Int> = listOf(base),
    ): Int {
        val offset = when (harmony) {
            Harmony.RANDOM -> return randomReadableColor(rnd, against)
            Harmony.COMPLEMENTARY -> 180f
            Harmony.ANALOGOUS -> if (rnd.nextBoolean()) 30f else -30f
            Harmony.TRIADIC -> if (rnd.nextBoolean()) 120f else -120f
        } + (rnd.nextFloat() * 20f - 10f)

        val (h, s, _) = toHsv(base)
        val hue = h + offset
        val sat = max(s, 0.55f)
        val candidates = listOf(
            fromHsv(hue, sat, 0.7f + rnd.nextFloat() * 0.3f),
            fromHsv(hue, sat, 1f),
            fromHsv(hue, sat * 0.5f, 1f),
            fromHsv(hue, 1f, 0.25f),
            fromHsv(hue, 1f, 0.08f),
            fromHsv(hue, 0.1f, 1f),
            BLACK,
            WHITE,
        )
        fun worst(c: Int) = against.minOf { contrastRatio(c, it) }
        return candidates.firstOrNull { worst(it) >= MIN_CONTRAST } ?: candidates.maxBy { worst(it) }
    }

    /** Picks an icon tint from [palette] that is readable on every background, else black/white. */
    fun pickIconTint(palette: List<Int>, backgrounds: List<Int>, rnd: Random = Random): Int {
        fun worst(c: Int) = backgrounds.minOf { contrastRatio(c, it) }
        val ok = palette.filter { worst(it) >= MIN_CONTRAST }
        return if (ok.isNotEmpty()) ok.random(rnd) else listOf(BLACK, WHITE).maxBy { worst(it) }
    }
}
