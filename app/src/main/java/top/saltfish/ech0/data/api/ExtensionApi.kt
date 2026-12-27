package top.saltfish.ech0.data.api

import java.io.File
import java.security.MessageDigest
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import top.saltfish.ech0.data.*
import top.saltfish.ech0.data.api.ApiCore.json
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object ExtensionApi {

    /** GitHub 仓库实时信息（网页版直接请求 GitHub API，这里保持一致） */
    suspend fun githubRepo(owner: String, repo: String): GithubRepo? {
        return try {
            val req = Request.Builder()
                .url("https://api.github.com/repos/$owner/$repo")
                .header("Accept", "application/vnd.github+json")
                .get()
                .build()
            HttpClients.thirdParty.newCall(req).await().use { resp ->
                if (!resp.isSuccessful) return@use null
                runCatching {
                    json.decodeFromString(GithubRepo.serializer(), resp.bodyText())
                }.getOrNull()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    /** B 站视频封面 / 标题 */
    suspend fun bilibiliVideo(bvid: String): BiliVideo? {
        return try {
            val req = Request.Builder()
                .url("https://api.bilibili.com/x/web-interface/view?bvid=$bvid")
                .header("Referer", "https://www.bilibili.com/")
                .get()
                .build()
            HttpClients.thirdParty.newCall(req).await().use { resp ->
                if (!resp.isSuccessful) return@use null
                runCatching {
                    val root = JSONObject(resp.bodyText())
                    val data = root.optJSONObject("data") ?: return@runCatching null
                    BiliVideo(
                        title = data.optString("title"),
                        cover = data.optString("pic"),
                        owner = data.optJSONObject("owner")?.optString("name").orEmpty()
                    )
                }.getOrNull()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    /** X / Twitter oEmbed，用于显示推文正文 */
    suspend fun tweetEmbed(url: String): TweetEmbed? {
        return try {
            val encoded = java.net.URLEncoder.encode(url, "UTF-8")
            val req = Request.Builder()
                .url("https://publish.twitter.com/oembed?omit_script=1&dnt=true&url=$encoded")
                .get()
                .build()
            HttpClients.thirdParty.newCall(req).await().use { resp ->
                if (!resp.isSuccessful) return@use null
                runCatching {
                    val root = JSONObject(resp.bodyText())
                    val html = root.optString("html")
                    val text = android.text.Html.fromHtml(
                        html,
                        android.text.Html.FROM_HTML_MODE_LEGACY
                    ).toString().replace(Regex("""\s+"""), " ").trim()
                    TweetEmbed(
                        authorName = root.optString("author_name"),
                        text = text,
                        url = root.optString("url").ifBlank { url }
                    )
                }.getOrNull()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }
}
