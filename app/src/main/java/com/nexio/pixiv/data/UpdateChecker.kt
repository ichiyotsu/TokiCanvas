package com.nexio.pixiv.data

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

internal class UpdateRateLimit : IOException()
internal data class UpdateAsset(val url: String, val size: Long, val sha256: String?)
internal data class UpdateInfo(val tag: String, val notes: String, val asset: UpdateAsset?) {
    val version get() = tag.removePrefix("preview-")
    val versionCode get() = UpdateChecker.testNumber(tag) ?: 0
    val pageUrl get() = "${ReleasePage.BASE}/tag/$tag"
}

/** Public TokiCanvas preview channel only. Dedicated HTTP client: never sends pixiv credentials. */
internal object UpdateChecker {
    private const val API = "https://api.github.com/repos/ichiyotsu/TokiCanvas/releases?per_page=30"
    private val tagPattern = Regex("""preview-Test\.([1-9][0-9]{0,8})""")
    private val localPattern = Regex("""Test\.([1-9][0-9]{0,8})""")
    private val hash = Regex("""sha256:([a-fA-F0-9]{64})""")
    private val client by lazy {
        OkHttpClient.Builder().followRedirects(false).followSslRedirects(false)
            .connectTimeout(10, TimeUnit.SECONDS).callTimeout(20, TimeUnit.SECONDS).build()
    }

    fun testNumber(tag: String): Int? = tagPattern.matchEntire(tag)?.groupValues?.get(1)?.toIntOrNull()
    fun isNewer(tag: String, current: String): Boolean {
        val remote = testNumber(tag) ?: return false
        val local = localPattern.matchEntire(current)?.groupValues?.get(1)?.toIntOrNull()
            ?: testNumber(current) ?: return false
        return remote > local
    }

    private fun Response.limitedText(): String {
        if (code == 429 || (code == 403 && header("X-RateLimit-Remaining") == "0")) throw UpdateRateLimit()
        if (code != 200) throw IOException("GitHub HTTP $code")
        val data = body ?: throw IOException("No release response")
        require(data.contentLength() <= 4L * 1024 * 1024)
        require(!data.source().request(4L * 1024 * 1024 + 1))
        return data.string()
    }

    suspend fun latest(): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val call = client.newCall(Request.Builder().url(API).header("Accept", "application/vnd.github+json")
                .header("User-Agent", "TokiCanvas").header("Cache-Control", "no-cache").build())
            val info = coroutineScope {
                val watcher = launch(start = CoroutineStart.UNDISPATCHED) {
                    try { awaitCancellation() } finally { call.cancel() }
                }
                try { call.execute().use { parseList(it.limitedText()) } }
                finally { watcher.cancel() }
            }
            currentCoroutineContext().ensureActive()
            Result.success(info)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (failure: Exception) {
            currentCoroutineContext().ensureActive()
            Result.failure(failure)
        }
    }

    /** Highest numeric preview is authoritative even if its asset is incomplete.
     * Never silently substitute an older package or a different release channel. */
    internal fun parseList(json: String): UpdateInfo {
        val entries = JsonParser.parseString(json).asJsonArray
        val newest = entries.mapNotNull { entry ->
            val item = entry.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            if (item.get("draft")?.toString() != "false" || item.get("prerelease")?.toString() != "true") return@mapNotNull null
            val tag = item.text("tag_name")
            val number = testNumber(tag) ?: return@mapNotNull null
            number to item
        }.maxByOrNull { it.first } ?: throw IOException("No TokiCanvas preview release")
        return parseRelease(newest.second)
    }

    internal fun parseRelease(json: String): UpdateInfo = parseRelease(JsonParser.parseString(json).asJsonObject)

    private fun parseRelease(root: JsonObject): UpdateInfo {
        require(root.get("draft")?.toString() == "false" && root.get("prerelease")?.toString() == "true")
        val tag = root.text("tag_name")
        val number = requireNotNull(testNumber(tag))
        val expectedName = "TokiCanvasTest.$number.apk"
        val expectedUrl = "${ReleasePage.BASE}/download/$tag/$expectedName"
        val assets = root.get("assets")?.takeIf { it.isJsonArray }?.asJsonArray
        val matching = assets?.mapNotNull { element ->
            val entry = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            if (entry.text("name") != expectedName || entry.text("state") != "uploaded" ||
                entry.text("browser_download_url") != expectedUrl) return@mapNotNull null
            val length = entry.get("size")?.takeIf { it.isJsonPrimitive }?.asString?.toLongOrNull() ?: return@mapNotNull null
            if (length !in 1L..256L * 1024 * 1024) return@mapNotNull null
            val digest = hash.matchEntire(entry.text("digest"))?.groupValues?.get(1)?.lowercase() ?: return@mapNotNull null
            UpdateAsset(expectedUrl, length, digest)
        }.orEmpty()
        return UpdateInfo(tag, root.text("body").trim(), matching.singleOrNull())
    }

    private fun JsonObject.text(key: String) = get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString.orEmpty()
}
