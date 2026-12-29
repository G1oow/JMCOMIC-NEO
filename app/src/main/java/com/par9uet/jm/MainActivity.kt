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
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import com.par9uet.jm.ui.theme.AppTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.rememberAppMotionPolicy
import com.par9uet.jm.utils.EXTRA_UPDATE_SAVED_PATH
import com.par9uet.jm.utils.VolumeKeyPageTurnDispatcher
import com.par9uet.jm.utils.installApk

class MainActivity : FragmentActivity() {
    private var privacyCover: View? = null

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

        installFromNotification(intent)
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
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        installFromNotification(intent)
    }

    /**
     * 「更新包已下载完成」通知点进来时直接拉起安装器。
     *
     * 之前通知里塞的 path extra 没人消费，点通知只会打开首页；这里按路径直接安装，
     * 不依赖检查更新页的内存状态（进程被杀后下载状态就没了）。
     */
    private fun installFromNotification(intent: Intent?) {
        val savedPath = intent?.getStringExtra(EXTRA_UPDATE_SAVED_PATH).orEmpty()
        if (savedPath.isBlank()) return
        intent?.removeExtra(EXTRA_UPDATE_SAVED_PATH)
        installApk(this, savedPath)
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
