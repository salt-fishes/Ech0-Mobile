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
import top.saltfish.ech0.data.api.ApiCore.base
import top.saltfish.ech0.data.api.ApiCore.execute
import top.saltfish.ech0.data.api.ApiCore.executeUnit
import top.saltfish.ech0.data.api.ApiCore.json
import top.saltfish.ech0.data.api.ApiCore.jsonBody
import top.saltfish.ech0.data.api.ApiCore.requireBase
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object EchoApi {

    suspend fun queryEchos(query: EchoQueryDto): PageResult<Echo> {
        requireBase()
        val body = json.encodeToString(EchoQueryDto.serializer(), query)
        return execute(
            PageResult.serializer(Echo.serializer()),
            Request.Builder().url(base() + "/api/echo/query").post(jsonBody(body)).build()
        )
    }

    suspend fun echoById(id: String): Echo {
        requireBase()
        return execute(Echo.serializer(), Request.Builder().url(base() + "/api/echo/$id").get().build())
    }

    suspend fun todayEchos(): List<Echo> {
        requireBase()
        return execute(
            ListSerializer(Echo.serializer()),
            Request.Builder().url(base() + "/api/echo/today").get().build()
        )
    }

    suspend fun hotEchos(limit: Int = 5): List<Echo> {
        requireBase()
        return execute(
            ListSerializer(Echo.serializer()),
            Request.Builder().url(base() + "/api/echo/hot?limit=$limit").get().build()
        )
    }

    suspend fun randomEcho(): Echo {
        requireBase()
        return execute(Echo.serializer(), Request.Builder().url(base() + "/api/echo/random").get().build())
    }

    suspend fun onThisDay(): List<Echo> {
        requireBase()
        return execute(
            ListSerializer(Echo.serializer()),
            Request.Builder().url(base() + "/api/echo/onthisday").get().build()
        )
    }

    suspend fun likeEcho(id: String) {
        requireBase()
        executeUnit(Request.Builder().url(base() + "/api/echo/like/$id").put(jsonBody("{}")).build())
    }

    /** 5.9.5+：表情回应（点赞使用 emoji = "like"），返回该帖最新聚合列表 */
    suspend fun addReaction(id: String, emoji: String = "like"): List<ReactionCount> {
        requireBase()
        return execute(
            ListSerializer(ReactionCount.serializer()),
            Request.Builder().url(base() + "/api/echo/$id/reactions/$emoji")
                .put(jsonBody("{}")).build()
        )
    }

    suspend fun removeReaction(id: String, emoji: String = "like"): List<ReactionCount> {
        requireBase()
        return execute(
            ListSerializer(ReactionCount.serializer()),
            Request.Builder().url(base() + "/api/echo/$id/reactions/$emoji")
                .delete().build()
        )
    }

    // ---------- 发布 ----------

    suspend fun createEcho(dto: EchoUpsertDto) {
        requireBase()
        executeUnit(
            Request.Builder().url(base() + "/api/echo")
                .post(jsonBody(json.encodeToString(EchoUpsertDto.serializer(), dto))).build()
        )
    }

    suspend fun updateEcho(dto: EchoUpsertDto) {
        requireBase()
        executeUnit(
            Request.Builder().url(base() + "/api/echo")
                .put(jsonBody(json.encodeToString(EchoUpsertDto.serializer(), dto))).build()
        )
    }

    suspend fun deleteEcho(id: String) {
        requireBase()
        executeUnit(Request.Builder().url(base() + "/api/echo/$id").delete().build())
    }

    // ---------- 标签 ----------

    suspend fun tags(): List<Tag> {
        requireBase()
        return execute(
            ListSerializer(Tag.serializer()),
            Request.Builder().url(base() + "/api/tags").get().build()
        )
    }

    suspend fun createTag(name: String): Tag {
        requireBase()
        val body = json.encodeToString(TagUpsertDto.serializer(), TagUpsertDto(name = name))
        return execute(
            Tag.serializer(),
            Request.Builder().url(base() + "/api/tag").post(jsonBody(body)).build()
        )
    }

    suspend fun deleteTag(id: String) {
        requireBase()
        executeUnit(Request.Builder().url(base() + "/api/tag/$id").delete().build())
    }

    // ---------- 发现 ----------

    suspend fun heatmap(): List<HeatmapDay> {
        requireBase()
        return execute(
            ListSerializer(HeatmapDay.serializer()),
            Request.Builder().url(base() + "/api/heatmap").get().build()
        )
    }
}
