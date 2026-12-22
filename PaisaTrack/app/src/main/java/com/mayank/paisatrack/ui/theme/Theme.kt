package com.mayank.paisatrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Brand: deep indigo (calm, trustworthy) with a coral accent.
private val Indigo900 = Color(0xFF1C2366)
private val Indigo700 = Color(0xFF2F3A9E)
private val Indigo100 = Color(0xFFDDE1FF)
private val Coral = Color(0xFFFF7A59)
private val CoralContainer = Color(0xFFFFDBD0)
private val Ink = Color(0xFF181A26)
private val Paper = Color(0xFFF7F7FB)

private val LightColors = lightColorScheme(
    primary = Indigo700, onPrimary = Color.White,
    primaryContainer = Indigo100, onPrimaryContainer = Indigo900,
    secondary = Color(0xFF9C3E22), onSecondary = Color.White,
    secondaryContainer = CoralContainer, onSecondaryContainer = Color(0xFF3B0A00),
    tertiary = Color(0xFF00696E), onTertiary = Color.White,
    background = Paper, onBackground = Ink,
    surface = Color.White, onSurface = Ink,
    surfaceVariant = Color(0xFFE3E3EE), onSurfaceVariant = Color(0xFF474859),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF3F3F9),
    surfaceContainer = Color(0xFFEDEDF5), surfaceContainerHigh = Color(0xFFE7E7F0),
    outline = Color(0xFF777889), outlineVariant = Color(0xFFC7C7D6),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFBAC3FF), onPrimary = Color(0xFF0F1A6B),
    primaryContainer = Indigo700, onPrimaryContainer = Indigo100,
    secondary = Color(0xFFFFB59E), onSecondary = Color(0xFF5E1700),
    secondaryContainer = Color(0xFF7C2E14), onSecondaryContainer = CoralContainer,
    tertiary = Color(0xFF7DD5DB),
    background = Color(0xFF111219), onBackground = Color(0xFFE3E1EC),
    surface = Color(0xFF181922), onSurface = Color(0xFFE3E1EC),
    surfaceVariant = Color(0xFF45464F), onSurfaceVariant = Color(0xFFC6C5D0),
    surfaceContainerLow = Color(0xFF1B1C26), surfaceContainer = Color(0xFF1F202A),
    surfaceContainerHigh = Color(0xFF292A35),
    outline = Color(0xFF90909A), outlineVariant = Color(0xFF45464F),
)

/** The app's look (AppKit): top bar, bottom bar, corners and title font. */
val LOOK = com.mayank.appkit.Style.FLOATING

/** Semantic money colours: expense (out) vs income (in). */
@Immutable
data class MoneyColors(
    val expense: Color, val expenseContainer: Color,
    val income: Color, val incomeContainer: Color,
    val warning: Color, val accent: Color,
    val heroStart: Color, val heroEnd: Color,
)

private val LightMoney = MoneyColors(
    expense = Color(0xFFC62828), expenseContainer = Color(0xFFFDE7E7),
    income = Color(0xFF1B7F3B), incomeContainer = Color(0xFFDDF4E4),
    warning = Color(0xFFE08A00), accent = Coral,
    heroStart = Indigo700, heroEnd = Indigo900,
)
private val DarkMoney = MoneyColors(
    expense = Color(0xFFFF8A80), expenseContainer = Color(0xFF4A1717),
    income = Color(0xFF7FDA9B), incomeContainer = Color(0xFF14391F),
    warning = Color(0xFFFFC05C), accent = Coral,
    heroStart = Color(0xFF2A3390), heroEnd = Color(0xFF141A55),
)

val LocalMoneyColors = staticCompositionLocalOf { LightMoney }

private val Base = Typography()
private val AppTypography = Typography(
    displaySmall = Base.displaySmall.copy(fontWeight = FontWeight.Bold, fontSize = 34.sp),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp),
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleSmall = Base.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    bodyLarge = Base.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = Base.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = Base.bodySmall.copy(fontSize = 13.sp),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    labelMedium = Base.labelMedium.copy(fontSize = 13.sp),
)

/** Tabular numerals for amounts so columns line up. */
val AmountStyle = TextStyle(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PaisaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMoneyColors provides if (darkTheme) DarkMoney else LightMoney) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = com.mayank.appkit.kitTypography(AppTypography, LOOK), shapes = com.mayank.appkit.kitShapes(LOOK), content = content,
        )
    }
}
