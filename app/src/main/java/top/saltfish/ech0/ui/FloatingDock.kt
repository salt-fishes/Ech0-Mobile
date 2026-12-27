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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.MaterialShapes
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
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.rememberMorphShape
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

@Composable
internal fun FloatingDock(
    selectedTab: Int,
    onSelect: (Int) -> Unit,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 注意：shadow 的 clip 默认值是 elevation>0（=true），会裁掉凸出的 FAB，必须显式 false
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = ContentPadding, vertical = 10.dp)
            .shadow(8.dp, CircleShape, clip = false)
            .background(scheme.surfaceContainerHigh, CircleShape)
            .border(
                BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f)),
                CircleShape
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DockItem(Icons.Filled.Home, "首页", selectedTab == 0) { onSelect(0) }
        DockItem(Icons.Filled.Explore, "发现", selectedTab == 1) { onSelect(1) }
        // 中央发布钮：M3E 形状形变 + 按压旋转；完整放在 dock 内
        val fabInteraction = remember { MutableInteractionSource() }
        val fabPressed by fabInteraction.collectIsPressedAsState()
        val reduceMotion = LocalReduceMotion.current
        val fabMorph by animateFloatAsState(
            targetValue = if (fabPressed && !reduceMotion) 1f else 0f,
            animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "dockFabMorph"
        )
        val fabShape = rememberMorphShape(
            MaterialShapes.Circle,
            MaterialShapes.Cookie9Sided,
            fabMorph
        )
        val fabRotation by animateFloatAsState(
            targetValue = if (fabPressed && !reduceMotion) 45f else 0f,
            animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "dockFabRotation"
        )
        FloatingActionButton(
            onClick = onPublish,
            interactionSource = fabInteraction,
            shape = fabShape,
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            ),
            modifier = Modifier.ech0PressScale(fabInteraction, pressedScale = 0.92f)
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = "写说说",
                modifier = Modifier.graphicsLayer { rotationZ = fabRotation }
            )
        }
        DockItem(Icons.Filled.Link, "友链", selectedTab == 2) { onSelect(2) }
        DockItem(Icons.Filled.Person, "我的", selectedTab == 3) { onSelect(3) }
    }
}

@Composable
internal fun DockItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scheme = MaterialTheme.colorScheme
    val background by animateColorAsState(
        targetValue = if (selected) scheme.primaryContainer else Color.Transparent,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "dockColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "dockContent"
    )
    val shapeProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dockShape"
    )
    val dockShape = rememberMorphShape(MaterialShapes.Circle, MaterialShapes.Pill, shapeProgress)
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else if (pressed && !reduceMotion) 0.9f else 1f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dockIcon"
    )
    // 超大字号下隐藏文字标签，避免窄 dock 内竖排/裁切；图标仍带 contentDescription
    val showLabel = LocalDensity.current.fontScale < 1.5f

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = dockShape,
        color = background,
        contentColor = contentColor,
        modifier = Modifier
            .ech0PressScale(interactionSource, pressedScale = 0.94f)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
    ) {
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            if (showLabel) {
                Text(
                    label,
                    style = if (selected) MaterialTheme.typography.labelSmallEmphasized
                    else MaterialTheme.typography.labelSmall,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ---------- 首启连接引导 ----------
