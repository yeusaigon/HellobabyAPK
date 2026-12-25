package vn.personal.thaikyba.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?
)

object GitHubUpdateChecker {

    const val REPO_URL = "https://github.com/yeusaigon/HellobabyAPK"
    const val RELEASES_URL = "$REPO_URL/releases/latest"
    private const val API_LATEST_URL = "https://api.github.com/repos/yeusaigon/HellobabyAPK/releases/latest"
    private const val PREFS_NAME = "hello_baby_updates"
    private const val KEY_LAST_CHECK_MS = "last_check_ms"
    private const val KEY_SKIPPED_TAG = "skipped_tag"
    private const val AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L

    sealed class CheckResult {
        data class UpdateAvailable(val release: GitHubReleaseInfo) : CheckResult()
        data object UpToDate : CheckResult()
        data object SkippedOrThrottled : CheckResult()
        data object Error : CheckResult()
    }

    fun checkLatestRelease(
        context: Context,
        currentVersionName: String,
        currentVersionCode: Long,
        manual: Boolean
    ): CheckResult {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (!manual) {
            val last = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
            if (now - last < AUTO_CHECK_INTERVAL_MS) return CheckResult.SkippedOrThrottled
        }
        if (!isNetworkAvailable(context)) return CheckResult.Error

        return try {
            val conn = (URL(API_LATEST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 5_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "HelloBabyAPK/$currentVersionName (Android)")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return CheckResult.Error
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            prefs.edit().putLong(KEY_LAST_CHECK_MS, now).apply()
            val release = parseReleaseJson(body) ?: return CheckResult.Error

            if (!isNewerVersion(release.tagName, currentVersionName, currentVersionCode)) {
                return CheckResult.UpToDate
            }
            if (!manual && prefs.getString(KEY_SKIPPED_TAG, null) == release.tagName) {
                return CheckResult.SkippedOrThrottled
            }
            CheckResult.UpdateAvailable(release)
        } catch (_: Exception) {
            CheckResult.Error
        }
    }

    fun markTagSkipped(context: Context, tagName: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SKIPPED_TAG, tagName)
            .apply()
    }

    internal fun parseReleaseJson(jsonText: String): GitHubReleaseInfo? {
        val obj = JSONObject(jsonText)
        if (obj.optBoolean("draft", false) || obj.optBoolean("prerelease", false)) return null
        val tag = obj.optString("tag_name").trim()
        if (tag.isEmpty()) return null
        val title = obj.optString("name").trim().ifEmpty { tag }
        val rawBody = obj.optString("body").trim()
        val notes = if (rawBody.length > 420) rawBody.take(420).trimEnd() + "…" else rawBody
        val htmlUrl = obj.optString("html_url").trim().ifEmpty { RELEASES_URL }

        var apkUrl: String? = null
        val assets = obj.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val dl = asset.optString("browser_download_url")
                if (name.endsWith(".apk", ignoreCase = true) && dl.startsWith("https://")) {
                    apkUrl = dl
                    break
                }
            }
        }
        return GitHubReleaseInfo(
            tagName = tag,
            title = title,
            notes = notes,
            htmlUrl = htmlUrl,
            apkDownloadUrl = apkUrl
        )
    }

    internal fun isNewerVersion(
        remoteTag: String,
        currentVersionName: String,
        currentVersionCode: Long
    ): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val localParts = parseVersionParts(currentVersionName)
        if (remoteParts.isEmpty() || localParts.isEmpty()) {
            val cleanRemote = remoteTag.trimStart('v', 'V')
            return cleanRemote.isNotEmpty() && cleanRemote != currentVersionName && cleanRemote != currentVersionCode.toString()
        }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().trimStart('v', 'V').substringBefore('-').substringBefore('+')
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split('.').mapNotNull { seg ->
            seg.takeWhile { it.isDigit() }.toIntOrNull()
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
