package com.example.desklauncher.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Immutable
class Pal(
    val window: Color,
    val title: Color,
    val text: Color,
    val sub: Color,
    val taskbar: Color,
    val menu: Color,
    val accent: Color,
    val field: Color,
    val border: Color,
    val danger: Color,
)

val DarkPal = Pal(
    window = Color(0xFF1C1D22), title = Color(0xFF282A31), text = Color(0xFFF1F2F4),
    sub = Color(0xFF9CA0AA), taskbar = Color(0xEB16171B), menu = Color(0xF51E1F25),
    accent = Color(0xFF4C8DFF), field = Color(0xFF2D2F37), border = Color(0xFF3A3D47),
    danger = Color(0xFFFF5F57),
)

val LightPal = Pal(
    window = Color(0xFFFFFFFF), title = Color(0xFFECEDF2), text = Color(0xFF16171B),
    sub = Color(0xFF6B6F7B), taskbar = Color(0xEBF4F5F8), menu = Color(0xF5FFFFFF),
    accent = Color(0xFF2F6BFF), field = Color(0xFFEDEEF2), border = Color(0xFFD5D8E0),
    danger = Color(0xFFE5483F),
)

val LocalPal = staticCompositionLocalOf { DarkPal }

class Wallpaper(val name: String, val colors: List<Color>) {
    val brush: Brush = Brush.linearGradient(colors)
}

/** 5 fonds d'écran en dégradés : aucun fichier image, donc zéro mémoire d'image à charger. */
object Wallpapers {
    val list = listOf(
        Wallpaper("Aurore", listOf(Color(0xFF0F2027), Color(0xFF2C5364), Color(0xFF2AA198))),
        Wallpaper("Océan", listOf(Color(0xFF021B3A), Color(0xFF0B4F9C), Color(0xFF3DA5F4))),
        Wallpaper("Crépuscule", listOf(Color(0xFF2B1055), Color(0xFF7597DE), Color(0xFFE46A8B))),
        Wallpaper("Forêt", listOf(Color(0xFF0B2B1E), Color(0xFF1F6F4A), Color(0xFF9BCB5B))),
        Wallpaper("Minuit", listOf(Color(0xFF05060A), Color(0xFF1B1F3B), Color(0xFF45407A))),
    )
}

/** Texte léger basé sur BasicText (pas besoin de Material). */
@Composable
fun Txt(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalPal.current.text,
    size: TextUnit = 14.sp,
    weight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign = TextAlign.Unspecified,
    shadow: Shadow? = null,
    softWrap: Boolean = true,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size,
            fontWeight = weight,
            textAlign = align,
            shadow = shadow,
        ),
        overflow = TextOverflow.Ellipsis,
        softWrap = softWrap,
        maxLines = maxLines,
    )
}
