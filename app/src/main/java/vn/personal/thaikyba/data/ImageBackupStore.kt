package vn.personal.thaikyba.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ImageBackupEntry(
    val key: String,
    val kind: String, // "photo" | "avatar_mother" | "avatar_baby"
    val targetId: String,
    val originalMime: String,
    val originalBytes: Int,
    val webpBytes: Int,
    val backedUpAtMs: Long,
    val fileName: String
)

data class ImageBackupSummary(
    val count: Int = 0,
    val totalOriginalBytes: Long = 0L,
    val totalWebpBytes: Long = 0L,
    val entries: List<ImageBackupEntry> = emptyList()
) {
    val savedBytes: Long
        get() = (totalOriginalBytes - totalWebpBytes).coerceAtLeast(0L)
}

/**
 * Lưu bản sao lưu ảnh gốc (.bkp) trong bộ nhớ riêng tư của ứng dụng trước khi chuyển đổi sang WebP,
 * đảm bảo không bao giờ ghi đè bản backup gốc bằng bản đã nén và hỗ trợ khôi phục lại 100%.
 */
class ImageBackupStore(private val backupDir: File) {
    constructor(context: Context) : this(File(context.filesDir, "image_backups"))

    private val manifestFile: File
        get() = File(backupDir, "manifest.json")

    @Synchronized
    fun saveBackupIfAbsent(
        key: String,
        kind: String,
        targetId: String,
        originalDataUrl: String,
        webpBytes: Int
    ): Boolean {
        if (key.isBlank() || originalDataUrl.isBlank()) return false
        if (ImageWebpOptimizer.isWebpDataUrl(originalDataUrl)) return false
        if (!backupDir.exists() && !backupDir.mkdirs()) return false

        val existing = loadManifestEntries()
        val safeFileName = sanitizeKey(key) + ".bkp"
        val existingFile = File(backupDir, safeFileName)
        if (existing.any { it.key == key } && existingFile.exists()) {
            // Preserve the true original image; never overwrite an existing backup!
            return true
        }

        val tmpFile = File(backupDir, "$safeFileName.tmp")
        val targetFile = File(backupDir, safeFileName)
        tmpFile.writeText(originalDataUrl, Charsets.UTF_8)
        if (targetFile.exists()) targetFile.delete()
        if (!tmpFile.renameTo(targetFile)) {
            tmpFile.delete()
            return false
        }

        val origBytes = ImageWebpOptimizer.estimateBinaryBytes(originalDataUrl)
        val newEntry = ImageBackupEntry(
            key = key,
            kind = kind,
            targetId = targetId,
            originalMime = ImageWebpOptimizer.extractDataUrlMime(originalDataUrl).ifBlank { "image/jpeg" },
            originalBytes = origBytes,
            webpBytes = webpBytes.coerceAtLeast(0),
            backedUpAtMs = System.currentTimeMillis(),
            fileName = safeFileName
        )
        val updated = existing.filterNot { it.key == key } + newEntry
        writeManifestEntries(updated)
        return true
    }

    @Synchronized
    fun loadSummary(): ImageBackupSummary {
        val valid = loadManifestEntries().filter { File(backupDir, it.fileName).exists() }
        return ImageBackupSummary(
            count = valid.size,
            totalOriginalBytes = valid.sumOf { it.originalBytes.toLong() },
            totalWebpBytes = valid.sumOf { it.webpBytes.toLong() },
            entries = valid
        )
    }

    @Synchronized
    fun readBackupDataUrl(entry: ImageBackupEntry): String? {
        val f = File(backupDir, entry.fileName)
        if (!f.exists()) return null
        return runCatching { f.readText(Charsets.UTF_8) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
    }

    @Synchronized
    fun clearAllBackups(): Int {
        val entries = loadManifestEntries()
        var deleted = 0
        entries.forEach { entry ->
            val f = File(backupDir, entry.fileName)
            if (f.exists() && f.delete()) deleted++
        }
        if (manifestFile.exists()) manifestFile.delete()
        return deleted
    }

    private fun loadManifestEntries(): List<ImageBackupEntry> {
        if (!manifestFile.exists()) return emptyList()
        val raw = runCatching { manifestFile.readText(Charsets.UTF_8) }.getOrNull() ?: return emptyList()
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("key")
                val fileName = obj.optString("fileName")
                if (key.isBlank() || fileName.isBlank()) continue
                add(
                    ImageBackupEntry(
                        key = key,
                        kind = obj.optString("kind", "photo"),
                        targetId = obj.optString("targetId", ""),
                        originalMime = obj.optString("originalMime", "image/jpeg"),
                        originalBytes = obj.optInt("originalBytes", 0),
                        webpBytes = obj.optInt("webpBytes", 0),
                        backedUpAtMs = obj.optLong("backedUpAtMs", 0L),
                        fileName = fileName
                    )
                )
            }
        }
    }

    private fun writeManifestEntries(entries: List<ImageBackupEntry>) {
        if (!backupDir.exists()) backupDir.mkdirs()
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("key", e.key)
                    put("kind", e.kind)
                    put("targetId", e.targetId)
                    put("originalMime", e.originalMime)
                    put("originalBytes", e.originalBytes)
                    put("webpBytes", e.webpBytes)
                    put("backedUpAtMs", e.backedUpAtMs)
                    put("fileName", e.fileName)
                }
            )
        }
        val tmp = File(backupDir, "manifest.json.tmp")
        tmp.writeText(arr.toString(), Charsets.UTF_8)
        if (manifestFile.exists()) manifestFile.delete()
        tmp.renameTo(manifestFile)
    }

    private fun sanitizeKey(raw: String): String {
        return raw.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80)
    }
}
