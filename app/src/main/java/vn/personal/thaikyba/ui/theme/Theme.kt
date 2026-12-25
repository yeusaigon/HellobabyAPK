package vn.personal.thaikyba.ui.theme

import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.AppThemeMode

// Core Accent Tokens (used carefully for semantic status pills/charts)
val TealPrimary = Color(0xFF006A6A)
val TealDark = Color(0xFF004F4F)
val CoralAccent = Color(0xFFB33B59)
val SafeGreen = Color(0xFF0F9D58)
val LimitAmber = Color(0xFFD97706)
val DangerRed = Color(0xFFDC2626)
val PurpleHighlight = Color(0xFF6D28D9)
val PinkHighlight = Color(0xFFBE185D)

@Immutable
data class SemanticColors(
    val pinkContainer: Color,
    val onPinkContainer: Color,
    val blueContainer: Color,
    val onBlueContainer: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val mintContainer: Color,
    val onMintContainer: Color,
    val purpleContainer: Color,
    val onPurpleContainer: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val LightSemanticColors = SemanticColors(
    pinkContainer = Color(0xFFFFEFF4),
    onPinkContainer = Color(0xFF631032),
    blueContainer = Color(0xFFEAF4FF),
    onBlueContainer = Color(0xFF0C4A6E),
    amberContainer = Color(0xFFFFF4E5),
    onAmberContainer = Color(0xFF78350F),
    mintContainer = Color(0xFFE7F7F2),
    onMintContainer = Color(0xFF064E3B),
    purpleContainer = Color(0xFFF3E8FF),
    onPurpleContainer = Color(0xFF4C1D95),
    success = Color(0xFF0F9D58),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626)
)

private val DarkSemanticColors = SemanticColors(
    pinkContainer = Color(0xFF2B1A22),
    onPinkContainer = Color(0xFFFFB1C8),
    blueContainer = Color(0xFF17232E),
    onBlueContainer = Color(0xFF93C5FD),
    amberContainer = Color(0xFF282117),
    onAmberContainer = Color(0xFFFCD34D),
    mintContainer = Color(0xFF152621),
    onMintContainer = Color(0xFF6EE7B7),
    purpleContainer = Color(0xFF231934),
    onPurpleContainer = Color(0xFFD8B4FE),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val PregnancyLightScheme = lightColorScheme(
    primary = Color(0xFF006A6A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2F3F2),
    onPrimaryContainer = Color(0xFF002020),
    secondary = Color(0xFF4A6363),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF9C3559),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF3E0B20),
    background = Color(0xFFFAFDFB),
    onBackground = Color(0xFF171D1C),
    surface = Color(0xFFFAFDFB),
    onSurface = Color(0xFF171D1C),
    surfaceVariant = Color(0xFFE7EFED),
    onSurfaceVariant = Color(0xFF3F4947),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F8F6),
    surfaceContainer = Color(0xFFEDF4F1),
    surfaceContainerHigh = Color(0xFFE7EEEC),
    surfaceContainerHighest = Color(0xFFE1E9E7),
    outline = Color(0xFF6F7977),
    outlineVariant = Color(0xFFBEC9C7),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val PregnancyDarkScheme = darkColorScheme(
    primary = Color(0xFF80D5D4),
    onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF0A3838),
    onPrimaryContainer = Color(0xFFCCE8E7),
    secondary = Color(0xFFB0CCCB),
    onSecondary = Color(0xFF1C3534),
    secondaryContainer = Color(0xFF004F4F),
    onSecondaryContainer = Color(0xFF9CF1F0),
    tertiary = Color(0xFFFFB1C8),
    onTertiary = Color(0xFF5E1133),
    tertiaryContainer = Color(0xFF47162A),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF0E1514),
    onBackground = Color(0xFFDDE4E2),
    surface = Color(0xFF0E1514),
    onSurface = Color(0xFFDDE4E2),
    surfaceVariant = Color(0xFF1E2827),
    onSurfaceVariant = Color(0xFFBEC9C7),
    surfaceContainerLowest = Color(0xFF090F0E),
    surfaceContainerLow = Color(0xFF151D1C),
    surfaceContainer = Color(0xFF192221),
    surfaceContainerHigh = Color(0xFF222D2B),
    surfaceContainerHighest = Color(0xFF2B3634),
    outline = Color(0xFF899391),
    outlineVariant = Color(0xFF3F4947),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val PostpartumLightScheme = PregnancyLightScheme.copy(
    primary = Color(0xFFB33B59),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4EC),
    onPrimaryContainer = Color(0xFF3E0B20),
    secondary = Color(0xFF006A6A),
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF002020),
    tertiary = Color(0xFF006A6A),
    tertiaryContainer = Color(0xFFD2F3F2),
    onTertiaryContainer = Color(0xFF002020)
)

private val PostpartumDarkScheme = PregnancyDarkScheme.copy(
    primary = Color(0xFFFFB1C8),
    onPrimary = Color(0xFF5E1133),
    primaryContainer = Color(0xFF4B152A),
    onPrimaryContainer = Color(0xFFFFD8E4),
    secondary = Color(0xFF80D5D4),
    secondaryContainer = Color(0xFF004F4F),
    onSecondaryContainer = Color(0xFF9CF1F0)
)

private val HelloBabyTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.5.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontSize = 11.5.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontSize = 10.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun HelloBabyTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    isPostpartum: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isPostpartum && isDark -> PostpartumDarkScheme
        isPostpartum -> PostpartumLightScheme
        isDark -> PregnancyDarkScheme
        else -> PregnancyLightScheme
    }
    val semantic = if (isDark) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HelloBabyTypography,
            content = content
        )
    }
}

fun decodeDataUrlBitmap(dataUrl: String?): ImageBitmap? {
    if (dataUrl.isNullOrBlank()) return null
    return runCatching {
        val cleanBase64 = if (dataUrl.contains(",")) dataUrl.substringAfter(",") else dataUrl
        val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

@Composable
fun ProfileAvatarOrLogo(
    avatarBase64: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val bmp = remember(avatarBase64) { decodeDataUrlBitmap(avatarBase64) }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.hello_baby_logo),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}
