package com.par9uet.jm.utils

/**
 * 一个可处理 APK `ACTION_VIEW` 的候选组件。
 *
 * 与 Android [android.content.pm.ResolveInfo] 解耦，便于在纯 JVM 单测中验证排序规则。
 */
data class ApkInstallerCandidate(
    val packageName: String,
    val className: String,
    val isSystemApp: Boolean,
)

data class ApkInstallerTarget(
    val packageName: String,
    val className: String,
)

const val PENDING_INSTALL_PERMISSION_TIMEOUT_MS: Long = 10 * 60 * 1000L

private const val MAX_HANDLED_AUTO_INSTALL_IDS = 64

private val GENERAL_SYSTEM_INSTALLER_PACKAGES = listOf(
    "com.android.packageinstaller",
    "com.google.android.packageinstaller",
    "com.miui.packageinstaller",
    "com.oplus.packageinstaller",
    "com.coloros.packageinstaller",
    "com.bbk.packageinstaller",
    "com.huawei.packageinstaller",
    "com.samsung.android.packageinstaller",
    "com.meizu.packageinstaller",
)

/**
 * 生成 APK 安装器的尝试顺序；列表末尾的 `null` 固定表示隐式 `ACTION_VIEW` 回退（系统默认 / 系统解析器）。
 *
 * 显式组件只挑选系统应用且来自实际查询结果的候选，避免落到第三方文件管理器或第三方安装器，
 * 也避免盲目硬编码单一 ROM 包名导致组件不存在直接崩溃。
 */
fun orderApkInstallerTargets(
    candidates: List<ApkInstallerCandidate>,
    defaultTarget: ApkInstallerTarget? = null,
    manufacturer: String = "",
    brand: String = "",
): List<ApkInstallerTarget?> {
    val systemCandidates = candidates.filter { candidate ->
        candidate.isSystemApp && candidate.packageName.isNotBlank() && candidate.className.isNotBlank()
    }
    val ordered = LinkedHashSet<ApkInstallerTarget>()

    if (defaultTarget != null && !isResolverComponent(defaultTarget.packageName, defaultTarget.className)) {
        val matched = systemCandidates.firstOrNull { candidate ->
            candidate.packageName == defaultTarget.packageName && candidate.className == defaultTarget.className
        }
        if (matched != null) {
            ordered += ApkInstallerTarget(matched.packageName, matched.className)
        }
    }

    val brandPreferredPackages = preferredPackagesForBrand(manufacturer, brand)
    for (packageName in brandPreferredPackages + GENERAL_SYSTEM_INSTALLER_PACKAGES) {
        val bestInPackage = systemCandidates
            .filter { it.packageName == packageName }
            .sortedWith(installerActivityComparator())
            .firstOrNull()
        if (bestInPackage != null) {
            ordered += ApkInstallerTarget(bestInPackage.packageName, bestInPackage.className)
        }
    }

    systemCandidates
        .filter { candidate ->
            candidate.packageName.contains("packageinstaller", ignoreCase = true) ||
                candidate.className.contains("PackageInstaller", ignoreCase = true)
        }
        .sortedWith(installerActivityComparator())
        .forEach { candidate ->
            ordered += ApkInstallerTarget(candidate.packageName, candidate.className)
        }

    return ordered.toList<ApkInstallerTarget?>() + listOf(null)
}

private fun installerActivityComparator(): Comparator<ApkInstallerCandidate> =
    compareByDescending<ApkInstallerCandidate> {
        it.className.substringAfterLast('.').equals("PackageInstallerActivity", ignoreCase = true)
    }.thenBy { it.packageName }
        .thenBy { it.className }

private fun preferredPackagesForBrand(manufacturer: String, brand: String): List<String> {
    val vendor = "${manufacturer.lowercase()} ${brand.lowercase()}"
    return when {
        "xiaomi" in vendor || "redmi" in vendor -> listOf("com.miui.packageinstaller")
        "oppo" in vendor || "oneplus" in vendor || "realme" in vendor -> listOf(
            "com.oplus.packageinstaller",
            "com.coloros.packageinstaller",
        )
        "vivo" in vendor || "iqoo" in vendor || "bbk" in vendor -> listOf("com.bbk.packageinstaller")
        "samsung" in vendor -> listOf("com.samsung.android.packageinstaller")
        "huawei" in vendor || "honor" in vendor -> listOf("com.huawei.packageinstaller")
        else -> emptyList()
    }
}

private fun isResolverComponent(packageName: String, className: String): Boolean {
    if (packageName == "android" || packageName.endsWith(".intentresolver")) return true
    val simpleName = className.substringAfterLast('.')
    return simpleName.contains("ResolverActivity", ignoreCase = true) ||
        simpleName.contains("ChooserActivity", ignoreCase = true)
}

sealed interface ApkInstallFlowDecision {
    data object None : ApkInstallFlowDecision

    data class LaunchInstaller(val path: String) : ApkInstallFlowDecision

    data class OpenUnknownSourcesSettings(val path: String) : ApkInstallFlowDecision

    data class ShowMessage(val message: String) : ApkInstallFlowDecision
}

data class PendingInstallPermission(
    val path: String,
    val requestedAtMs: Long,
)

/**
 * 「下载完成 → 自动安装」与「未知来源授权 → 返回续装」的纯状态机。
 *
 * 状态保存在进程级单例中，界面重组、离开重进、旋转屏幕或配置变更只改变输入事件，不会重置去重结果。
 * 所有一次性标记都在执行动作前先消费掉，保证任何情况下都不会循环跳设置页或反复弹安装器。
 */
class ApkInstallFlowMachine {
    var hostResumed: Boolean = false
        private set

    val pendingPermission: PendingInstallPermission?
        get() = pendingPermissionState

    private var pendingPermissionState: PendingInstallPermission? = null
    private var permissionLeftHost: Boolean = false
    private val handledAutoInstallIds = LinkedHashSet<Long>()

    fun onHostPause() {
        hostResumed = false
        if (pendingPermissionState != null) {
            permissionLeftHost = true
        }
    }

    fun onHostResume(nowMs: Long, hasInstallPermission: Boolean): ApkInstallFlowDecision {
        hostResumed = true
        val pending = pendingPermissionState ?: return ApkInstallFlowDecision.None
        // 跳转设置页后必须先收到一次 ON_PAUSE 才算「用户已返回」，忽略当前一次未离开的前台回调。
        if (!permissionLeftHost) return ApkInstallFlowDecision.None
        clearPendingPermission()
        return resumePendingPermission(pending, nowMs, hasInstallPermission)
    }

    /** 进程在系统设置页中被回收后重建时恢复待安装记录；过期记录直接丢弃。 */
    fun restorePendingPermission(pending: PendingInstallPermission?, nowMs: Long) {
        if (pending == null || pending.path.isBlank()) return
        if (nowMs - pending.requestedAtMs > PENDING_INSTALL_PERMISSION_TIMEOUT_MS) return
        pendingPermissionState = pending
        // 恢复到前台后的第一次 ON_RESUME 就是授权结果回调。
        permissionLeftHost = true
    }

    /** 用户主动触发（立即安装按钮、点击下载完成通知）。 */
    fun requestInstall(
        path: String,
        nowMs: Long,
        hasInstallPermission: Boolean,
    ): ApkInstallFlowDecision = beginInstall(path, nowMs, hasInstallPermission)

    /**
     * 下载状态回调：只在下载完成、非后台下载且宿主处于 RESUMED 交互态时自动安装一次。
     * 后台完成或非交互态完成时同样消费掉该 [downloadId]，之后回到前台不会突然补弹安装器。
     */
    fun onDownloadState(
        downloadId: Long,
        completed: Boolean,
        background: Boolean,
        savedPath: String,
        nowMs: Long,
        hasInstallPermission: Boolean,
    ): ApkInstallFlowDecision {
        if (!completed || downloadId <= 0L || savedPath.isBlank()) return ApkInstallFlowDecision.None
        if (downloadId in handledAutoInstallIds) return ApkInstallFlowDecision.None
        markDownloadHandled(downloadId)
        if (background || !hostResumed) return ApkInstallFlowDecision.None
        return beginInstall(savedPath, nowMs, hasInstallPermission)
    }

    fun markDownloadHandled(downloadId: Long) {
        if (downloadId <= 0L) return
        handledAutoInstallIds += downloadId
        while (handledAutoInstallIds.size > MAX_HANDLED_AUTO_INSTALL_IDS) {
            val oldest = handledAutoInstallIds.first()
            handledAutoInstallIds.remove(oldest)
        }
    }

    fun onPermissionSettingsLaunchFailed() {
        clearPendingPermission()
    }

    private fun beginInstall(
        path: String,
        nowMs: Long,
        hasInstallPermission: Boolean,
    ): ApkInstallFlowDecision {
        if (path.isBlank()) {
            return ApkInstallFlowDecision.ShowMessage("安装包路径无效，请重新下载")
        }
        if (!hasInstallPermission) {
            pendingPermissionState = PendingInstallPermission(path, nowMs)
            permissionLeftHost = false
            return ApkInstallFlowDecision.OpenUnknownSourcesSettings(path)
        }
        clearPendingPermission()
        return ApkInstallFlowDecision.LaunchInstaller(path)
    }

    private fun resumePendingPermission(
        pending: PendingInstallPermission,
        nowMs: Long,
        hasInstallPermission: Boolean,
    ): ApkInstallFlowDecision {
        if (nowMs - pending.requestedAtMs > PENDING_INSTALL_PERMISSION_TIMEOUT_MS) {
            return ApkInstallFlowDecision.ShowMessage("安装授权请求已超时，请重新点击安装")
        }
        if (!hasInstallPermission) {
            return ApkInstallFlowDecision.ShowMessage("未授予「安装未知应用」权限，可点击「立即安装」重试")
        }
        return ApkInstallFlowDecision.LaunchInstaller(pending.path)
    }

    private fun clearPendingPermission() {
        pendingPermissionState = null
        permissionLeftHost = false
    }
}
