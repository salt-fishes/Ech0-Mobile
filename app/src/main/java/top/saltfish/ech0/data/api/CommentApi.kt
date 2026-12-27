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
import top.saltfish.ech0.data.api.ApiCore.json
import top.saltfish.ech0.data.api.ApiCore.jsonBody
import top.saltfish.ech0.data.api.ApiCore.requireBase
import top.saltfish.ech0.data.api.ApiCore.solveCaptchaAt
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object CommentApi {

    suspend fun commentsForm(echoId: String): FormMeta {
        requireBase()
        return execute(
            FormMeta.serializer(),
            Request.Builder().url(base() + "/api/comments/form?echo_id=$echoId").get().build()
        )
    }

    suspend fun comments(echoId: String): List<PublicComment> {
        requireBase()
        return execute(
            ListSerializer(PublicComment.serializer()),
            Request.Builder().url(base() + "/api/comments?echo_id=$echoId").get().build()
        )
    }

    suspend fun postComment(dto: CreateCommentDto): CommentResult {
        requireBase()
        return execute(
            CommentResult.serializer(),
            Request.Builder().url(base() + "/api/comments")
                .post(jsonBody(json.encodeToString(CreateCommentDto.serializer(), dto))).build()
        )
    }

    /** gocap PoW：challenge → 本地算 nonce → redeem 换 captcha_token */
    suspend fun solveCaptcha(endpoint: String): String = solveCaptchaAt(base(), endpoint)
}
