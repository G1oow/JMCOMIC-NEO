package com.par9uet.jm.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.par9uet.jm.store.AppUpdateInstallCoordinator
import com.par9uet.jm.store.ToastManager
import org.koin.core.context.GlobalContext
import java.io.File

internal const val APK_MIME_TYPE = "application/vnd.android.package-archive"

/**
 * 调起系统默认安装器安装已经下载好的 APK（手动按钮与兼容入口）。
 *
 * 统一委托给进程级 [AppUpdateInstallCoordinator]：无未知来源权限时先记录待安装路径并跳授权页，
 * 授权返回后自动续装；有权限时优先指定系统包安装器组件，失败再回退到系统隐式 ACTION_VIEW。
 *
 * @return 是否已拉起安装器或进入待授权续装流程；立即失败时返回 false。
 */
fun installApk(context: Context, savedPath: String): Boolean {
    val coordinator = runCatching {
        GlobalContext.get().get<AppUpdateInstallCoordinator>()
    }.onFailure { error ->
        logError("AppUpdate", "获取安装协调器失败，直接调起安装器: ${error.message}")
    }.getOrNull()
    if (coordinator != null) {
        return coordinator.requestInstall(context, savedPath)
    }
    return launchApkInstaller(context, savedPath)
}

internal fun canRequestApkInstalls(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
    return runCatching {
        context.packageManager.canRequestPackageInstalls()
    }.onFailure { error ->
        logError("AppUpdate", "检查未知来源安装权限失败: ${error.message}")
    }.getOrDefault(false)
}

/**
 * 按「系统默认安装器 → 已知系统包安装器 → 其他系统安装器 → 隐式 ACTION_VIEW」顺序尝试拉起安装器。
 *
 * 显式组件在启动前通过 [PackageManager.resolveActivity] 做可用性检查，单次启动失败会继续回退，
 * 全部失败后才提示用户，绝不静默吞异常。
 */
internal fun launchApkInstaller(
    context: Context,
    savedPath: String,
    showMessage: (String) -> Unit = { showInstallMessage(context, it) },
): Boolean {
    val launchContext = context.findActivityOrSelf()
    val file = File(savedPath)
    if (!file.isFile || file.length() <= 0L) {
        logError("AppUpdate", "安装包文件不存在或为空: $savedPath")
        showMessage("安装包文件不存在或已被清理，请重新下载")
        return false
    }

    val uri = runCatching {
        FileProvider.getUriForFile(launchContext, "${context.packageName}.fileprovider", file)
    }.onFailure { error ->
        logError("AppUpdate", "FileProvider 生成 APK Uri 失败: ${error.stackTraceToString()}")
    }.getOrNull()
    if (uri == null) {
        showMessage("安装包路径无法被系统识别，请重新下载")
        return false
    }

    val packageManager = context.packageManager
    val candidates = runCatching {
        queryActivitiesCompat(packageManager, buildApkViewIntent(uri, launchContext, target = null))
            .mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName.orEmpty()
                val cls = activityInfo.name.orEmpty()
                if (pkg.isBlank() || cls.isBlank()) return@mapNotNull null
                ApkInstallerCandidate(
                    packageName = pkg,
                    className = cls,
                    isSystemApp = info.isSystemHandler(),
                )
            }
    }.onFailure { error ->
        logError("AppUpdate", "查询 APK 安装器列表失败: ${error.stackTraceToString()}")
    }.getOrDefault(emptyList())

    val defaultTarget = runCatching {
        resolveActivityCompat(packageManager, buildApkViewIntent(uri, launchContext, target = null))
            ?.activityInfo
            ?.let { info ->
                ApkInstallerTarget(
                    packageName = info.packageName.orEmpty(),
                    className = info.name.orEmpty(),
                )
            }
    }.onFailure { error ->
        logError("AppUpdate", "解析默认 APK 安装器失败: ${error.stackTraceToString()}")
    }.getOrNull()

    val targets = orderApkInstallerTargets(
        candidates = candidates,
        defaultTarget = defaultTarget,
        manufacturer = Build.MANUFACTURER.orEmpty(),
        brand = Build.BRAND.orEmpty(),
    )

    for (target in targets) {
        val intent = buildApkViewIntent(uri, launchContext, target)
        if (target != null) {
            val available = runCatching {
                resolveActivityCompat(packageManager, intent)?.activityInfo != null
            }.onFailure { error ->
                logError("AppUpdate", "检查安装器组件可用性异常 (${target.packageName}): ${error.message}")
            }.getOrDefault(false)
            if (!available) {
                logError("AppUpdate", "安装器组件不可用，跳过: ${target.packageName}/${target.className}")
                continue
            }
        }
        val launched = runCatching {
            launchContext.startActivity(intent)
        }.onFailure { error ->
            logError(
                "AppUpdate",
                "启动安装器失败 (${target?.packageName ?: "implicit"}): ${error.stackTraceToString()}",
            )
        }.isSuccess
        if (launched) {
            cancelProgressNotification(context, APP_UPDATE_NOTIFICATION_ID)
            return true
        }
    }

    showMessage("未找到可用的系统安装器或安装器无法打开，请检查系统组件后重试")
    return false
}

internal fun openUnknownSourcesSettings(
    context: Context,
    showMessage: (String) -> Unit = { showInstallMessage(context, it) },
): Boolean {
    val launchContext = context.findActivityOrSelf()
    showMessage("请允许「安装未知应用」，授权返回后将自动继续安装")
    val packageIntent = withNewTaskIfNeeded(
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${context.packageName}".toUri()),
        launchContext,
    )
    val firstError = runCatching {
        launchContext.startActivity(packageIntent)
        return true
    }.exceptionOrNull()
    logError("AppUpdate", "打开指定应用未知来源授权页失败，尝试通用入口: ${firstError?.stackTraceToString()}")

    val genericIntent = withNewTaskIfNeeded(
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES),
        launchContext,
    )
    val fallbackError = runCatching {
        launchContext.startActivity(genericIntent)
        return true
    }.exceptionOrNull()
    logError("AppUpdate", "打开未知来源授权页失败: ${fallbackError?.stackTraceToString()}")

    showMessage("无法打开系统授权设置页，请在系统设置中手动允许本应用安装未知应用")
    return false
}

private fun buildApkViewIntent(uri: Uri, context: Context, target: ApkInstallerTarget?): Intent {
    return withNewTaskIfNeeded(
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (target != null) {
                setClassName(target.packageName, target.className)
            }
        },
        context,
    )
}

private fun withNewTaskIfNeeded(intent: Intent, context: Context): Intent {
    if (context.findActivityOrSelf() !is Activity) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return intent
}

private tailrec fun Context.findActivityOrSelf(): Context {
    if (this is Activity) return this
    if (this is ContextWrapper && baseContext !== this) return baseContext.findActivityOrSelf()
    return this
}

private fun ResolveInfo.isSystemHandler(): Boolean {
    val appInfo = activityInfo?.applicationInfo ?: return false
    val flags = appInfo.flags
    return (flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
        (flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
}

private fun queryActivitiesCompat(packageManager: PackageManager, intent: Intent): List<ResolveInfo> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        packageManager.queryIntentActivities(intent, 0)
    }
}

private fun resolveActivityCompat(packageManager: PackageManager, intent: Intent): ResolveInfo? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        packageManager.resolveActivity(intent, 0)
    }
}

/** 优先走全局 Snackbar；Koin 尚未就绪时退回系统 Toast。 */
private fun showInstallMessage(context: Context, message: String) {
    runCatching {
        GlobalContext.get().get<ToastManager>().showAsync(message)
    }.onFailure { error ->
        logError("AppUpdate", "ToastManager 不可用，回退系统 Toast: ${error.message}")
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
}
