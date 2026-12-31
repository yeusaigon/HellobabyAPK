package vn.personal.thaikyba.data

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

sealed interface DriveAuthResult {
    data class Authorized(val accessToken: String) : DriveAuthResult
    data class NeedsConsent(val pendingIntent: PendingIntent) : DriveAuthResult
    data class Error(val reason: String) : DriveAuthResult
}

/**
 * Khách REST v3 cho Google Drive `appDataFolder` (`drive.appdata` - Non-sensitive scope).
 * Chỉ truy cập thư mục ẩn riêng của ứng dụng Hello Baby trên Google Drive cá nhân,
 * người dùng không thấy trực tiếp để tránh xóa nhầm và không đọc dữ liệu riêng khác trên Drive.
 */
object GoogleDriveAppDataClient {
    const val SCOPE_DRIVE_APPDATA = "https://www.googleapis.com/auth/drive.appdata"
    private const val UPLOAD_ENDPOINT = "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,size"
    private const val FILES_ENDPOINT = "https://www.googleapis.com/drive/v3/files"

    suspend fun authorizeDriveAppData(context: Context, emailHint: String?): DriveAuthResult {
        return runCatching {
            val builder = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(SCOPE_DRIVE_APPDATA)))
            if (!emailHint.isNullOrBlank()) {
                builder.setAccount(Account(emailHint.trim(), "com.google"))
            }
            val result = Identity.getAuthorizationClient(context).authorize(builder.build()).await()
            val pending = result.pendingIntent
            when {
                result.hasResolution() && pending != null -> DriveAuthResult.NeedsConsent(pending)
                !result.accessToken.isNullOrBlank() -> DriveAuthResult.Authorized(result.accessToken!!)
                else -> DriveAuthResult.Error("Chưa nhận được Access Token từ Google Drive.")
            }
        }.getOrElse { err ->
            DriveAuthResult.Error(err.localizedMessage ?: "Không thể kết nối Google Drive.")
        }
    }

    fun uploadWebpToAppData(
        accessToken: String,
        fileName: String,
        webpBytes: ByteArray,
        appProperties: Map<String, String> = emptyMap()
    ): String? {
        if (accessToken.isBlank() || webpBytes.isEmpty()) return null
        val boundary = "hellobaby_${System.currentTimeMillis()}"
        val metaJson = buildMetadataJson(fileName = fileName, appProperties = appProperties)
        val bodyBytes = buildMultipartBody(boundary = boundary, metadataJson = metaJson, webpBytes = webpBytes)

        return runCatching {
            val conn = (URL(UPLOAD_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 25_000
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
                setFixedLengthStreamingMode(bodyBytes.size)
            }
            conn.outputStream.use { it.write(bodyBytes) }
            val code = conn.responseCode
            val resp = if (code in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                ""
            }
            conn.disconnect()
            if (code in 200..299) parseUploadedFileId(resp) else null
        }.getOrNull()
    }

    fun downloadFileBytes(accessToken: String, fileId: String): ByteArray? {
        if (accessToken.isBlank() || fileId.isBlank()) return null
        val safeId = URLEncoder.encode(fileId.trim(), "UTF-8")
        return runCatching {
            val conn = (URL("$FILES_ENDPOINT/$safeId?alt=media").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 20_000
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            val code = conn.responseCode
            val bytes = if (code in 200..299) conn.inputStream.use { it.readBytes() } else null
            conn.disconnect()
            bytes?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun deleteFile(accessToken: String, fileId: String): Boolean {
        if (accessToken.isBlank() || fileId.isBlank()) return false
        val safeId = URLEncoder.encode(fileId.trim(), "UTF-8")
        return runCatching {
            val conn = (URL("$FILES_ENDPOINT/$safeId").openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            val code = conn.responseCode
            conn.disconnect()
            code in 200..299 || code == 404
        }.getOrDefault(false)
    }

    fun listAppDataFileIds(accessToken: String): List<String> {
        if (accessToken.isBlank()) return emptyList()
        val ids = mutableListOf<String>()
        var pageToken: String? = null
        var guard = 0
        do {
            guard++
            val urlBuilder = StringBuilder("$FILES_ENDPOINT?spaces=appDataFolder&pageSize=100&fields=nextPageToken,files(id)")
            if (!pageToken.isNullOrBlank()) {
                urlBuilder.append("&pageToken=").append(URLEncoder.encode(pageToken, "UTF-8"))
            }
            val jsonText = runCatching {
                val conn = (URL(urlBuilder.toString()).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 15_000
                    setRequestProperty("Authorization", "Bearer $accessToken")
                }
                val code = conn.responseCode
                val body = if (code in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else null
                conn.disconnect()
                body
            }.getOrNull() ?: break

            val parsed = parseFileListResponse(jsonText)
            ids.addAll(parsed.first)
            pageToken = parsed.second
        } while (!pageToken.isNullOrBlank() && guard < 20)
        return ids
    }

    fun deleteAllAppDataFiles(accessToken: String): Int {
        val ids = listAppDataFileIds(accessToken)
        var deleted = 0
        ids.forEach { id ->
            if (deleteFile(accessToken, id)) deleted++
        }
        return deleted
    }

    internal fun buildMetadataJson(fileName: String, appProperties: Map<String, String>): String {
        val obj = JSONObject().apply {
            put("name", fileName)
            put("parents", JSONArray().put("appDataFolder"))
            if (appProperties.isNotEmpty()) {
                val props = JSONObject()
                appProperties.forEach { (k, v) -> props.put(k, v) }
                put("appProperties", props)
            }
        }
        return obj.toString()
    }

    internal fun buildMultipartBody(boundary: String, metadataJson: String, webpBytes: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n".toByteArray(Charsets.UTF_8))
        out.write(metadataJson.toByteArray(Charsets.UTF_8))
        out.write("\r\n--$boundary\r\nContent-Type: image/webp\r\n\r\n".toByteArray(Charsets.UTF_8))
        out.write(webpBytes)
        out.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
        return out.toByteArray()
    }

    internal fun parseUploadedFileId(rawJson: String): String? {
        return runCatching {
            JSONObject(rawJson).optString("id").trim().takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    internal fun parseFileListResponse(rawJson: String): Pair<List<String>, String?> {
        return runCatching {
            val obj = JSONObject(rawJson)
            val arr = obj.optJSONArray("files") ?: JSONArray()
            val ids = buildList {
                for (i in 0 until arr.length()) {
                    val id = arr.optJSONObject(i)?.optString("id")?.trim().orEmpty()
                    if (id.isNotEmpty()) add(id)
                }
            }
            val next = obj.optString("nextPageToken").trim().takeIf { it.isNotEmpty() }
            ids to next
        }.getOrDefault(emptyList<String>() to null)
    }
}
