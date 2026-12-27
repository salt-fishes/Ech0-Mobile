@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)

package top.saltfish.ech0.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.saltfish.ech0.MainActivity
import top.saltfish.ech0.SharePayload
import top.saltfish.ech0.BuildConfig
import top.saltfish.ech0.data.AppRelease
import top.saltfish.ech0.data.DefaultGitHubRepo
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.data.UpdateChecker
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.repo.ContentBus
import top.saltfish.ech0.data.repo.SiteStore
import top.saltfish.ech0.ui.common.AppBackground
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.Ech0Theme
import top.saltfish.ech0.ui.common.ExportImageHost
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ImageViewerHost
import top.saltfish.ech0.ui.common.LaunchSession
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.LocalSharedTransitionScope
import top.saltfish.ech0.ui.common.LocalSharedVisibilityScope
import top.saltfish.ech0.ui.common.M3Easing
import top.saltfish.ech0.ui.common.PublishProgress
import top.saltfish.ech0.ui.common.PublishProgressState
import top.saltfish.ech0.ui.common.WebScreen
import top.saltfish.ech0.data.userMessage
import top.saltfish.ech0.ui.events.ComposerBus
import top.saltfish.ech0.ui.composer.ComposerSheet
import top.saltfish.ech0.ui.detail.DetailScreen
import top.saltfish.ech0.ui.events.TimelineTagBus
import top.saltfish.ech0.ui.discover.DiscoverScreen
import top.saltfish.ech0.ui.hub.HubScreen
import top.saltfish.ech0.ui.me.AppReleaseSheet
import top.saltfish.ech0.ui.me.MeScreen
import top.saltfish.ech0.ui.timeline.TimelineScreen

/** 覆盖层页面（导航栏隐藏，独立返回） */
sealed interface Overlay {
    data class Detail(val echoId: String) : Overlay
    data class RemoteDetail(val sourceUrl: String, val echoId: String) : Overlay
    data object Login : Overlay
    data object Setup : Overlay
    data object Settings : Overlay
    data object AccountSettings : Overlay
    data object Zen : Overlay
    data object About : Overlay
    data object Drafts : Overlay
    data object Queue : Overlay
    data class Web(val url: String) : Overlay
}

class AppNav(
    val openDetail: (String) -> Unit,
    val openRemoteDetail: (String, String) -> Unit,
    val openLogin: () -> Unit,
    val openSetup: () -> Unit,
    val openSettings: () -> Unit,
    val openAccountSettings: () -> Unit,
    val openZen: () -> Unit,
    val openAbout: () -> Unit,
    val openDrafts: () -> Unit,
    val openQueue: () -> Unit,
    /** 从发现页标签跳到时间线并筛选 */
    val openTag: (Tag) -> Unit,
    /** 带校验的发布入口：未配置→连接引导；未登录/无发布权限→登录提示；有权限→编辑器 */
    val openComposer: () -> Unit
)

/** 站点品牌信息（logo），供时间线页头使用 */
object Branding {
    var logoUrl by androidx.compose.runtime.mutableStateOf<String?>(null)
}
