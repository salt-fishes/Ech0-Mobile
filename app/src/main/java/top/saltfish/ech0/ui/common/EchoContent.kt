package top.saltfish.ech0.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.Tag

/**
 * 说说正文内容区：正文 Markdown → 图片网格 → 扩展卡片 → 标签。
 * 首页卡片、友链卡片、详情页共用同一套渲染与间距规则；
 * 头部（头像/来源/时间）与底部操作行由各自页面负责。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EchoContent(
    echo: Echo,
    modifier: Modifier = Modifier,
    baseUrl: String = "",
    markdownStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
    collapsible: Boolean = true,
    blockSpacing: Dp = 10.dp,
    trailingSpacing: Dp = 0.dp,
    tagLimit: Int? = 4,
    onTagClick: ((Tag) -> Unit)? = null,
    showExtension: Boolean = true,
    metingSourceBase: String? = null,
    imageModifier: @Composable (Int) -> Modifier = { Modifier },
    onImageClick: (Int, List<Rect?>) -> Unit = { _, _ -> }
) {
    var shown = false
    Column(modifier.fillMaxWidth()) {
        if (echo.content.isNotBlank()) {
            MarkdownText(
                markdown = echo.content,
                style = markdownStyle,
                baseUrl = baseUrl,
                collapsible = collapsible
            )
            shown = true
        }
        if (echo.echo_files.isNotEmpty()) {
            if (shown) Spacer(Modifier.height(blockSpacing))
            MediaGrid(
                files = echo.echo_files,
                layout = echo.layout,
                baseUrl = baseUrl,
                imageModifier = imageModifier,
                onImageClick = onImageClick
            )
            shown = true
        }
        if (showExtension && (echo.extension != null || echo.content.contains("http"))) {
            if (shown) Spacer(Modifier.height(blockSpacing))
            EchoExtensionCard(echo, metingSourceBase = metingSourceBase)
            shown = true
        }
        if (echo.tags.isNotEmpty()) {
            if (shown) Spacer(Modifier.height(blockSpacing))
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tags = if (tagLimit != null) echo.tags.take(tagLimit) else echo.tags
                tags.forEach { tag ->
                    if (onTagClick != null) {
                        TagChip(tag.name) { onTagClick(tag) }
                    } else {
                        TagChip(tag.name)
                    }
                }
                if (tagLimit != null && echo.tags.size > tagLimit) {
                    Text(
                        "+${echo.tags.size - tagLimit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                    )
                }
            }
            shown = true
        }
        if (shown && trailingSpacing > 0.dp) {
            Spacer(Modifier.height(trailingSpacing))
        }
    }
}
