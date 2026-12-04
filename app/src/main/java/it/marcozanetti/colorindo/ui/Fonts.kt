package it.marcozanetti.colorindo.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import it.marcozanetti.colorindo.R

data class FontOption(val name: String, val family: FontFamily)

val fontOptions: List<FontOption> = listOf(
    FontOption("Baloo Tamma", FontFamily(Font(R.font.baloo_tamma))),
    FontOption("Suez One", FontFamily(Font(R.font.suez_one))),
    FontOption("Wendy One", FontFamily(Font(R.font.wendy_one))),
    FontOption("Monoton", FontFamily(Font(R.font.monoton))),
    FontOption("Kids Magazine", FontFamily(Font(R.font.kids_magazine))),
    FontOption("Roboto", FontFamily(Font(R.font.roboto))),
    FontOption("Lato", FontFamily(Font(R.font.lato))),
    FontOption("Pacifico", FontFamily(Font(R.font.pacifico))),
    FontOption("Lobster", FontFamily(Font(R.font.lobster))),
    FontOption("Oswald", FontFamily(Font(R.font.oswald))),
    FontOption("Indie Flower", FontFamily(Font(R.font.indie_flower))),
    FontOption("Raleway", FontFamily(Font(R.font.raleway))),
)
