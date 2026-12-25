package vn.personal.thaikyba.ui.theme

import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.AppThemeMode

// Core Brand Signature Accents — Warm Ivory & Rose-Jade Atelier
val JadePrimary = Color(0xFF0D6B63)
val RosePrimary = Color(0xFFB8385E)
val HoneyGold = Color(0xFFB6722E)
val SafeGreen = Color(0xFF0E8A50)
val LimitAmber = Color(0xFFC97512)
val DangerRed = Color(0xFFCE2C2C)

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
    val goldAccent: Color,
    val hairlineBorder: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroBorder: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val LightPregnancySemanticColors = SemanticColors(
    pinkContainer = Color(0xFFFDF0F4),
    onPinkContainer = Color(0xFF6B1836),
    blueContainer = Color(0xFFECF4FA),
    onBlueContainer = Color(0xFF0F4C6E),
    amberContainer = Color(0xFFFCF2E4),
    onAmberContainer = Color(0xFF704210),
    mintContainer = Color(0xFFE9F5F0),
    onMintContainer = Color(0xFF094E3B),
    purpleContainer = Color(0xFFF3EEFA),
    onPurpleContainer = Color(0xFF4B2182),
    goldAccent = Color(0xFFC27C35),
    hairlineBorder = Color(0xFFE5DACD),
    heroStart = Color(0xFFE6F3EE),
    heroEnd = Color(0xFFFAF1E7),
    heroBorder = Color(0xFFBCDCD2),
    success = Color(0xFF0E8A50),
    warning = Color(0xFFC97512),
    danger = Color(0xFFCE2C2C)
)

private val LightPostpartumSemanticColors = LightPregnancySemanticColors.copy(
    heroStart = Color(0xFFFDEBF0),
    heroEnd = Color(0xFFFCF2E6),
    heroBorder = Color(0xFFF1C6D4)
)

private val DarkPregnancySemanticColors = SemanticColors(
    pinkContainer = Color(0xFF2B1A22),
    onPinkContainer = Color(0xFFFFB4CB),
    blueContainer = Color(0xFF17232D),
    onBlueContainer = Color(0xFF9BD0FD),
    amberContainer = Color(0xFF2A2117),
    onAmberContainer = Color(0xFFF5C97B),
    mintContainer = Color(0xFF152620),
    onMintContainer = Color(0xFF7AE5BA),
    purpleContainer = Color(0xFF231A31),
    onPurpleContainer = Color(0xFFD6BAFA),
    goldAccent = Color(0xFFE5A960),
    hairlineBorder = Color(0xFF383033),
    heroStart = Color(0xFF142A27),
    heroEnd = Color(0xFF251D1C),
    heroBorder = Color(0xFF2C4D48),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

private val DarkPostpartumSemanticColors = DarkPregnancySemanticColors.copy(
    heroStart = Color(0xFF311723),
    heroEnd = Color(0xFF261D19),
    heroBorder = Color(0xFF5A2A3E)
)

val LocalSemanticColors = staticCompositionLocalOf { LightPregnancySemanticColors }

private val PregnancyLightScheme = lightColorScheme(
    primary = Color(0xFF0D6B63),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F1EC),
    onPrimaryContainer = Color(0xFF062925),
    secondary = Color(0xFF55625F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EFEA),
    onSecondaryContainer = Color(0xFF182623),
    tertiary = Color(0xFFB8385E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDEBF0),
    onTertiaryContainer = Color(0xFF470C20),
    background = Color(0xFFFBF8F3),
    onBackground = Color(0xFF1F1B18),
    surface = Color(0xFFFBF8F3),
    onSurface = Color(0xFF1F1B18),
    surfaceVariant = Color(0xFFEDE4D8),
    onSurfaceVariant = Color(0xFF564D46),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6EFE6),
    surfaceContainer = Color(0xFFF0E7DC),
    surfaceContainerHigh = Color(0xFFEAE0D3),
    surfaceContainerHighest = Color(0xFFE2D6C7),
    outline = Color(0xFF83786E),
    outlineVariant = Color(0xFFDCD0C2),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val PregnancyDarkScheme = darkColorScheme(
    primary = Color(0xFF7AD6CB),
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF133834),
    onPrimaryContainer = Color(0xFFD2F3EC),
    secondary = Color(0xFFBEC8C4),
    onSecondary = Color(0xFF24312E),
    secondaryContainer = Color(0xFF21312E),
    onSecondaryContainer = Color(0xFFD8E6E1),
    tertiary = Color(0xFFFFB2C8),
    onTertiary = Color(0xFF5D112C),
    tertiaryContainer = Color(0xFF461728),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF100E10),
    onBackground = Color(0xFFEDE5DF),
    surface = Color(0xFF100E10),
    onSurface = Color(0xFFEDE5DF),
    surfaceVariant = Color(0xFF262023),
    onSurfaceVariant = Color(0xFFC5BAB3),
    surfaceContainerLowest = Color(0xFF0A080A),
    surfaceContainerLow = Color(0xFF181517),
    surfaceContainer = Color(0xFF201C1E),
    surfaceContainerHigh = Color(0xFF282326),
    surfaceContainerHighest = Color(0xFF322C2F),
    outline = Color(0xFF8F847D),
    outlineVariant = Color(0xFF3E3538),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val PostpartumLightScheme = PregnancyLightScheme.copy(
    primary = Color(0xFFB8385E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDEBF0),
    onPrimaryContainer = Color(0xFF470C20),
    secondary = Color(0xFF0D6B63),
    secondaryContainer = Color(0xFFE0F1EC),
    onSecondaryContainer = Color(0xFF062925),
    tertiary = Color(0xFFB6722E),
    tertiaryContainer = Color(0xFFFCF0DF),
    onTertiaryContainer = Color(0xFF3F2305)
)

private val PostpartumDarkScheme = PregnancyDarkScheme.copy(
    primary = Color(0xFFFFB2C8),
    onPrimary = Color(0xFF5D112C),
    primaryContainer = Color(0xFF4B162B),
    onPrimaryContainer = Color(0xFFFFD8E4),
    secondary = Color(0xFF7AD6CB),
    secondaryContainer = Color(0xFF133834),
    onSecondaryContainer = Color(0xFFD2F3EC),
    tertiary = Color(0xFFF5C97B),
    tertiaryContainer = Color(0xFF382714),
    onTertiaryContainer = Color(0xFFFFE5B8)
)

private val HelloBabyTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Normal,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        fontFeatureSettings = "tnum"
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Normal,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum"
    )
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
    val semantic = when {
        isPostpartum && isDark -> DarkPostpartumSemanticColors
        isPostpartum -> LightPostpartumSemanticColors
        isDark -> DarkPregnancySemanticColors
        else -> LightPregnancySemanticColors
    }

    CompositionLocalProvider(LocalSemanticColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HelloBabyTypography,
            content = content
        )
    }
}

@Composable
fun luminousHeroBrush(): Brush {
    val semantic = LocalSemanticColors.current
    return Brush.linearGradient(colors = listOf(semantic.heroStart, semantic.heroEnd))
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
    contentDescription: String? = null,
    ringBorder: BorderStroke? = null
) {
    val bmp = remember(avatarBase64) { decodeDataUrlBitmap(avatarBase64) }
    val finalModifier = if (ringBorder != null) {
        modifier.border(ringBorder, CircleShape).clip(CircleShape)
    } else {
        modifier.clip(CircleShape)
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            modifier = finalModifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.hello_baby_logo),
            contentDescription = contentDescription,
            modifier = finalModifier,
            contentScale = ContentScale.Crop
        )
    }
}
