package com.par9uet.jm.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.par9uet.jm.data.models.User
import com.par9uet.jm.store.RemoteSettingManager
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.ExpandableContent
import com.par9uet.jm.ui.screens.tabScreen.LocalTabBottomContentPadding
import com.par9uet.jm.ui.screens.tabScreen.LocalTabHeader
import com.par9uet.jm.ui.theme.AppSpacing
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.tabular
import com.par9uet.jm.ui.viewModel.UserViewModel
import kotlinx.coroutines.launch
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
private fun MenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit = {},
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = MaterialTheme.colorScheme.onSurface,
            leadingIconColor = tint,
            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        leadingContent = {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(10.dp),
                color = containerColor,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = tint
                    )
                }
            }
        },
        headlineContent = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}

@Composable
private fun DataItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.tabular,
            fontWeight = FontWeight.W700,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ExtendedTheme.colors.textTertiary
        )
    }
}

private fun randomMaskedUsername(): String =
    (1..10).map { "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".random() }.joinToString("")

@Composable
private fun UserHeader(
    user: User,
    imgHost: String
) {
    val progress = if (user.nextLevelExp > 0) {
        (user.currentLevelExp.toFloat() / user.nextLevelExp.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val hairline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
    var usernameHidden by rememberSaveable(user.username) { mutableStateOf(false) }
    var maskedUsername by rememberSaveable(user.username) { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, hairline),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatarModel = if (user.avatar.startsWith("http://", ignoreCase = true) ||
                    user.avatar.startsWith("https://", ignoreCase = true)
                ) {
                    user.avatar
                } else if (user.avatar.isNotBlank()) {
                    "$imgHost/media/users/${user.avatar}"
                } else {
                    null
                }
                AsyncImage(
                    model = avatarModel,
                    contentDescription = if (usernameHidden) "用户头像" else "${user.username}的头像",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (usernameHidden) maskedUsername else user.username,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .then(if (usernameHidden) Modifier.blur(8.dp) else Modifier),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.W700,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            onClick = {
                                if (!usernameHidden) maskedUsername = randomMaskedUsername()
                                usernameHidden = !usernameHidden
                            }
                        ) {
                            Icon(
                                imageVector = if (usernameHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (usernameHidden) "显示用户名" else "隐藏用户名",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Lv.${user.level} ${user.levelName} · 经验 ${user.currentLevelExp}/${user.nextLevelExp}",
                        style = MaterialTheme.typography.bodySmall.tabular,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataItem(
                    label = "经验",
                    value = "${user.currentLevelExp}/${user.nextLevelExp}",
                    modifier = Modifier.weight(1f)
                )
                DataItem(
                    label = "等级",
                    value = "Lv.${user.level}",
                    modifier = Modifier.weight(1f)
                )
                DataItem(
                    label = "金币",
                    value = "${user.jCoin}",
                    modifier = Modifier.weight(1f)
                )
                DataItem(
                    label = "收藏",
                    value = "${user.currentCollectCount}/${user.maxCollectCount}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LoginHeader(onLogin: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Text(
                text = "登录后同步收藏、历史和签到",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilledTonalButton(onClick = onLogin) {
                Text("点击登录", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun MenuGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            modifier = Modifier.padding(horizontal = 4.dp),
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.W700,
            color = ExtendedTheme.colors.textTertiary
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
fun UserScreen(
    userManager: UserManager = getKoin().get(),
    remoteSettingManager: RemoteSettingManager = getKoin().get(),
    userViewModel: UserViewModel = koinActivityViewModel()
) {
    val coroutineScope = rememberCoroutineScope()
    val userState by userManager.userState.collectAsStateWithLifecycle()
    val isLogin by userManager.isLoginState.collectAsStateWithLifecycle()
    val remoteSetting by remoteSettingManager.remoteSettingState.collectAsStateWithLifecycle()
    val mainNavController = LocalMainNavController.current
    val bottomClearance = LocalTabBottomContentPadding.current
    val motion = LocalAppMotion.current
    var showLogoutConfirm by remember { mutableStateOf(false) }

    fun checkLoginThenDo(onDo: () -> Unit) {
        if (!isLogin) {
            mainNavController.navigate("login")
            return
        }
        onDo()
    }

    PullToRefreshBox(
        isRefreshing = userState.isLoading,
        state = rememberPullToRefreshState(),
        onRefresh = {
            val user = userState.data
            if (isLogin && user != null) {
                coroutineScope.launch {
                    userManager.autoLogin(user.username, user.password)
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = AppSpacing.lg,
                    end = AppSpacing.lg,
                    top = 8.dp,
                    bottom = AppSpacing.lg + bottomClearance,
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)
        ) {
            LocalTabHeader.current?.invoke()
            val user = userState.data
            AnimatedContent(
                targetState = isLogin && user != null,
                transitionSpec = { motion.contentCrossfade() },
                label = "userHeader",
            ) { loggedIn ->
                if (loggedIn && user != null) {
                    UserHeader(
                        user = user,
                        imgHost = remoteSetting.imgHost
                    )
                } else {
                    LoginHeader {
                        mainNavController.navigate("login")
                    }
                }
            }

            MenuGroup(title = "我的内容") {
                MenuItem(
                    icon = Icons.Default.Download,
                    label = "下载中心",
                    onClick = { mainNavController.navigate("download") }
                )
                MenuItem(
                    icon = Icons.Default.Bookmarks,
                    label = "我的收藏",
                    onClick = {
                        checkLoginThenDo { mainNavController.navigate("userCollectComic") }
                    }
                )
                MenuItem(
                    icon = Icons.Default.History,
                    label = "历史观看",
                    onClick = {
                        checkLoginThenDo { mainNavController.navigate("userHistoryComic") }
                    }
                )
                MenuItem(
                    icon = Icons.AutoMirrored.Filled.Comment,
                    label = "我的评论",
                    onClick = {
                        checkLoginThenDo { mainNavController.navigate("userHistoryComment") }
                    }
                )
                MenuItem(
                    icon = Icons.Default.CalendarMonth,
                    label = "签到",
                    onClick = {
                        checkLoginThenDo { mainNavController.navigate("sign") }
                    }
                )
            }

            MenuGroup(title = "应用") {
                MenuItem(
                    icon = Icons.Default.Settings,
                    label = "设置",
                    onClick = { mainNavController.navigate("appLocalSetting") }
                )
                MenuItem(
                    icon = Icons.Default.Info,
                    label = "关于",
                    onClick = { mainNavController.navigate("about") }
                )
                ExpandableContent(visible = isLogin) {
                    MenuItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        label = "退出登录",
                        tint = MaterialTheme.colorScheme.error,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        onClick = { showLogoutConfirm = true }
                    )
                }
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("退出登录") },
            text = { Text("确定要退出当前账号吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    userViewModel.logout()
                }) { Text("退出登录") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("取消") }
            }
        )
    }
}
