@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class
)

package top.saltfish.ech0.ui.common

import top.saltfish.ech0.ui.events.ExportImageBus
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.net.HttpClients
import java.io.File

/** 单条说说导出为图片：当前首版只做单卡片（文字 + 最多 4 张图 + 标签） */
data class ExportPost(
    val content: String,
    val username: String,
    val createdAt: Long,
    val imageUrls: List<String>,
    val tags: List<String>,
    val siteName: String,
    val sourceUrl: String = "",
    val privatePost: Boolean = false
)

private const val EXPORT_TEXT_LIMIT = 700
private const val EXPORT_IMAGE_LIMIT = 4

private val exportMdImagePattern = Regex("""!\[[^\]]*\]\([^)\s]+(?:\s+"[^"]*")?\)""")

private val ExportPaperTop = Color(0xFFFDFAF3)
private val ExportPaperBottom = Color(0xFFF3E9D6)
private val ExportInk = Color(0xFF2A231B)
private val ExportInkSoft = Color(0xFF7A6A56)
private val ExportAccent = Color(0xFF9B4A2F)
private val ExportFrame = Color(0xFFD8C6A8)

/** 由 Echo 构造导出数据；baseUrl 用于友链实例，siteName 显示在底部落款 */
fun exportPostOf(
    echo: Echo,
    baseUrl: String = "",
    siteName: String = Ech0Store.current.serverName.ifBlank { "Ech0" },
    sourceName: String? = null
): ExportPost {
    val images = if (baseUrl.isBlank()) {
        imageUrlsOf(echo.echo_files)
    } else {
        imageUrlsOf(echo.echo_files, baseUrl)
    }
    val sourceBase = baseUrl.ifBlank { Ech0Api.base() }.trimEnd('/')
    val sourceUrl = if (sourceBase.isNotBlank() && echo.id.isNotBlank()) {
        "$sourceBase/echo/${echo.id}"
    } else {
        ""
    }
    return ExportPost(
        content = echo.content,
        username = echo.username.ifBlank { "匿名" },
        createdAt = echo.created_at,
        imageUrls = images,
        tags = echo.tags.map { it.name }.filter { it.isNotBlank() },
        siteName = sourceName?.takeIf { it.isNotBlank() } ?: siteName.ifBlank { "Ech0" },
        sourceUrl = sourceUrl,
        privatePost = echo.private
    )
}

@Composable
fun ExportImageHost() {
    val post = ExportImageBus.pending ?: return
    ExportImageSheet(post = post, onDismiss = { ExportImageBus.dismiss() })
}

@Composable
private fun ExportImageSheet(post: ExportPost, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var bitmaps by remember(post) { mutableStateOf<List<ImageBitmap?>>(emptyList()) }
    var loading by remember(post) { mutableStateOf(post.imageUrls.isNotEmpty()) }
    var busy by remember { mutableStateOf(false) }
    var status by remember(post) { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(post) {
        if (post.imageUrls.isNotEmpty()) {
            loading = true
            bitmaps = withContext(Dispatchers.IO) {
                post.imageUrls.take(EXPORT_IMAGE_LIMIT).map { url ->
                    loadExportBitmap(url)?.asImageBitmap()
                }
            }
            loading = false
        } else {
            bitmaps = emptyList()
            loading = false
        }
    }

    val graphicsLayer = rememberGraphicsLayer()
    val truncated = post.content.length > EXPORT_TEXT_LIMIT || post.imageUrls.size > EXPORT_IMAGE_LIMIT

    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("导出为图片", style = MaterialTheme.typography.titleMediumEmphasized)
                    Text(
                        if (truncated) {
                            "纸面卡片 · 长文截取前 $EXPORT_TEXT_LIMIT 字、最多 $EXPORT_IMAGE_LIMIT 张图"
                        } else {
                            "纸面卡片 · 可保存到相册或分享给朋友"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onDismiss, enabled = !busy) { Text("关闭") }
            }
            Spacer(Modifier.height(12.dp))

            if (loading) {
                Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LoadingIndicator(modifier = Modifier.size(34.dp))
                        Text(
                            "正在准备图片…",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // 预览与导出共用同一张卡片：固定 360dp / 2.5x 输出 900px 宽的 PNG
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CompositionLocalProvider(LocalDensity provides Density(2.5f, fontScale = 1f)) {
                        Box(
                            Modifier
                                .width(360.dp)
                                .drawWithContent {
                                    graphicsLayer.record { this@drawWithContent.drawContent() }
                                    drawLayer(graphicsLayer)
                                }
                        ) {
                            ExportCard(post = post, bitmaps = bitmaps)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            status?.let { (message, isError) ->
                Text(
                    message,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            status = null
                            try {
                                val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                val msg = saveExportBitmap(context, bitmap)
                                status = msg to !msg.startsWith("已保存")
                            } catch (e: Exception) {
                                status = ("保存失败：${e.message ?: "未知错误"}") to true
                            }
                            busy = false
                        }
                    },
                    enabled = !loading && !busy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("保存到相册")
                }
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            status = null
                            try {
                                val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                val err = shareExportBitmap(context, bitmap)
                                if (err != null) status = err to true
                            } catch (e: Exception) {
                                status = ("分享失败：${e.message ?: "未知错误"}") to true
                            }
                            busy = false
                        }
                    },
                    enabled = !loading && !busy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("分享图片")
                }
            }
        }
    }
}

/** 导出卡片本体：纸底 + 细边框 + 衬线正文 + 配图 + 标签 + 底部来源落款 */
@Composable
private fun ExportCard(post: ExportPost, bitmaps: List<ImageBitmap?>) {
    val images = remember(bitmaps) { bitmaps.filterNotNull().take(EXPORT_IMAGE_LIMIT) }
    val content = remember(post.content) {
        exportCardContent(post.content).ifBlank { "（图片说说）" }
    }
    val date = remember(post.createdAt) {
        runCatching { formatDateTime(post.createdAt) }.getOrDefault("")
    }
    val scheme = lightColorScheme(
        primary = ExportAccent,
        onPrimary = Color.White,
        background = ExportPaperTop,
        onBackground = ExportInk,
        surface = ExportPaperTop,
        onSurface = ExportInk,
        onSurfaceVariant = ExportInkSoft,
        surfaceContainerLow = Color(0xFFF8F1E4),
        surfaceContainer = Color(0xFFF3EADB),
        surfaceContainerHigh = Color(0xFFEFE3CF),
        surfaceContainerHighest = Color(0xFFEADDC7),
        surfaceContainerLowest = Color(0xFFFDFBF6),
        outlineVariant = ExportFrame
    )
    MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography) {
        Box(
            Modifier
                .width(360.dp)
                .background(Brush.verticalGradient(listOf(ExportPaperTop, ExportPaperBottom)))
        ) {
            Canvas(Modifier.matchParentSize()) { drawPaperFrame() }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 34.dp)
                    .padding(top = 38.dp, bottom = 34.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEADCC4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            post.username.firstOrNull()?.uppercase() ?: "E",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = ExportInk
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            post.username,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = ExportInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            date,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                            color = ExportInkSoft
                        )
                    }
                    if (post.privatePost) {
                        Text(
                            "私密",
                            style = MaterialTheme.typography.labelSmall,
                            color = ExportInkSoft
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = ExportFrame.copy(alpha = 0.75f))
                Spacer(Modifier.height(16.dp))
                MarkdownText(
                    markdown = content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = ExportInk
                    )
                )
                if (images.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    ExportImages(images)
                }
                if (post.tags.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        post.tags.take(8).forEach { tag ->
                            Text(
                                "#$tag",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Serif),
                                color = ExportAccent
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = ExportFrame.copy(alpha = 0.75f))
                Spacer(Modifier.height(12.dp))
                Text(
                    "来自 ${post.siteName}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = ExportInkSoft,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (post.sourceUrl.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        post.sourceUrl,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.2.sp,
                            fontSize = 9.sp
                        ),
                        color = ExportInkSoft.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportImages(images: List<ImageBitmap>) {
    if (images.size == 1) {
        val ratio = (images[0].width.toFloat() / images[0].height.toFloat()).coerceIn(0.75f, 1.6f)
        Image(
            bitmap = images[0],
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .clip(RoundedCornerShape(10.dp))
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        images.chunked(2).forEach { rowImages ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowImages.forEach { bitmap ->
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                if (rowImages.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

private fun DrawScope.drawPaperFrame() {
    val inset = 12.dp.toPx()
    val stroke = 1.dp.toPx()
    drawRect(
        color = ExportFrame,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        style = Stroke(width = stroke)
    )
    val corner = 6.dp.toPx()
    val cornerStroke = 1.2.dp.toPx()
    listOf(
        Offset(inset, inset),
        Offset(size.width - inset - corner, inset),
        Offset(inset, size.height - inset - corner),
        Offset(size.width - inset - corner, size.height - inset - corner)
    ).forEach { topLeft ->
        drawRect(
            color = ExportFrame,
            topLeft = topLeft,
            size = Size(corner, corner),
            style = Stroke(width = cornerStroke)
        )
    }
}

/** 去掉 Markdown 图片语法（图片由 echo_files 单独渲染），并按首版限制截断正文 */
private fun exportCardContent(raw: String): String {
    val cleaned = exportMdImagePattern.replace(raw, "").trim()
    return if (cleaned.length > EXPORT_TEXT_LIMIT) {
        cleaned.take(EXPORT_TEXT_LIMIT).trimEnd() + "\n……"
    } else {
        cleaned
    }
}

private fun loadExportBitmap(url: String): Bitmap? = runCatching {
    val request = Request.Builder().url(url).build()
    val bytes = HttpClients.image.newCall(request).execute().use { response ->
        if (!response.isSuccessful) null else response.body?.bytes()
    } ?: return@runCatching null
    decodeExportBitmap(bytes)
}.getOrNull()

private fun decodeExportBitmap(bytes: ByteArray): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
    var sample = 1
    while (maxSide / sample > 1400) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

private suspend fun saveExportBitmap(context: Context, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
    runCatching {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "ech0_card_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Ech0")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@runCatching "无法写入相册"
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } ?: return@runCatching "无法写入相册"
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        "已保存到相册"
    }.getOrElse { "保存失败：${it.message ?: "未知错误"}" }
}

private suspend fun shareExportBitmap(context: Context, bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "ech0_card_${System.currentTimeMillis()}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(Intent.createChooser(intent, "分享图片"))
        }
        null
    }.getOrElse { "分享失败：${it.message ?: "未知错误"}" }
}
