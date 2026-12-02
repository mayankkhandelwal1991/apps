package com.mayank.udhaaros.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Brand: deep emerald (trust, money) with a saffron accent.
private val Emerald900 = Color(0xFF0B3D33)
private val Emerald700 = Color(0xFF0F5C4C)
private val Emerald600 = Color(0xFF137260)
private val Emerald100 = Color(0xFFCDEDE3)
private val Emerald50 = Color(0xFFEAF7F2)
private val Saffron = Color(0xFFF29A2E)
private val SaffronContainer = Color(0xFFFFE2BF)
private val Ink = Color(0xFF14201D)
private val Paper = Color(0xFFF7F9F8)

private val LightColors = lightColorScheme(
    primary = Emerald700,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = Color(0xFF8A4F00),
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = Color(0xFF2C1600),
    tertiary = Color(0xFF3B5BA9),
    onTertiary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE3EAE7),
    onSurfaceVariant = Color(0xFF45524E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F7F6),
    surfaceContainer = Color(0xFFEEF3F1),
    surfaceContainerHigh = Color(0xFFE8EEEC),
    outline = Color(0xFF75827E),
    outlineVariant = Color(0xFFC5CFCB),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD8BF),
    onPrimary = Color(0xFF00382D),
    primaryContainer = Emerald700,
    onPrimaryContainer = Emerald100,
    secondary = Color(0xFFFFB866),
    onSecondary = Color(0xFF4A2800),
    secondaryContainer = Color(0xFF6A3C00),
    onSecondaryContainer = SaffronContainer,
    tertiary = Color(0xFFB1C5FF),
    background = Color(0xFF0E1513),
    onBackground = Color(0xFFDDE4E1),
    surface = Color(0xFF141C1A),
    onSurface = Color(0xFFDDE4E1),
    surfaceVariant = Color(0xFF3F4946),
    onSurfaceVariant = Color(0xFFBFC9C5),
    surfaceContainerLow = Color(0xFF172020),
    surfaceContainer = Color(0xFF1B2422),
    surfaceContainerHigh = Color(0xFF252F2C),
    outline = Color(0xFF89938F),
    outlineVariant = Color(0xFF3F4946),
)

/** Semantic ledger colours: credit (customer owes) vs payment (money in). */
@Immutable
data class LedgerColors(
    val credit: Color,
    val creditContainer: Color,
    val payment: Color,
    val paymentContainer: Color,
    val accent: Color,
    val heroStart: Color,
    val heroEnd: Color,
)

private val LightLedger = LedgerColors(
    credit = Color(0xFFC0392B), creditContainer = Color(0xFFFDE7E4),
    payment = Color(0xFF1E8449), paymentContainer = Color(0xFFDFF5E7),
    accent = Saffron, heroStart = Emerald700, heroEnd = Emerald900,
)
private val DarkLedger = LedgerColors(
    credit = Color(0xFFFF8A7D), creditContainer = Color(0xFF4A1B16),
    payment = Color(0xFF7BDC9E), paymentContainer = Color(0xFF143A24),
    accent = Saffron, heroStart = Color(0xFF125847), heroEnd = Color(0xFF082C24),
)

val LocalLedgerColors = staticCompositionLocalOf { LightLedger }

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
val AmountStyle = TextStyle(fontFamily = FontFamily.Default, fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun UdhaarTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val ledger = if (darkTheme) DarkLedger else LightLedger
    androidx.compose.runtime.CompositionLocalProvider(LocalLedgerColors provides ledger) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
