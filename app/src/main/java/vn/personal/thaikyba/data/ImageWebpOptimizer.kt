package vn.personal.thaikyba.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.Locale
import kotlin.math.roundToInt

data class WebpConversionResult(
    val dataUrl: String,
    val webpBytes: Int,
    val originalBytes: Int,
    val width: Int,
    val height: Int,
    val qualityUsed: Int
)

data class AdaptiveStep(
    val maxDim: Int,
    val quality: Int
)

object ImageWebpOptimizer {
    const val WEBP_DATA_URL_PREFIX = "data:image/webp;base64,"
    const val MAX_PHOTO_DIM = 1440
    const val MAX_DRIVE_PHOTO_DIM = 2048
    const val DRIVE_WEBP_QUALITY = 92
    const val MAX_DRIVE_BINARY_BYTES = 900_000
    const val AVATAR_SIZE_PX = 400
    const val TARGET_QUALITY = 90

    // Base64 expands binary size by ~4/3. Keeping binary <= 220 KB keeps the stored Firestore
    // Data URL strictly <= 300 KB (220_000 * 4 / 3 + prefix ≈ 293_359 <= 300_000 bytes).
    const val MAX_PHOTO_BINARY_BYTES = 220_000
    const val MAX_PHOTO_DATA_URL_BYTES = 300 * 1024

    // Two avatars live inside users/{uid}/settings/profile; keeping each <= 80 KB keeps profile tiny.
    const val MAX_AVATAR_BINARY_BYTES = 80_000
    const val MAX_AVATAR_DATA_URL_BYTES = 110 * 1024

    fun isWebpDataUrl(dataUrl: String?): Boolean {
        if (dataUrl.isNullOrBlank()) return false
        return dataUrl.trimStart().lowercase(Locale.US).startsWith(WEBP_DATA_URL_PREFIX)
    }

    fun isConvertibleLegacyDataUrl(dataUrl: String?): Boolean {
        if (dataUrl.isNullOrBlank()) return false
        val trimmed = dataUrl.trimStart()
        val lower = trimmed.lowercase(Locale.US)
        return lower.startsWith("data:image/") &&
            !lower.startsWith(WEBP_DATA_URL_PREFIX) &&
            !lower.startsWith("data:image/svg") &&
            trimmed.contains("base64,")
    }

    fun extractDataUrlMime(dataUrl: String?): String {
        if (dataUrl.isNullOrBlank()) return ""
        val trimmed = dataUrl.trimStart()
        if (!trimmed.startsWith("data:", ignoreCase = true)) return ""
        val semicolon = trimmed.indexOf(';')
        val comma = trimmed.indexOf(',')
        val end = when {
            semicolon in 5 until comma -> semicolon
            comma > 5 -> comma
            else -> return ""
        }
        return trimmed.substring(5, end).lowercase(Locale.US)
    }

    fun extractImageFormatLabel(dataUrl: String?): String {
        return when (extractDataUrlMime(dataUrl)) {
            "image/webp" -> "WebP"
            "image/jpeg", "image/jpg" -> "JPEG"
            "image/png" -> "PNG"
            "image/heic", "image/heif" -> "HEIC"
            "" -> "Không rõ"
            else -> extractDataUrlMime(dataUrl).substringAfter("/").uppercase(Locale.US)
        }
    }

    fun decodeRawDataUrlBytes(dataUrl: String?): ByteArray? {
        if (dataUrl.isNullOrBlank()) return null
        val clean = if (dataUrl.contains(",")) dataUrl.substringAfter(",") else dataUrl
        if (clean.isBlank()) return null
        return runCatching {
            Base64.getMimeDecoder().decode(clean.trim())
        }.getOrNull()
    }

    fun estimateBinaryBytes(dataUrl: String?): Int {
        return decodeRawDataUrlBytes(dataUrl)?.size ?: 0
    }

    fun formatReadableSize(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L -> "${((safe + 512L) / 1024L)} KB"
            else -> "$safe B"
        }
    }

    fun buildPhotoCompressionSchedule(initialMaxDim: Int = MAX_PHOTO_DIM): List<AdaptiveStep> {
        val cappedStart = initialMaxDim.coerceIn(480, MAX_PHOTO_DIM)
        val dims = listOf(cappedStart, 1280, 1080)
            .map { it.coerceAtMost(cappedStart) }
            .distinct()
        return buildList {
            // Prioritize quality 90% at target resolution first
            add(AdaptiveStep(dims.first(), TARGET_QUALITY))
            add(AdaptiveStep(dims.first(), 85))
            add(AdaptiveStep(dims.first(), 80))
            add(AdaptiveStep(dims.first(), 75))
            dims.drop(1).forEach { dim ->
                add(AdaptiveStep(dim, 85))
                add(AdaptiveStep(dim, 78))
                add(AdaptiveStep(dim, 70))
            }
        }
    }

    fun buildAvatarCompressionSchedule(targetSize: Int = AVATAR_SIZE_PX): List<AdaptiveStep> {
        val side = targetSize.coerceIn(160, AVATAR_SIZE_PX)
        return listOf(
            AdaptiveStep(side, TARGET_QUALITY),
            AdaptiveStep(side, 85),
            AdaptiveStep(side, 80),
            AdaptiveStep(side, 72)
        )
    }

    fun compressUriToPhotoWebp(resolver: ContentResolver, uri: Uri): WebpConversionResult? {
        return runCatching {
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            if (rawBytes.isEmpty()) return null
            val orientation = readExifOrientation(rawBytes)
            val decoded = decodeSampledBitmap(rawBytes, maxDimTarget = MAX_PHOTO_DIM * 2) ?: return null
            val oriented = applyExifOrientation(decoded, orientation)
            compressBitmapToPhotoWebp(oriented, originalByteCount = rawBytes.size)
        }.getOrNull()
    }

    /**
     * Nén ảnh WebP độ phân giải cao (tối đa 2048 px, quality 92%, ≤ 900 KB) để lưu vào Google Drive `appDataFolder`,
     * trong khi bản Firestore WebP ≤ 300 KB vẫn được giữ song song làm mặc định / dự phòng.
     */
    fun compressUriToDriveWebpBytes(resolver: ContentResolver, uri: Uri): ByteArray? {
        return runCatching {
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            if (rawBytes.isEmpty()) return null
            val orientation = readExifOrientation(rawBytes)
            val decoded = decodeSampledBitmap(rawBytes, maxDimTarget = MAX_DRIVE_PHOTO_DIM * 2) ?: return null
            val oriented = applyExifOrientation(decoded, orientation)
            compressBitmapToDriveWebpBytes(oriented)
        }.getOrNull()
    }

    fun dataUrlToDriveWebpBytes(dataUrl: String): ByteArray? {
        val rawBytes = decodeRawDataUrlBytes(dataUrl) ?: return null
        if (rawBytes.isEmpty()) return null
        if (isWebpDataUrl(dataUrl) && rawBytes.size <= MAX_DRIVE_BINARY_BYTES && verifyWebpDecodable(rawBytes)) {
            return rawBytes
        }
        val decoded = runCatching { BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) }.getOrNull() ?: return null
        val orientation = readExifOrientation(rawBytes)
        val oriented = applyExifOrientation(decoded, orientation)
        return compressBitmapToDriveWebpBytes(oriented)
    }

    private fun compressBitmapToDriveWebpBytes(bitmap: Bitmap): ByteArray? {
        val format = webpCompressFormat()
        val steps = listOf(
            AdaptiveStep(minOf(MAX_DRIVE_PHOTO_DIM, maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)), DRIVE_WEBP_QUALITY),
            AdaptiveStep(minOf(1600, maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)), 88),
            AdaptiveStep(minOf(MAX_PHOTO_DIM, maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)), 85)
        )
        var bestBytes: ByteArray? = null
        try {
            var lastDim = -1
            var current: Bitmap = bitmap
            for (step in steps) {
                if (step.maxDim != lastDim) {
                    if (current !== bitmap) current.recycle()
                    current = scaleDownToMaxDim(bitmap, step.maxDim)
                    lastDim = step.maxDim
                }
                val baos = ByteArrayOutputStream()
                if (!current.compress(format, step.quality, baos)) continue
                val bytes = baos.toByteArray()
                bestBytes = bytes
                if (bytes.size <= MAX_DRIVE_BINARY_BYTES) break
            }
            if (current !== bitmap) current.recycle()
        } finally {
            bitmap.recycle()
        }
        val result = bestBytes ?: return null
        return if (verifyWebpDecodable(result)) result else null
    }

    fun compressUriToAvatarWebp(resolver: ContentResolver, uri: Uri): WebpConversionResult? {
        return runCatching {
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            if (rawBytes.isEmpty()) return null
            val orientation = readExifOrientation(rawBytes)
            val decoded = decodeSampledBitmap(rawBytes, maxDimTarget = AVATAR_SIZE_PX * 2) ?: return null
            val oriented = applyExifOrientation(decoded, orientation)
            compressBitmapToSquareAvatarWebp(oriented, originalByteCount = rawBytes.size)
        }.getOrNull()
    }

    fun convertLegacyDataUrlToWebp(originalDataUrl: String, isAvatar: Boolean): WebpConversionResult? {
        if (!isConvertibleLegacyDataUrl(originalDataUrl)) return null
        val origBytes = decodeRawDataUrlBytes(originalDataUrl) ?: return null
        if (origBytes.isEmpty()) return null
        val decoded = runCatching {
            BitmapFactory.decodeByteArray(origBytes, 0, origBytes.size)
        }.getOrNull() ?: return null
        val orientation = readExifOrientation(origBytes)
        val oriented = applyExifOrientation(decoded, orientation)

        return if (isAvatar) {
            val targetSide = minOf(AVATAR_SIZE_PX, minOf(oriented.width, oriented.height).coerceAtLeast(160))
            compressBitmapToSquareAvatarWebp(
                bitmap = oriented,
                originalByteCount = origBytes.size,
                targetSide = targetSide
            )
        } else {
            val maxSourceDim = maxOf(oriented.width, oriented.height).coerceAtLeast(1)
            val targetMaxDim = minOf(MAX_PHOTO_DIM, maxSourceDim)
            compressBitmapToPhotoWebp(
                bitmap = oriented,
                originalByteCount = origBytes.size,
                initialMaxDim = targetMaxDim
            )
        }
    }

    private fun compressBitmapToPhotoWebp(
        bitmap: Bitmap,
        originalByteCount: Int,
        initialMaxDim: Int = MAX_PHOTO_DIM
    ): WebpConversionResult? {
        val schedule = buildPhotoCompressionSchedule(initialMaxDim)
        val format = webpCompressFormat()
        var bestBytes: ByteArray? = null
        var bestWidth = bitmap.width
        var bestHeight = bitmap.height
        var bestQuality = TARGET_QUALITY

        try {
            var lastScaledDim = -1
            var currentBitmap: Bitmap = bitmap
            for (step in schedule) {
                if (step.maxDim != lastScaledDim) {
                    if (currentBitmap !== bitmap) {
                        currentBitmap.recycle()
                    }
                    currentBitmap = scaleDownToMaxDim(bitmap, step.maxDim)
                    lastScaledDim = step.maxDim
                }

                val baos = ByteArrayOutputStream()
                val ok = currentBitmap.compress(format, step.quality, baos)
                if (!ok) continue
                val bytes = baos.toByteArray()
                val dataUrlLen = WEBP_DATA_URL_PREFIX.length + ((bytes.size + 2) / 3) * 4

                bestBytes = bytes
                bestWidth = currentBitmap.width
                bestHeight = currentBitmap.height
                bestQuality = step.quality

                if (bytes.size <= MAX_PHOTO_BINARY_BYTES && dataUrlLen <= MAX_PHOTO_DATA_URL_BYTES) {
                    break
                }
            }
            if (currentBitmap !== bitmap) {
                currentBitmap.recycle()
            }
        } finally {
            bitmap.recycle()
        }

        val finalBytes = bestBytes ?: return null
        if (!verifyWebpDecodable(finalBytes)) return null
        val b64 = Base64.getEncoder().encodeToString(finalBytes)
        val dataUrl = "$WEBP_DATA_URL_PREFIX$b64"
        if (dataUrl.length > MAX_PHOTO_DATA_URL_BYTES) return null
        return WebpConversionResult(
            dataUrl = dataUrl,
            webpBytes = finalBytes.size,
            originalBytes = originalByteCount,
            width = bestWidth,
            height = bestHeight,
            qualityUsed = bestQuality
        )
    }

    private fun compressBitmapToSquareAvatarWebp(
        bitmap: Bitmap,
        originalByteCount: Int,
        targetSide: Int = AVATAR_SIZE_PX
    ): WebpConversionResult? {
        val side = minOf(bitmap.width, bitmap.height)
        val startX = (bitmap.width - side) / 2
        val startY = (bitmap.height - side) / 2
        val square = Bitmap.createBitmap(bitmap, startX, startY, side, side)
        if (square !== bitmap) bitmap.recycle()
        val finalBmp = if (square.width != targetSide || square.height != targetSide) {
            Bitmap.createScaledBitmap(square, targetSide, targetSide, true).also {
                if (it !== square) square.recycle()
            }
        } else {
            square
        }

        val format = webpCompressFormat()
        var bestBytes: ByteArray? = null
        var bestQuality = TARGET_QUALITY
        try {
            for (step in buildAvatarCompressionSchedule(targetSide)) {
                val baos = ByteArrayOutputStream()
                if (!finalBmp.compress(format, step.quality, baos)) continue
                val bytes = baos.toByteArray()
                val dataUrlLen = WEBP_DATA_URL_PREFIX.length + ((bytes.size + 2) / 3) * 4
                bestBytes = bytes
                bestQuality = step.quality
                if (bytes.size <= MAX_AVATAR_BINARY_BYTES && dataUrlLen <= MAX_AVATAR_DATA_URL_BYTES) {
                    break
                }
            }
        } finally {
            finalBmp.recycle()
        }

        val finalBytes = bestBytes ?: return null
        if (!verifyWebpDecodable(finalBytes)) return null
        val b64 = Base64.getEncoder().encodeToString(finalBytes)
        val dataUrl = "$WEBP_DATA_URL_PREFIX$b64"
        if (dataUrl.length > MAX_AVATAR_DATA_URL_BYTES) return null
        return WebpConversionResult(
            dataUrl = dataUrl,
            webpBytes = finalBytes.size,
            originalBytes = originalByteCount,
            width = targetSide,
            height = targetSide,
            qualityUsed = bestQuality
        )
    }

    private fun verifyWebpDecodable(webpBytes: ByteArray): Boolean {
        if (webpBytes.isEmpty()) return false
        return runCatching {
            val check = BitmapFactory.decodeByteArray(webpBytes, 0, webpBytes.size) ?: return false
            val valid = check.width > 0 && check.height > 0
            check.recycle()
            valid
        }.getOrDefault(false)
    }

    private fun decodeSampledBitmap(rawBytes: ByteArray, maxDimTarget: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
        var sample = 1
        while (opts.outWidth / (sample * 2) >= maxDimTarget && opts.outHeight / (sample * 2) >= maxDimTarget) {
            sample *= 2
        }
        return BitmapFactory.decodeByteArray(
            rawBytes,
            0,
            rawBytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }
        )
    }

    private fun scaleDownToMaxDim(source: Bitmap, maxDim: Int): Bitmap {
        val largest = maxOf(source.width, source.height)
        if (largest <= maxDim) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val w = (source.width * scale).roundToInt().coerceAtLeast(1)
        val h = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    private fun readExifOrientation(rawBytes: ByteArray): Int {
        return runCatching {
            ByteArrayInputStream(rawBytes).use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        return runCatching {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        }.getOrDefault(bitmap)
    }

    @Suppress("DEPRECATION")
    private fun webpCompressFormat(): Bitmap.CompressFormat {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.WEBP
        }
    }
}
