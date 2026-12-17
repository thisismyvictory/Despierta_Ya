package com.personal.despiertaya.ui.theme

import androidx.compose.ui.graphics.Color

val MidnightBg = Color(0xFF0D1117)
val CardSlate = Color(0xFF161B22)
val CardBorder = Color(0xFF262D37)
val SurfaceElevated = Color(0xFF1F2630)

val AccentDarkText = Color(0xFF0D1117)
val MintGreen = Color(0xFF2EC4B6)
val CoralRed = Color(0xFFE63946)
val TextPrimary = Color(0xFFF0F6FC)
val TextSecondary = Color(0xFF8B949E)

enum class AccentPalette(val displayName: String, val color: Color) {
    NIGHT_SKY_BLUE("Azul Cielo Nocturno", Color(0xFF58A6FF)),
    SAGE_GREEN("Verde Salvia", Color(0xFF4FD1C5)),
    SOFT_MINT("Menta Suave", Color(0xFF56D364)),
    CALM_LAVENDER("Lavanda Calma", Color(0xFFA371F7)),
    SOFT_CORAL("Coral Suave", Color(0xFFF78166));

    companion object {
        val Default = NIGHT_SKY_BLUE

        fun fromName(name: String?): AccentPalette {
            return entries.firstOrNull { it.name == name } ?: Default
        }
    }
}
