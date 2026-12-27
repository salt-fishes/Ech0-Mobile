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
import top.saltfish.ech0.data.api.ApiCore.uploadClient
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object MediaApi {

    /** multipart 上传；onProgress 0f..1f */
    suspend fun uploadFile(
        file: File,
        contentType: String,
        category: String,
        onProgress: (Float) -> Unit = {}
    ): FileDto {
        requireBase()
        val media = contentType.toMediaType()
        val body = object : RequestBody() {
            override fun contentType() = media
            override fun contentLength() = file.length()
            override fun writeTo(sink: okio.BufferedSink) {
                val total = contentLength().coerceAtLeast(1)
                var sent = 0L
                file.inputStream().use { input ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        sink.write(buf, 0, n)
                        sent += n
                        onProgress(sent.toFloat() / total)
                    }
                }
            }
        }
        val multipart = okhttp3.MultipartBody.Builder()
            .setType(okhttp3.MultipartBody.FORM)
            .addFormDataPart("file", file.name, body)
            .addFormDataPart("category", category)
            .addFormDataPart("storage_type", "local")
            .build()
        val req = Request.Builder().url(base() + "/api/files/upload").post(multipart).build()
        return uploadClient.newCall(req).await().use { resp ->
            val text = resp.bodyText()
            if (!resp.isSuccessful) {
                val errCode = runCatching { JSONObject(text).optString("error_code") }.getOrDefault("")
                val errMsg = runCatching { JSONObject(text).optString("msg") }.getOrDefault("")
                throw ApiException(
                    errCode.ifBlank { "HTTP_${resp.code}" },
                    errMsg.ifBlank { "上传失败 (${resp.code})" },
                    resp.code
                )
            }
            val env = json.decodeFromString(Envelope.serializer(FileDto.serializer()), text)
            if (env.code != 1) throw ApiException(env.error_code, env.msg.ifBlank { "上传失败" }, resp.code)
            env.data ?: throw ApiException("EMPTY_DATA", "上传响应为空", resp.code)
        }
    }

    /** 登记外链图片（不搬运字节），返回可用 file_id；content_type 等元信息用于服务端正确识别文件 */
    suspend fun registerExternalImage(
        url: String,
        contentType: String? = null,
        name: String? = null,
        width: Int? = null,
        height: Int? = null
    ): FileDto {
        requireBase()
        val dto = json.encodeToString(
            ExternalFileDto.serializer(),
            ExternalFileDto(
                url = url,
                content_type = contentType,
                category = "image",
                width = width,
                height = height,
                name = name
            )
        )
        return execute(
            FileDto.serializer(),
            Request.Builder().url(base() + "/api/files/external").post(jsonBody(dto)).build()
        )
    }

    /** 删除刚上传但最终没有使用的文件；已发布帖子的附件只解除关系，不调用这里 */
    suspend fun deleteFile(id: String) {
        requireBase()
        executeUnit(Request.Builder().url(base() + "/api/file/$id").delete().build())
    }
}
