package it.marcozanetti.colorindo.model

import kotlin.random.Random

enum class Harmony { RANDOM, COMPLEMENTARY, ANALOGOUS, TRIADIC }

data class UiState(
    val text: String = DEFAULT_TEXT,
    val backgroundColor: Int,
    val textColor: Int,
    val fontIndex: Int = 0,
    val isUppercase: Boolean = true,
    val harmony: Harmony = Harmony.RANDOM,
    val useGradient: Boolean = false,
    val shadow: Boolean = false,
    val outline: Boolean = false,
    val tilt: Boolean = false,
) {
    /** Colors the text has to stay readable against. */
    val backgrounds: List<Int>
        get() = if (useGradient) listOf(backgroundColor, ColorUtils.gradientEnd(backgroundColor)) else listOf(backgroundColor)

    /** A new random background on which the text, whose color stays, can be read. A text of middle lightness may have to change. */
    fun withReadableBackground(rnd: Random = Random): UiState {
        repeat(MAX_TRIES) {
            val next = copy(backgroundColor = ColorUtils.randomColor(rnd))
            if (next.backgrounds.all { ColorUtils.contrastRatio(textColor, it) >= ColorUtils.MIN_CONTRAST }) return next
        }
        val next = copy(backgroundColor = ColorUtils.randomColor(rnd))
        return next.copy(textColor = ColorUtils.harmonicColor(next.backgroundColor, Harmony.RANDOM, rnd, next.backgrounds))
    }

    companion object {
        private const val MAX_TRIES = 200
        const val DEFAULT_TEXT = "COLORINDO"
        const val RESET_FONT_INDEX = 1 // Suez One
        const val RESET_BACKGROUND = 0xFFBBDEFB.toInt() // light blue
        const val RESET_TEXT_COLOR = 0xFFFFA000.toInt() // dark yellow

        fun random(rnd: Random = Random): UiState {
            val background = ColorUtils.randomColor(rnd)
            return UiState(backgroundColor = background, textColor = ColorUtils.harmonicColor(background, Harmony.RANDOM, rnd))
        }

        fun reset(rnd: Random = Random) = UiState(
            text = Words.random(rnd),
            backgroundColor = RESET_BACKGROUND,
            textColor = RESET_TEXT_COLOR,
            fontIndex = RESET_FONT_INDEX,
        )
    }
}

object Words {
    private val list = listOf(
        "AMORE", "BELLE", "CANTO", "DOLCE", "ESTATE", "FIORE", "GIOIA", "HOTEL", "ITALIA", "LAGO",
        "MARE", "NOTTE", "OCEANO", "PACE", "FESTA", "RADIO", "SOLE", "TERRA", "UNITA", "VITA",
        "ZONA", "ALBA", "BOSCO", "CASA", "PIZZA", "GATTO", "ACQUA", "MUSICA", "NUVOLA",
        "OPERA", "PIANO", "QUIETO", "ROMA", "SERRA", "TEMPO", "VERDE", "FELICE", "RESPIRO"
    )

    fun random(rnd: Random = Random): String = list.random(rnd)
}
