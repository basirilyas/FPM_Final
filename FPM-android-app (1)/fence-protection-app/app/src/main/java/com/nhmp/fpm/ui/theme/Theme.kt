package com.nhmp.fpm.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// NHMP-inspired identity palette: motorway green, sector navy, alert amber.
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B6B47),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC9F2DC),
    onPrimaryContainer = Color(0xFF002113),
    secondary = Color(0xFF2C526D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE5F8),
    onSecondaryContainer = Color(0xFF041F2F),
    tertiary = Color(0xFF7E5700),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEAC),
    onTertiaryContainer = Color(0xFF281900),
    surface = Color(0xFFF6FBF7),
    background = Color(0xFFF6FBF7)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FE0B2),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF045235),
    onPrimaryContainer = Color(0xFFC9F2DC),
    secondary = Color(0xFFA8CCE4),
    onSecondary = Color(0xFF0A3347),
    secondaryContainer = Color(0xFF24485E),
    onSecondaryContainer = Color(0xFFCCE5F8),
    tertiary = Color(0xFFF5BC57),
    onTertiary = Color(0xFF432C00),
    tertiaryContainer = Color(0xFF603F00),
    onTertiaryContainer = Color(0xFFFFDEAC)
)

// Material 3 Expressive direction: bolder display weights for stats & headers.
private val FpmTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 42.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp)
)

// Expressive: generous corner radii.
private val FpmShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun FpmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Material You on Android 12+
    content: @Composable () -> Unit
) {
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = scheme, typography = FpmTypography, shapes = FpmShapes, content = content)
}
