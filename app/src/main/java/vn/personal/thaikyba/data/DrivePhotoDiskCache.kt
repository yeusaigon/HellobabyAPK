package vn.personal.thaikyba.data

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

data class DriveCacheStats(
    val fileCount: Int = 0,
    val totalBytes: Long = 0L
)

/**
 * Bộ nhớ đệm trên đĩa (Disk Cache) cho ảnh WebP nét cao tải từ Google Drive `appDataFolder`.
 * Giới hạn tối đa 150 MB theo cơ chế LRU để mở Album tức thì và xem được khi mất mạng.
 */
class DrivePhotoDiskCache(
    private val cacheDir: File,
    private val maxCacheBytes: Long = DEFAULT_MAX_CACHE_BYTES
) {
    constructor(context: Context) : this(File(context.filesDir, "drive_photo_cache"))

    @Synchronized
    fun hasCached(driveFileId: String): Boolean {
        if (driveFileId.isBlank()) return false
        val f = fileFor(driveFileId)
        return f.exists() && f.length() > 0L
    }

    @Synchronized
    fun readCachedBytes(driveFileId: String): ByteArray? {
        if (driveFileId.isBlank()) return null
        val f = fileFor(driveFileId)
        if (!f.exists() || f.length() <= 0L) return null
        f.setLastModified(System.currentTimeMillis())
        return runCatching { f.readBytes() }.getOrNull()
    }

    fun decodeCachedImageBitmap(driveFileId: String): ImageBitmap? {
        val bytes = readCachedBytes(driveFileId) ?: return null
        return runCatching {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

    @Synchronized
    fun putBytes(driveFileId: String, bytes: ByteArray): Boolean {
        if (driveFileId.isBlank() || bytes.isEmpty()) return false
        if (!cacheDir.exists() && !cacheDir.mkdirs()) return false
        val target = fileFor(driveFileId)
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
            trimToBudgetIfNeeded()
            true
        }.getOrDefault(false)
    }

    @Synchronized
    fun remove(driveFileId: String): Boolean {
        if (driveFileId.isBlank()) return false
        val target = fileFor(driveFileId)
        return if (target.exists()) target.delete() else false
    }

    @Synchronized
    fun clearAll(): Int {
        val files = cacheDir.listFiles()?.filter { it.isFile } ?: return 0
        var removed = 0
        files.forEach { f ->
            if (f.delete()) removed++
        }
        return removed
    }

    @Synchronized
    fun computeStats(): DriveCacheStats {
        val files = cacheDir.listFiles()?.filter { it.isFile && it.name.endsWith(".webp") } ?: return DriveCacheStats()
        return DriveCacheStats(
            fileCount = files.size,
            totalBytes = files.sumOf { it.length().coerceAtLeast(0L) }
        )
    }

    private fun trimToBudgetIfNeeded() {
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

    private fun fileFor(driveFileId: String): File {
        val clean = driveFileId.replace(Regex("[^A-Za-z0-9._-]"), "_").take(96)
        return File(cacheDir, "$clean.webp")
    }

    companion object {
        const val DEFAULT_MAX_CACHE_BYTES: Long = 150L * 1024L * 1024L
    }
}
