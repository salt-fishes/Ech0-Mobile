package top.saltfish.ech0.ui.detail

import androidx.compose.runtime.Composable
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.repo.EchoDetailTarget

/** 本站说说详情入口：共用界面见 EchoDetailScreen */
@Composable
fun DetailScreen(
    echoId: String,
    onClose: () -> Unit,
    onEdit: (Echo) -> Unit
) {
    EchoDetailScreen(
        target = EchoDetailTarget.Local(echoId),
        onClose = onClose,
        onEdit = onEdit
    )
}
