package com.par9uet.jm

import android.Manifest
import android.graphics.Color
import android.view.KeyEvent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import com.par9uet.jm.store.AppUpdateDownloadManager
import com.par9uet.jm.store.AppUpdateInstallCoordinator
import com.par9uet.jm.store.AppUpdateManager
import com.par9uet.jm.ui.theme.AppTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.rememberAppMotionPolicy
import com.par9uet.jm.utils.EXTRA_NAVIGATE_ROUTE
import com.par9uet.jm.utils.EXTRA_UPDATE_SAVED_PATH
import com.par9uet.jm.utils.VolumeKeyPageTurnDispatcher
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MainActivity : FragmentActivity(), KoinComponent {
    private val installCoordinator: AppUpdateInstallCoordinator by inject()
    private val downloadManager: AppUpdateDownloadManager by inject()
    private val appUpdateManager: AppUpdateManager by inject()

    private var privacyCover: View? = null
    private var pendingNotificationInstallPath: String? = null

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (VolumeKeyPageTurnDispatcher.handle(event)) return true
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (VolumeKeyPageTurnDispatcher.handle(event)) return true
        return super.onKeyUp(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 先消费通知 extra（包括旧版本通知残留的路由 extra），避免 onCreate 未到前台直接拉起安装器或重建重复触发。
        consumeNotificationInstallExtra(intent, allowInstall = savedInstanceState == null)
        // Keep task previews and screenshots from exposing the last visible page.
        // 不用 setRecentsScreenshotEnabled(false) 替代：它只关闭最近任务截图，不阻止截屏 / 录屏。
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            // 动效策略在 AppTheme 之外提供，主题层切换配色时才能读到系统动画缩放
            CompositionLocalProvider(
                LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
                LocalAppMotion provides rememberAppMotionPolicy(),
            ) {
                AppTheme {
                    App()
                }
            }
        }
        // 去重与后台判定在单例 installCoordinator 中完成，Activity 重建或离开重进页面不会重复自动安装。
        lifecycleScope.launch {
            downloadManager.state.collect { state ->
                installCoordinator.onDownloadStateChanged(this@MainActivity, state) {
                    appUpdateManager.dismissPrompt()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeNotificationInstallExtra(intent, allowInstall = true)
        flushNotificationInstallIfResumed()
    }

    private fun consumeNotificationInstallExtra(intent: Intent?, allowInstall: Boolean) {
        if (intent == null) return
        val savedPath = intent.getStringExtra(EXTRA_UPDATE_SAVED_PATH).orEmpty()
        intent.removeExtra(EXTRA_UPDATE_SAVED_PATH)
        // 兼容升级前已发出的旧通知：同时清掉跳检查更新页的路由 extra，防止取消安装后二次弹窗。
        intent.removeExtra(EXTRA_NAVIGATE_ROUTE)
        if (allowInstall && savedPath.isNotBlank()) {
            pendingNotificationInstallPath = savedPath
        }
    }

    private fun flushNotificationInstallIfResumed() {
        // onPostResume 执行时 LifecycleRegistry 可能尚未派发 RESUMED（在 onActivityPostResumed 中派发），
        // 因此只依据协调器在 onPostResume/onPause 中维护的 isHostResumed 判断可交互态。
        if (!installCoordinator.isHostResumed) return
        val savedPath = pendingNotificationInstallPath ?: return
        pendingNotificationInstallPath = null
        installCoordinator.requestInstall(this, savedPath)
    }

    override fun onPause() {
        installCoordinator.onHostPause()
        super.onPause()
    }

    override fun onPostResume() {
        super.onPostResume()
        val resumedFlow = installCoordinator.onHostResume(this)
        if (!resumedFlow) {
            flushNotificationInstallIfResumed()
        }
    }

    override fun onStop() {
        // 延迟到 onStop 再加黑遮罩：预测性返回回桌面时系统用窗口快照播放过渡动画，
        // 在 onPause / onUserLeaveHint 立刻盖黑会让动画变成黑屏 / 闪黑；onStop 时窗口已
        // 离开前台，遮罩仍能挡住最近任务里的实时缩略图。
        coverAppWhenLeavingForeground()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        removeAppPrivacyCover()
    }

    override fun onDestroy() {
        removeAppPrivacyCover()
        super.onDestroy()
    }

    private fun coverAppWhenLeavingForeground() {
        val decorView = window.decorView as? ViewGroup ?: return
        if (privacyCover?.parent === decorView) return

        val cover = View(this).apply {
            setBackgroundColor(Color.BLACK)
            isClickable = true
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        decorView.addView(
            cover,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )
        cover.bringToFront()
        decorView.invalidate()
        privacyCover = cover
    }

    private fun removeAppPrivacyCover() {
        privacyCover?.let { cover ->
            (cover.parent as? ViewGroup)?.removeView(cover)
        }
        privacyCover = null
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1001
        )
    }
}
