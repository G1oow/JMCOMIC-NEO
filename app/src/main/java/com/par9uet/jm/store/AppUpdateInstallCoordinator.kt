package com.par9uet.jm.store

import android.app.Activity
import android.content.Context
import com.par9uet.jm.storage.AppUpdateStorage
import com.par9uet.jm.utils.ApkInstallFlowDecision
import com.par9uet.jm.utils.ApkInstallFlowMachine
import com.par9uet.jm.utils.PendingInstallPermission
import com.par9uet.jm.utils.canRequestApkInstalls
import com.par9uet.jm.utils.launchApkInstaller
import com.par9uet.jm.utils.logError
import com.par9uet.jm.utils.openUnknownSourcesSettings

/**
 * 进程级安装流程协调器：把「下载完成自动安装」「手动立即安装」「通知进入安装」和「未知来源授权续装」收敛到同一状态机。
 *
 * 不持有 Activity 强引用；所有拉起系统界面的操作都使用调用方传入的前台 Context/Activity，避免后台启动限制与页面栈错乱。
 */
class AppUpdateInstallCoordinator(
    context: Context,
    private val storage: AppUpdateStorage,
    private val toastManager: ToastManager,
    private val downloadManager: AppUpdateDownloadManager,
) {
    private val appContext: Context = context.applicationContext ?: context
    private val lock = Any()
    private val machine = ApkInstallFlowMachine()
    private var lastSyncedPending: PendingInstallPermission? = null

    init {
        val savedPath = runCatching { storage.getPendingInstallPermissionPath() }.getOrDefault("")
        val savedAt = runCatching { storage.getPendingInstallPermissionAt() }.getOrDefault(0L)
        if (savedPath.isNotBlank() && savedAt > 0L) {
            synchronized(lock) {
                machine.restorePendingPermission(PendingInstallPermission(savedPath, savedAt), System.currentTimeMillis())
                if (machine.pendingPermission != null) {
                    lastSyncedPending = machine.pendingPermission
                } else {
                    clearStoredPending()
                }
            }
        }
    }

    val isHostResumed: Boolean
        get() = synchronized(lock) { machine.hostResumed }

    fun onHostPause() {
        synchronized(lock) { machine.onHostPause() }
    }

    /**
     * 宿主进入可交互态（onPostResume）时调用：若此前跳转未知来源授权页，则检查授权结果并最多自动续装一次。
     *
     * @return 本次是否直接拉起了外部流程（安装器或设置页）
     */
    fun onHostResume(activity: Activity): Boolean {
        val now = System.currentTimeMillis()
        val hasPermission = canRequestApkInstalls(appContext)
        val decision = synchronized(lock) {
            val next = machine.onHostResume(now, hasPermission)
            syncPendingToStorageLocked()
            next
        }
        return executeDecision(activity, decision)
    }

    /** 用户主动点击「立即安装 / 安装更新」或通知进入后的手动安装请求。 */
    fun requestInstall(context: Context, savedPath: String): Boolean {
        val now = System.currentTimeMillis()
        val hasPermission = canRequestApkInstalls(appContext)
        val decision = synchronized(lock) {
            // 手动安装与自动安装针对同一文件互斥：手动触发后也消费对应下载的自动安装标记。
            val currentDownload = downloadManager.state.value
            if (currentDownload.savedPath == savedPath) {
                machine.markDownloadHandled(currentDownload.downloadId)
            }
            val next = machine.requestInstall(savedPath, now, hasPermission)
            syncPendingToStorageLocked()
            next
        }
        return executeDecision(context, decision)
    }

    /**
     * 监听下载状态：仅当前台下载完成且宿主 RESUMED 时自动触发一次安装；一旦触发即关闭启动更新弹窗，避免返回解锁后重弹。
     */
    fun onDownloadStateChanged(
        activity: Activity,
        state: AppUpdateDownloadState,
        onAutoInstallTriggered: () -> Unit = {},
    ) {
        val needsPermissionCheck = state.status == AppUpdateDownloadStatus.Completed &&
            state.downloadId > 0L &&
            state.savedPath.isNotBlank() &&
            !state.background &&
            isHostResumed
        val hasPermission = if (needsPermissionCheck) canRequestApkInstalls(appContext) else true
        val decision = synchronized(lock) {
            val next = machine.onDownloadState(
                downloadId = state.downloadId,
                completed = state.status == AppUpdateDownloadStatus.Completed,
                background = state.background,
                savedPath = state.savedPath,
                nowMs = System.currentTimeMillis(),
                hasInstallPermission = hasPermission,
            )
            syncPendingToStorageLocked()
            next
        }
        if (decision is ApkInstallFlowDecision.LaunchInstaller ||
            decision is ApkInstallFlowDecision.OpenUnknownSourcesSettings
        ) {
            onAutoInstallTriggered()
        }
        executeDecision(activity, decision)
    }

    fun markDownloadHandled(downloadId: Long) {
        synchronized(lock) { machine.markDownloadHandled(downloadId) }
    }

    private fun executeDecision(context: Context, decision: ApkInstallFlowDecision): Boolean {
        return when (decision) {
            is ApkInstallFlowDecision.None -> false
            is ApkInstallFlowDecision.ShowMessage -> {
                toastManager.showAsync(decision.message)
                false
            }
            is ApkInstallFlowDecision.LaunchInstaller -> {
                launchApkInstaller(context, decision.path) { message ->
                    toastManager.showAsync(message)
                }
            }
            is ApkInstallFlowDecision.OpenUnknownSourcesSettings -> {
                val opened = openUnknownSourcesSettings(context) { message ->
                    toastManager.showAsync(message)
                }
                if (!opened) {
                    synchronized(lock) {
                        machine.onPermissionSettingsLaunchFailed()
                        syncPendingToStorageLocked()
                    }
                }
                opened
            }
        }
    }

    private fun syncPendingToStorageLocked() {
        val current = machine.pendingPermission
        if (current == lastSyncedPending) return
        lastSyncedPending = current
        runCatching {
            if (current == null) {
                storage.clearPendingInstallPermission()
            } else {
                storage.setPendingInstallPermission(current.path, current.requestedAtMs)
            }
        }.onFailure { error ->
            logError("AppUpdate", "持久化待安装授权状态失败: ${error.message}")
        }
    }

    private fun clearStoredPending() {
        runCatching { storage.clearPendingInstallPermission() }
            .onFailure { error -> logError("AppUpdate", "清理过期安装授权状态失败: ${error.message}") }
    }
}
