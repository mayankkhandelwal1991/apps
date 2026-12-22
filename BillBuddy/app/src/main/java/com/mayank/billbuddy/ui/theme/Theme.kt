package com.mayank.billbuddy.ui.theme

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

// Brand: deep teal (calm, reliable) with an amber "reminder" accent.
private val Teal900 = Color(0xFF00352F)
private val Teal700 = Color(0xFF00695C)
private val Teal100 = Color(0xFFC8EDE6)
private val Amber = Color(0xFFFFB300)
private val AmberContainer = Color(0xFFFFE8B5)
private val Ink = Color(0xFF14201E)
private val Paper = Color(0xFFF5F8F7)

private val LightColors = lightColorScheme(
    primary = Teal700, onPrimary = Color.White,
    primaryContainer = Teal100, onPrimaryContainer = Teal900,
    secondary = Color(0xFF7A5900), onSecondary = Color.White,
    secondaryContainer = AmberContainer, onSecondaryContainer = Color(0xFF261A00),
    tertiary = Color(0xFF3D5A80), onTertiary = Color.White,
    background = Paper, onBackground = Ink,
    surface = Color.White, onSurface = Ink,
    surfaceVariant = Color(0xFFDDE5E2), onSurfaceVariant = Color(0xFF3F4946),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFEFF4F2),
    surfaceContainer = Color(0xFFE9EFED), surfaceContainerHigh = Color(0xFFE3EAE7),
    outline = Color(0xFF6F7976), outlineVariant = Color(0xFFBEC9C5),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF84D6C7), onPrimary = Color(0xFF003731),
    primaryContainer = Teal700, onPrimaryContainer = Teal100,
    secondary = Color(0xFFFFCA5C), onSecondary = Color(0xFF402D00),
    secondaryContainer = Color(0xFF5C4300), onSecondaryContainer = AmberContainer,
    tertiary = Color(0xFFA9C7FF),
    background = Color(0xFF0F1514), onBackground = Color(0xFFDEE4E1),
    surface = Color(0xFF161D1B), onSurface = Color(0xFFDEE4E1),
    surfaceVariant = Color(0xFF3F4946), onSurfaceVariant = Color(0xFFBEC9C5),
    surfaceContainerLow = Color(0xFF171D1C), surfaceContainer = Color(0xFF1B2120),
    surfaceContainerHigh = Color(0xFF252B2A),
    outline = Color(0xFF899390), outlineVariant = Color(0xFF3F4946),
)

/** Semantic colours: expense = overdue / money out (red), income = paid (green), warning = due soon (amber). */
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
    warning = Color(0xFFE08A00), accent = Amber,
    heroStart = Teal700, heroEnd = Teal900,
)
private val DarkMoney = MoneyColors(
    expense = Color(0xFFFF8A80), expenseContainer = Color(0xFF4A1717),
    income = Color(0xFF7FDA9B), incomeContainer = Color(0xFF14391F),
    warning = Color(0xFFFFC05C), accent = Amber,
    heroStart = Color(0xFF00574C), heroEnd = Color(0xFF002A25),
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

/** The app's look (AppKit): top bar, bottom bar, corners and title font. */
val LOOK = com.mayank.appkit.Style.CLASSIC

@Composable
fun BillTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMoneyColors provides if (darkTheme) DarkMoney else LightMoney) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = com.mayank.appkit.kitTypography(AppTypography, LOOK), shapes = com.mayank.appkit.kitShapes(LOOK), content = content,
        )
    }
}
