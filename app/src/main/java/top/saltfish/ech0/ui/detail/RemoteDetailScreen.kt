package top.saltfish.ech0.ui.detail

import androidx.compose.runtime.Composable
import top.saltfish.ech0.data.repo.EchoDetailTarget

/** 友链远端说说详情入口：共用界面见 EchoDetailScreen */
@Composable
fun RemoteDetailScreen(
    sourceUrl: String,
    echoId: String,
    onClose: () -> Unit
) {
    EchoDetailScreen(
        target = EchoDetailTarget.Remote(sourceUrl, echoId),
        onClose = onClose
    )
}
