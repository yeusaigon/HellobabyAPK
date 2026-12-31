package vn.personal.thaikyba.ui.theme

import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import android.util.LruCache
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.AppThemeMode

enum class ScreenWidthTier {
    COMPACT_PHONE, // < 360dp
    PHONE,         // 360dp .. 599dp
    TABLET,        // 600dp .. 839dp
    LARGE_TABLET   // >= 840dp
}

fun computeScreenWidthTier(widthDp: Dp): ScreenWidthTier = when {
    widthDp < 360.dp -> ScreenWidthTier.COMPACT_PHONE
    widthDp < 600.dp -> ScreenWidthTier.PHONE
    widthDp < 840.dp -> ScreenWidthTier.TABLET
    else -> ScreenWidthTier.LARGE_TABLET
}

// Unified rounded cheerful typeface across the entire app
val HelloBabyFontFamily = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold)
)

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
    val cloudDecoColor: Color,
    val starDecoColor: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val LightPregnancySemanticColors = SemanticColors(
    pinkContainer = Color(0xFFFFEAF2),
    onPinkContainer = Color(0xFF831843),
    blueContainer = Color(0xFFE5F4FF),
    onBlueContainer = Color(0xFF0C4A6E),
    amberContainer = Color(0xFFFFF4DA),
    onAmberContainer = Color(0xFF78450B),
    mintContainer = Color(0xFFDFFAF3),
    onMintContainer = Color(0xFF07564B),
    purpleContainer = Color(0xFFF1ECFF),
    onPurpleContainer = Color(0xFF4C2889),
    goldAccent = Color(0xFFF59E0B),
    hairlineBorder = Color(0xFFD9EEE9),
    heroStart = Color(0xFFD9F7F0),
    heroEnd = Color(0xFFFFF3D8),
    heroBorder = Color(0xFFBBEBE0),
    cloudDecoColor = Color(0xFFFFFFFF).copy(alpha = 0.62f),
    starDecoColor = Color(0xFFFFB347).copy(alpha = 0.55f),
    success = Color(0xFF109858),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626)
)

private val LightPostpartumSemanticColors = LightPregnancySemanticColors.copy(
    hairlineBorder = Color(0xFFF5DCE6),
    heroStart = Color(0xFFFFE2ED),
    heroEnd = Color(0xFFFFF3DA),
    heroBorder = Color(0xFFFAC6DA),
    starDecoColor = Color(0xFFFF7AA2).copy(alpha = 0.45f)
)

private val DarkPregnancySemanticColors = SemanticColors(
    pinkContainer = Color(0xFF311E33),
    onPinkContainer = Color(0xFFFFB4D0),
    blueContainer = Color(0xFF1B2840),
    onBlueContainer = Color(0xFF93D1FF),
    amberContainer = Color(0xFF32271D),
    onAmberContainer = Color(0xFFFFD166),
    mintContainer = Color(0xFF183431),
    onMintContainer = Color(0xFF6CE5D4),
    purpleContainer = Color(0xFF282040),
    onPurpleContainer = Color(0xFFD6BFFA),
    goldAccent = Color(0xFFFFD166),
    hairlineBorder = Color(0xFF342D4A),
    heroStart = Color(0xFF193536),
    heroEnd = Color(0xFF292138),
    heroBorder = Color(0xFF2B5250),
    cloudDecoColor = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    starDecoColor = Color(0xFFFFD166).copy(alpha = 0.35f),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

private val DarkPostpartumSemanticColors = DarkPregnancySemanticColors.copy(
    heroStart = Color(0xFF351F3A),
    heroEnd = Color(0xFF28202D),
    heroBorder = Color(0xFF5A3155),
    starDecoColor = Color(0xFFFF94B5).copy(alpha = 0.35f)
)

val LocalSemanticColors = staticCompositionLocalOf { LightPregnancySemanticColors }

private val PregnancyLightScheme = lightColorScheme(
    primary = Color(0xFF0E8C7D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F7F0),
    onPrimaryContainer = Color(0xFF063A33),
    secondary = Color(0xFFD93B6E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5EE),
    onSecondaryContainer = Color(0xFF5B102A),
    tertiary = Color(0xFFE08214),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF2D6),
    onTertiaryContainer = Color(0xFF512D00),
    background = Color(0xFFF7FCFB),
    onBackground = Color(0xFF222933),
    surface = Color(0xFFF7FCFB),
    onSurface = Color(0xFF222933),
    surfaceVariant = Color(0xFFE3F4F0),
    onSurfaceVariant = Color(0xFF526664),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDF9F6),
    surfaceContainer = Color(0xFFE4F4F0),
    surfaceContainerHigh = Color(0xFFD9EDE8),
    surfaceContainerHighest = Color(0xFFCEE6E0),
    outline = Color(0xFF79928E),
    outlineVariant = Color(0xFFD4EAE4),
    error = Color(0xFFCF2A2A),
    errorContainer = Color(0xFFFFE3E3),
    onErrorContainer = Color(0xFF5F0A0A)
)

private val PregnancyDarkScheme = darkColorScheme(
    primary = Color(0xFF6CE5D4),
    onPrimary = Color(0xFF003832),
    primaryContainer = Color(0xFF173A38),
    onPrimaryContainer = Color(0xFFD2FBF3),
    secondary = Color(0xFFFF94B5),
    onSecondary = Color(0xFF5C112E),
    secondaryContainer = Color(0xFF3E1E32),
    onSecondaryContainer = Color(0xFFFFDBE6),
    tertiary = Color(0xFFFFD166),
    onTertiary = Color(0xFF472C00),
    tertiaryContainer = Color(0xFF3A2B18),
    onTertiaryContainer = Color(0xFFFFE7AD),
    background = Color(0xFF14111D),
    onBackground = Color(0xFFF5F0FF),
    surface = Color(0xFF14111D),
    onSurface = Color(0xFFF5F0FF),
    surfaceVariant = Color(0xFF251F35),
    onSurfaceVariant = Color(0xFFB9ACD1),
    surfaceContainerLowest = Color(0xFF1B1728),
    surfaceContainerLow = Color(0xFF211C31),
    surfaceContainer = Color(0xFF29223B),
    surfaceContainerHigh = Color(0xFF322A47),
    surfaceContainerHighest = Color(0xFF3B3252),
    outline = Color(0xFF8C7FA6),
    outlineVariant = Color(0xFF38304F),
    error = Color(0xFFFF9A9A),
    errorContainer = Color(0xFF521922),
    onErrorContainer = Color(0xFFFFDADA)
)

private val PostpartumLightScheme = PregnancyLightScheme.copy(
    primary = Color(0xFFD93B6E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2EC),
    onPrimaryContainer = Color(0xFF5B102A),
    secondary = Color(0xFF0E8C7D),
    secondaryContainer = Color(0xFFD9F7F0),
    onSecondaryContainer = Color(0xFF063A33),
    tertiary = Color(0xFFE08214),
    tertiaryContainer = Color(0xFFFFF2D6),
    onTertiaryContainer = Color(0xFF512D00),
    background = Color(0xFFFFF9FB),
    onBackground = Color(0xFF2B2233),
    surface = Color(0xFFFFF9FB),
    onSurface = Color(0xFF2B2233),
    surfaceVariant = Color(0xFFFBEAF0),
    onSurfaceVariant = Color(0xFF705D76),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1F6),
    surfaceContainer = Color(0xFFFCE6EE),
    surfaceContainerHigh = Color(0xFFF7DBE5),
    surfaceContainerHighest = Color(0xFFF1D0DC),
    outline = Color(0xFF967D9B),
    outlineVariant = Color(0xFFF2D9E3)
)

private val PostpartumDarkScheme = PregnancyDarkScheme.copy(
    primary = Color(0xFFFF8EB2),
    onPrimary = Color(0xFF5E102C),
    primaryContainer = Color(0xFF421E3A),
    onPrimaryContainer = Color(0xFFFFDCE8),
    secondary = Color(0xFF6CE5D4),
    secondaryContainer = Color(0xFF173A38),
    onSecondaryContainer = Color(0xFFD2FBF3),
    tertiary = Color(0xFFFFD166),
    tertiaryContainer = Color(0xFF3A2B18),
    onTertiaryContainer = Color(0xFFFFE7AD)
)

private val HelloBabyTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 23.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    titleSmall = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    ),
    bodySmall = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = HelloBabyFontFamily,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Bold,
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

@Composable
fun rainbowAvatarRingBrush(): Brush {
    return Brush.sweepGradient(
        colors = listOf(
            Color(0xFFFF5C8D),
            Color(0xFFFFB347),
            Color(0xFF4AD4C1),
            Color(0xFF9B7EDE),
            Color(0xFFFF5C8D)
        )
    )
}

@Composable
fun CandyCloudBackdrop(modifier: Modifier = Modifier) {
    val semantic = LocalSemanticColors.current
    Canvas(modifier = modifier) {
        // Fluffy cloud circles top-right
        val cloudColor = semantic.cloudDecoColor
        drawCircle(
            color = cloudColor,
            radius = size.height * 0.28f,
            center = Offset(size.width * 0.88f, size.height * 0.14f)
        )
        drawCircle(
            color = cloudColor,
            radius = size.height * 0.20f,
            center = Offset(size.width * 0.77f, size.height * 0.19f)
        )
        drawCircle(
            color = cloudColor,
            radius = size.height * 0.16f,
            center = Offset(size.width * 0.96f, size.height * 0.28f)
        )

        // Cute 4-point sparkle stars
        fun drawSparkle(cx: Float, cy: Float, r: Float) {
            val p = Path().apply {
                moveTo(cx, cy - r)
                quadraticTo(cx, cy, cx + r, cy)
                quadraticTo(cx, cy, cx, cy + r)
                quadraticTo(cx, cy, cx - r, cy)
                quadraticTo(cx, cy, cx, cy - r)
                close()
            }
            drawPath(p, color = semantic.starDecoColor)
        }
        drawSparkle(size.width * 0.70f, size.height * 0.18f, 10.dp.toPx())
        drawSparkle(size.width * 0.92f, size.height * 0.44f, 7.dp.toPx())
    }
}

fun Modifier.bouncyClick(pressedScale: Float = 0.95f, onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "BouncyScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

private object DataUrlBitmapCache {
    // 8 MB cache with O(1) key sampling (Gallery thumbnails/full images use GalleryImageCache).
    private const val MAX_CACHE_KB = 8 * 1024
    val cache = object : LruCache<String, ImageBitmap>(MAX_CACHE_KB) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width * value.height * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    fun cacheKey(dataUrl: String): String {
        val len = dataUrl.length
        if (len <= 64) return "${len}_$dataUrl"
        val mid = len / 2
        return "${len}_${dataUrl.substring(20.coerceAtMost(len), 44.coerceAtMost(len))}_${dataUrl.substring(mid, (mid + 12).coerceAtMost(len))}_${dataUrl.takeLast(12)}"
    }
}

fun decodeDataUrlBitmap(dataUrl: String?): ImageBitmap? {
    if (dataUrl.isNullOrBlank()) return null
    val key = DataUrlBitmapCache.cacheKey(dataUrl)
    DataUrlBitmapCache.cache.get(key)?.let { return it }
    return runCatching {
        val cleanBase64 = if (dataUrl.contains(",")) dataUrl.substringAfter(",") else dataUrl
        val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()?.also { bmp ->
            DataUrlBitmapCache.cache.put(key, bmp)
        }
    }.getOrNull()
}

@Composable
fun ProfileAvatarOrLogo(
    avatarBase64: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    ringBorder: BorderStroke? = null,
    rainbowRing: Boolean = false
) {
    val bmp = remember(avatarBase64) { decodeDataUrlBitmap(avatarBase64) }
    val bgBrush = rainbowAvatarRingBrush()
    val finalModifier = when {
        rainbowRing -> modifier
            .border(BorderStroke(3.dp, bgBrush), CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
        ringBorder != null -> modifier.border(ringBorder, CircleShape).clip(CircleShape)
        else -> modifier.clip(CircleShape)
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
