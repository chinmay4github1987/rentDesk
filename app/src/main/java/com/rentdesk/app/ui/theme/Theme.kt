package com.rentdesk.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.LocalContext

//private val DarkColorScheme = darkColorScheme(
//    primary = Purple80,
//    secondary = PurpleGrey80,
//    tertiary = Pink80
//)
//
//private val LightColorScheme = lightColorScheme(
//    primary = Purple40,
//    secondary = PurpleGrey40,
//    tertiary = Pink40
//
//    /* Other default colors to override
//    background = Color(0xFFFFFBFE),
//    surface = Color(0xFFFFFBFE),
//    onPrimary = Color.White,
//    onSecondary = Color.White,
//    onTertiary = Color.White,
//    onBackground = Color(0xFF1C1B1F),
//    onSurface = Color(0xFF1C1B1F),
//    */
//)
//
//@Composable
//fun RentDeskTheme(
//    darkTheme: Boolean = isSystemInDarkTheme(),
//    // Dynamic color is available on Android 12+
//    dynamicColor: Boolean = true,
//    content: @Composable () -> Unit
//) {
//    val colorScheme = when {
//        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
//            val context = LocalContext.current
//            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
//        }
//
//        darkTheme -> DarkColorScheme
//        else -> LightColorScheme
//    }
//
//    MaterialTheme(
//        colorScheme = colorScheme,
//        typography = Typography,
//        content = content
//    )
//}


import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Brand Colors ─────────────────────────────────────────────────────────────
val NavyPrimary     = Color(0xFF1A237E)
val NavyLight       = Color(0xFF283593)
val NavyContainer   = Color(0xFFE8EAF6)
val NavyOnContainer = Color(0xFF1A237E)

val GreenPaid       = Color(0xFF2E7D32)
val GreenPaidBg     = Color(0xFFE8F5E9)
val RedOverdue      = Color(0xFFC62828)
val RedOverdueBg    = Color(0xFFFFEBEE)
val AmberPending    = Color(0xFFE65100)
val AmberPendingBg  = Color(0xFFFFF8E1)
val BluePartial     = Color(0xFF1565C0)
val BluePapartialBg = Color(0xFFE3F2FD)

val SurfaceCard     = Color(0xFFF8F9FF)
val DividerColor    = Color(0xFFEEEEEE)
val TextHint        = Color(0xFF9E9E9E)
val TextSecondary   = Color(0xFF616161)

// ── Typography ────────────────────────────────────────────────────────────────
val RentDeskTypography = Typography(
    headlineLarge  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    headlineSmall  = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleLarge     = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleMedium    = TextStyle(fontWeight = FontWeight.Medium,  fontSize = 14.sp),
    bodyLarge      = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium     = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall      = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 12.sp),
    labelSmall     = TextStyle(fontWeight = FontWeight.Medium,  fontSize = 11.sp, letterSpacing = 0.5.sp),
)

// ── Color Scheme ──────────────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary          = NavyPrimary,
    onPrimary        = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyOnContainer,
    secondary        = Color(0xFF3949AB),
    background       = Color(0xFFF5F6FA),
    surface          = Color.White,
    surfaceVariant   = SurfaceCard,
    onBackground     = Color(0xFF1A1A2E),
    onSurface        = Color(0xFF1A1A2E),
    outline          = DividerColor,
    error            = RedOverdue,
)

@Composable
fun RentDeskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = RentDeskTypography,
        content     = content
    )
}