package vn.personal.thaikyba.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

data class GalleryCacheStats(
    val diskThumbCount: Int = 0,
    val diskThumbBytes: Long = 0L
)

/**
 * Bộ đệm ảnh thumbnail trên đĩa (`filesDir/gallery_thumb_cache/`) với giới hạn LRU 40 MB.
 * Lưu bản thu nhỏ WebP (~12-18 KB/ảnh) để lần mở app sau không cần giải mã Base64 250 KB lại từ đầu.
 */
class GalleryThumbDiskCache(
    private val cacheDir: File,
    private val maxCacheBytes: Long = DEFAULT_MAX_DISK_BYTES
) {
    constructor(context: Context) : this(File(context.filesDir, "gallery_thumb_cache"))

    @Synchronized
    fun hasCached(key: String): Boolean {
        if (key.isBlank()) return false
        val f = fileFor(key)
        return f.exists() && f.length() > 0L
    }

    @Synchronized
    fun readBytes(key: String): ByteArray? {
        if (key.isBlank()) return null
        val f = fileFor(key)
        if (!f.exists() || f.length() <= 0L) return null
        f.setLastModified(System.currentTimeMillis())
        return runCatching { f.readBytes() }.getOrNull()
    }

    @Synchronized
    fun putBytes(key: String, bytes: ByteArray): Boolean {
        if (key.isBlank() || bytes.isEmpty()) return false
        if (!cacheDir.exists() && !cacheDir.mkdirs()) return false
        val target = fileFor(key)
        val tmp = File(cacheDir, "${target.name}.tmp")
        return runCatching {
            tmp.writeBytes(bytes)
            if (target.exists()) target.delete()
            val ok = tmp.renameTo(target)
            if (!ok) {
                tmp.delete()
                return@runCatching false
            }
            target.setLastModified(System.currentTimeMillis())
            trimIfNeeded()
            true
        }.getOrDefault(false)
    }

    @Synchronized
    fun remove(key: String): Boolean {
        if (key.isBlank()) return false
        val f = fileFor(key)
        return if (f.exists()) f.delete() else false
    }

    @Synchronized
    fun clearAll(): Int {
        val files = cacheDir.listFiles()?.filter { it.isFile } ?: return 0
        var removed = 0
        files.forEach { if (it.delete()) removed++ }
        return removed
    }

    @Synchronized
    fun computeStats(): GalleryCacheStats {
        val files = cacheDir.listFiles()?.filter { it.isFile && it.name.endsWith(".webp") } ?: return GalleryCacheStats()
        return GalleryCacheStats(
            diskThumbCount = files.size,
            diskThumbBytes = files.sumOf { it.length().coerceAtLeast(0L) }
        )
    }

    private fun trimIfNeeded() {
        val files = cacheDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".webp") }
            ?.sortedBy { it.lastModified() }
            ?.toMutableList()
            ?: return
        var total = files.sumOf { it.length().coerceAtLeast(0L) }
        while (total > maxCacheBytes && files.isNotEmpty()) {
            val oldest = files.removeAt(0)
            val len = oldest.length().coerceAtLeast(0L)
            if (oldest.delete()) {
                total = (total - len).coerceAtLeast(0L)
            }
        }
    }

    private fun fileFor(key: String): File {
        val safe = key.replace(Regex("[^A-Za-z0-9._-]"), "_").take(96)
        return File(cacheDir, "$safe.webp")
    }

    companion object {
        const val DEFAULT_MAX_DISK_BYTES: Long = 40L * 1024L * 1024L
    }
}

/**
 * Bộ đệm thư viện ảnh 2 tầng hoàn toàn bất đồng bộ (RAM LruCache 32 MB Thumbnail + 36 MB Full-res + Disk Thumbnail Cache):
 * - Không giải mã Base64 hay Bitmap lớn trên Main/UI Thread khi cuộn lưới ảnh.
 * - Dùng khóa O(1) không gọi hashCode() trên chuỗi 250 KB.
 */
object GalleryImageCache {
    const val THUMB_TARGET_PX = 320
    const val AVATAR_TARGET_PX = 256
    private const val THUMB_RAM_KB = 32 * 1024
    private const val FULL_RAM_KB = 36 * 1024
    private const val AVATAR_RAM_KB = 8 * 1024

    private val thumbMemoryCache = object : LruCache<String, ImageBitmap>(THUMB_RAM_KB) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width.toLong() * value.height.toLong() * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    private val fullMemoryCache = object : LruCache<String, ImageBitmap>(FULL_RAM_KB) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width.toLong() * value.height.toLong() * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    // Tách riêng cache Avatar để xem hàng trăm ảnh Album cũng không đẩy Avatar ra khỏi RAM
    private val avatarMemoryCache = object : LruCache<String, ImageBitmap>(AVATAR_RAM_KB) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width.toLong() * value.height.toLong() * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    private val inFlightThumbs = ConcurrentHashMap<String, CompletableDeferred<ImageBitmap?>>()
    private val inFlightFulls = ConcurrentHashMap<String, CompletableDeferred<ImageBitmap?>>()
    private val inFlightAvatars = ConcurrentHashMap<String, CompletableDeferred<ImageBitmap?>>()
    private val decodePermits = Semaphore(3)

    @Volatile
    private var diskCacheInstance: GalleryThumbDiskCache? = null

    private fun diskCache(context: Context): GalleryThumbDiskCache {
        return diskCacheInstance ?: synchronized(this) {
            diskCacheInstance ?: GalleryThumbDiskCache(context.applicationContext).also {
                diskCacheInstance = it
            }
        }
    }

    /**
     * Khóa nhận diện O(1) cho Data URL dài, tránh duyệt hàng trăm nghìn ký tự trên UI Thread.
     */
    fun fastDataUrlKey(prefix: String, dataUrl: String, targetMaxPx: Int = 0): String {
        val len = dataUrl.length
        val pxTag = if (targetMaxPx > 0) "_p$targetMaxPx" else ""
        if (len <= 64) return "${prefix}${pxTag}_${len}_$dataUrl"
        val mid = len / 2
        val head = dataUrl.substring(minOf(24, len), minOf(48, len))
        val midSlice = dataUrl.substring(mid, minOf(mid + 12, len))
        val tail = dataUrl.substring((len - 12).coerceAtLeast(0), len)
        return "${prefix}${pxTag}_${len}_${head}_${midSlice}_$tail".replace(Regex("[^A-Za-z0-9._-]"), "_")
    }

    fun fastPhotoKey(photoId: String, dataUrl: String): String = fastDataUrlKey(photoId, dataUrl)

    fun getAvatarFromMemory(dataUrl: String?, targetMaxPx: Int = AVATAR_TARGET_PX): ImageBitmap? {
        if (dataUrl.isNullOrBlank()) return null
        return avatarMemoryCache.get(fastDataUrlKey("avt", dataUrl, targetMaxPx))
    }

    suspend fun loadAvatar(dataUrl: String?, targetMaxPx: Int = AVATAR_TARGET_PX): ImageBitmap? {
        if (dataUrl.isNullOrBlank()) return null
        val key = fastDataUrlKey("avt", dataUrl, targetMaxPx)
        avatarMemoryCache.get(key)?.let { return it }

        val newDeferred = CompletableDeferred<ImageBitmap?>()
        val existing = inFlightAvatars.putIfAbsent(key, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        val result = try {
            withContext(Dispatchers.Default) {
                decodePermits.withPermit {
                    avatarMemoryCache.get(key)?.let { return@withPermit it }
                    val bmp = decodeDownsampledBitmap(dataUrl, targetMaxPx)?.asImageBitmap()
                        ?: return@withPermit null
                    avatarMemoryCache.put(key, bmp)
                    bmp
                }
            }
        } catch (_: Throwable) {
            null
        } finally {
            inFlightAvatars.remove(key, newDeferred)
        }
        newDeferred.complete(result)
        return result
    }

    fun prefetchAvatars(scope: CoroutineScope, vararg avatarDataUrls: String?) {
        val unique = avatarDataUrls.filterNotNull().filter { it.isNotBlank() }.distinct()
        if (unique.isEmpty()) return
        scope.launch(Dispatchers.Default) {
            unique.forEach { dataUrl ->
                if (getAvatarFromMemory(dataUrl, AVATAR_TARGET_PX) == null) {
                    loadAvatar(dataUrl, AVATAR_TARGET_PX)
                }
            }
        }
    }

    fun getThumbFromMemory(photoId: String, dataUrl: String): ImageBitmap? {
        if (dataUrl.isBlank()) return null
        return thumbMemoryCache.get(fastPhotoKey(photoId, dataUrl))
    }

    fun getFullFromMemory(photoId: String, dataUrl: String): ImageBitmap? {
        if (dataUrl.isBlank()) return null
        return fullMemoryCache.get(fastPhotoKey(photoId, dataUrl))
    }

    suspend fun loadThumb(context: Context, photoId: String, dataUrl: String): ImageBitmap? {
        if (dataUrl.isBlank()) return null
        val key = fastPhotoKey(photoId, dataUrl)
        thumbMemoryCache.get(key)?.let { return it }

        val newDeferred = CompletableDeferred<ImageBitmap?>()
        val existing = inFlightThumbs.putIfAbsent(key, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        val result = try {
            withContext(Dispatchers.IO) {
                decodePermits.withPermit {
                    thumbMemoryCache.get(key)?.let { return@withPermit it }
                    val disk = diskCache(context)
                    val diskBytes = disk.readBytes(key)
                    if (diskBytes != null) {
                        val decodedDisk = BitmapFactory.decodeByteArray(diskBytes, 0, diskBytes.size)?.asImageBitmap()
                        if (decodedDisk != null) {
                            thumbMemoryCache.put(key, decodedDisk)
                            return@withPermit decodedDisk
                        }
                    }

                    val thumbBmp = decodeDownsampledBitmap(dataUrl, THUMB_TARGET_PX) ?: return@withPermit null
                    runCatching {
                        val baos = ByteArrayOutputStream()
                        thumbBmp.compress(webpFormat(), 82, baos)
                        val bytes = baos.toByteArray()
                        if (bytes.isNotEmpty()) {
                            disk.putBytes(key, bytes)
                        }
                    }
                    val imgBmp = thumbBmp.asImageBitmap()
                    thumbMemoryCache.put(key, imgBmp)
                    imgBmp
                }
            }
        } catch (_: Throwable) {
            null
        } finally {
            inFlightThumbs.remove(key, newDeferred)
        }
        newDeferred.complete(result)
        return result
    }

    suspend fun loadFull(photoId: String, dataUrl: String): ImageBitmap? {
        if (dataUrl.isBlank()) return null
        val key = fastPhotoKey(photoId, dataUrl)
        fullMemoryCache.get(key)?.let { return it }

        val newDeferred = CompletableDeferred<ImageBitmap?>()
        val existing = inFlightFulls.putIfAbsent(key, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        val result = try {
            withContext(Dispatchers.Default) {
                decodePermits.withPermit {
                    fullMemoryCache.get(key)?.let { return@withPermit it }
                    val cleanBase64 = if (dataUrl.contains(",")) dataUrl.substringAfter(",") else dataUrl
                    val raw = Base64.decode(cleanBase64, Base64.DEFAULT)
                    val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size)?.asImageBitmap() ?: return@withPermit null
                    fullMemoryCache.put(key, bmp)
                    bmp
                }
            }
        } catch (_: Throwable) {
            null
        } finally {
            inFlightFulls.remove(key, newDeferred)
        }
        newDeferred.complete(result)
        return result
    }

    fun prefetchThumbs(scope: CoroutineScope, context: Context, photos: List<AlbumPhoto>) {
        if (photos.isEmpty()) return
        scope.launch(Dispatchers.IO) {
            photos.take(36).forEach { photo ->
                if (getThumbFromMemory(photo.id, photo.imageDataUrl) == null) {
                    loadThumb(context, photo.id, photo.imageDataUrl)
                }
            }
        }
    }

    fun prefetchAdjacentFull(scope: CoroutineScope, photos: List<AlbumPhoto>, currentIndex: Int) {
        val neighbors = listOf(currentIndex - 1, currentIndex + 1)
            .mapNotNull { idx -> photos.getOrNull(idx) }
        if (neighbors.isEmpty()) return
        scope.launch(Dispatchers.Default) {
            neighbors.forEach { photo ->
                if (getFullFromMemory(photo.id, photo.imageDataUrl) == null) {
                    loadFull(photo.id, photo.imageDataUrl)
                }
            }
        }
    }

    fun getDiskStats(context: Context): GalleryCacheStats {
        return diskCache(context).computeStats()
    }

    fun clearAll(context: Context): Int {
        thumbMemoryCache.evictAll()
        fullMemoryCache.evictAll()
        return diskCache(context).clearAll()
    }

    private fun decodeDownsampledBitmap(dataUrl: String, targetMaxPx: Int): Bitmap? {
        val cleanBase64 = if (dataUrl.contains(",")) dataUrl.substringAfter(",") else dataUrl
        val raw = runCatching { Base64.decode(cleanBase64, Base64.DEFAULT) }.getOrNull() ?: return null
        if (raw.isEmpty()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetMaxPx && bounds.outHeight / (sample * 2) >= targetMaxPx) {
            sample *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(
            raw,
            0,
            raw.size,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null

        val maxSide = maxOf(decoded.width, decoded.height)
        if (maxSide <= targetMaxPx) return decoded
        val scale = targetMaxPx.toFloat() / maxSide.toFloat()
        val w = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val h = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(decoded, w, h, true).also {
            if (it !== decoded) decoded.recycle()
        }
    }

    @Suppress("DEPRECATION")
    private fun webpFormat(): Bitmap.CompressFormat {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.WEBP
        }
    }
}
