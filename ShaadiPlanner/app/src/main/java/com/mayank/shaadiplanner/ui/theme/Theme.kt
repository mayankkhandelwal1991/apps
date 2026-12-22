package com.mayank.shaadiplanner.ui.theme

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
import com.mayank.shaadiplanner.Brand

private val Primary = Color(Brand.PRIMARY)
private val PrimaryDark = Color(Brand.PRIMARY_DARK)
private val Container = Color(Brand.PRIMARY_CONTAINER)
private val Accent = Color(Brand.ACCENT)

private val LightColors = lightColorScheme(
    primary = Primary, onPrimary = Color.White,
    primaryContainer = Container, onPrimaryContainer = PrimaryDark,
    secondary = Color(0xFF6B5D00), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE9B8), onSecondaryContainer = Color(0xFF231B00),
    tertiary = Color(0xFF7A4E9C), onTertiary = Color.White,
    background = Color(0xFFF6F7FA), onBackground = Color(0xFF181B20),
    surface = Color.White, onSurface = Color(0xFF181B20),
    surfaceVariant = Color(0xFFE1E3EA), onSurfaceVariant = Color(0xFF44474F),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF1F2F6),
    surfaceContainer = Color(0xFFEBEDF2), surfaceContainerHigh = Color(0xFFE5E7EE),
    outline = Color(0xFF757780), outlineVariant = Color(0xFFC5C6D0),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(Brand.DARK_PRIMARY), onPrimary = PrimaryDark,
    primaryContainer = Primary, onPrimaryContainer = Container,
    secondary = Color(0xFFFFD866), onSecondary = Color(0xFF3A3000),
    secondaryContainer = Color(0xFF524600), onSecondaryContainer = Color(0xFFFFE9B8),
    tertiary = Color(0xFFDDB8FF),
    background = Color(0xFF111318), onBackground = Color(0xFFE2E2E9),
    surface = Color(0xFF171A1F), onSurface = Color(0xFFE2E2E9),
    surfaceVariant = Color(0xFF44474F), onSurfaceVariant = Color(0xFFC5C6D0),
    surfaceContainerLow = Color(0xFF191C21), surfaceContainer = Color(0xFF1D2025),
    surfaceContainerHigh = Color(0xFF272A30),
    outline = Color(0xFF8F9099), outlineVariant = Color(0xFF44474F),
)

/** Semantic colours: expense = overdue / money out (red), income = paid / done (green), warning = due soon. */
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
    warning = Color(0xFFD97A00), accent = Accent,
    heroStart = Primary, heroEnd = PrimaryDark,
)
private val DarkMoney = MoneyColors(
    expense = Color(0xFFFF8A80), expenseContainer = Color(0xFF4A1717),
    income = Color(0xFF7FDA9B), incomeContainer = Color(0xFF14391F),
    warning = Color(0xFFFFC05C), accent = Accent,
    heroStart = Primary, heroEnd = PrimaryDark,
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
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMoneyColors provides if (darkTheme) DarkMoney else LightMoney) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = com.mayank.appkit.kitTypography(AppTypography, Brand.STYLE), shapes = com.mayank.appkit.kitShapes(Brand.STYLE), content = content,
        )
    }
}
