package top.saltfish.ech0.ui.events

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.publish.DraftPayload
import top.saltfish.ech0.ui.common.ExportPost

/**
 * UI 一次性事件 / 跨页面请求的统一入口。
 * 数据同步仍走 data/repo/ContentBus 与 publish/PublishBus，这里只放「从 A 页面请求 B 页面做一件事」。
 */

/** 发现页标签 → 时间线筛选的一次性通道 */
object TimelineTagBus {
    var pending: Tag? = null
}

/** 从卡片评论按钮进入详情时，请求自动聚焦评论输入框；key 区分本站与友链实例 */
object CommentFocusBus {
    private var pendingKey: String? = null

    fun request(key: String) {
        pendingKey = key
    }

    fun consume(key: String): Boolean {
        val pending = pendingKey
        if (pending != null) pendingKey = null
        return pending == key
    }
}

/** 全屏图片查看请求：origins 为每个缩略图在根布局中的位置，用于自定义放大转场 */
data class ImageViewerRequest(
    val urls: List<String>,
    val initialIndex: Int = 0,
    val keys: List<String?> = emptyList(),
    val origins: List<Rect?> = emptyList(),
    val aspects: List<Float?> = emptyList()
)

/** 全局图片查看器入口：根布局用同一 composition 的 hero overlay 完成放大，避免页面重建 */
object ImageViewerBus {
    private val state = mutableStateOf<ImageViewerRequest?>(null)
    val request: ImageViewerRequest? get() = state.value

    fun open(
        urls: List<String>,
        initialIndex: Int,
        keys: List<String?> = emptyList(),
        origins: List<Rect?> = emptyList(),
        aspects: List<Float?> = emptyList()
    ) {
        if (urls.isEmpty()) return
        state.value = ImageViewerRequest(
            urls = urls,
            initialIndex = initialIndex.coerceIn(0, urls.lastIndex),
            keys = keys,
            origins = origins,
            aspects = aspects
        )
    }

    fun close() {
        state.value = null
    }
}

/** 导出图片请求，由根布局的 ExportImageHost 统一渲染 */
object ExportImageBus {
    var pending by mutableStateOf<ExportPost?>(null)
        private set

    fun open(post: ExportPost) {
        pending = post
    }

    fun dismiss() {
        pending = null
    }
}

/** 编辑器一次性请求：恢复草稿 / 编辑已有说说 */
object ComposerBus {
    var restoreDraft: DraftPayload? = null
    var editEcho: Echo? = null
}
