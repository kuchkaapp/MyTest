package com.numbergame.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Zinc100 = Color(0xFFF4F4F5)
val Zinc200 = Color(0xFFE4E4E7)
val Zinc300 = Color(0xFFD4D4D8)
val Zinc400 = Color(0xFFA1A1AA)
val Zinc500 = Color(0xFF71717A)
val Zinc600 = Color(0xFF52525B)
val Zinc700 = Color(0xFF3F3F46)
val Zinc800 = Color(0xFF27272A)
val Zinc900 = Color(0xFF18181B)
val Zinc950 = Color(0xFF09090B)

val Emerald300 = Color(0xFF6EE7B7)
val Emerald400 = Color(0xFF34D399)
val Emerald500 = Color(0xFF10B981)
val Emerald600 = Color(0xFF059669)
val Amber300 = Color(0xFFFCD34D)
val Amber400 = Color(0xFFFBBF24)
val Amber500 = Color(0xFFF59E0B)
val Rose300 = Color(0xFFFDA4AF)
val Rose400 = Color(0xFFFB7185)
val Rose500 = Color(0xFFF43F5E)
val Rose700 = Color(0xFFBE123C)
val Rose900 = Color(0xFF881337)
val Teal400 = Color(0xFF2DD4BF)
val Fuchsia400 = Color(0xFFE879F9)
val Yellow300 = Color(0xFFFDE047)
val Yellow400 = Color(0xFFFACC15)
val Blue200 = Color(0xFFBFDBFE)
val Blue900 = Color(0xFF1E3A8A)
val PlateBlue = Color(0xFF1D3F8F)

val RarityText = listOf(Zinc300, Emerald400, Teal400, Fuchsia400, Amber400)
val RarityBg = RarityText.mapIndexed { i, c -> c.copy(alpha = if (i == 0) 0.15f else 0.10f) }

private val Colors = darkColorScheme(
    primary = Emerald500,
    onPrimary = Color.White,
    background = Zinc950,
    onBackground = Zinc100,
    surface = Zinc950,
    onSurface = Zinc100,
    surfaceContainer = Zinc900,
    onSurfaceVariant = Zinc400,
    outline = Zinc700,
    inverseSurface = Zinc800,
    inverseOnSurface = Zinc100,
)

@Composable
fun GameTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = Colors, content = content)
