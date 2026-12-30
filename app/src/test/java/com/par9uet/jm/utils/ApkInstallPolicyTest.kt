package com.par9uet.jm.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkInstallPolicyTest {

    private fun candidate(
        pkg: String,
        cls: String = "${pkg}.PackageInstallerActivity",
        system: Boolean = true,
    ) = ApkInstallerCandidate(pkg, cls, system)

    @Test
    fun prefersSystemPackageInstallerOverThirdPartyInstallersAndImplicitFallback() {
        val candidates = listOf(
            candidate("com.thirdparty.apkinstaller", system = false),
            candidate("com.android.packageinstaller"),
            candidate("com.example.filemanager", cls = "com.example.filemanager.OpenActivity", system = false),
        )
        val plan = orderApkInstallerTargets(candidates)
        assertEquals(
            ApkInstallerTarget("com.android.packageinstaller", "com.android.packageinstaller.PackageInstallerActivity"),
            plan.first(),
        )
        assertTrue(plan.none { it != null && it.packageName.startsWith("com.thirdparty") })
        assertTrue(plan.none { it != null && it.packageName.startsWith("com.example.filemanager") })
        assertNull(plan.last())
    }

    @Test
    fun prefersBrandSystemInstallerWhenAvailableAndFallsBackToAospInstaller() {
        val both = listOf(
            candidate("com.android.packageinstaller"),
            candidate("com.miui.packageinstaller"),
        )
        val miuiPlan = orderApkInstallerTargets(both, manufacturer = "Xiaomi", brand = "Redmi")
        assertEquals("com.miui.packageinstaller", miuiPlan.first()?.packageName)

        val aospOnly = listOf(candidate("com.android.packageinstaller"))
        val fallbackPlan = orderApkInstallerTargets(aospOnly, manufacturer = "Xiaomi", brand = "MIUI")
        assertEquals("com.android.packageinstaller", fallbackPlan.first()?.packageName)
        assertNull(fallbackPlan.last())
    }

    @Test
    fun prefersResolvedSystemDefaultInstallerButIgnoresResolverOrThirdPartyDefault() {
        val aosp = candidate("com.android.packageinstaller")
        val oppo = candidate("com.oplus.packageinstaller")
        val thirdParty = candidate("com.thirdparty.installer", system = false)
        val candidates = listOf(aosp, oppo, thirdParty)

        val resolvedOppo = orderApkInstallerTargets(
            candidates = candidates,
            defaultTarget = ApkInstallerTarget(oppo.packageName, oppo.className),
        )
        assertEquals("com.oplus.packageinstaller", resolvedOppo.first()?.packageName)

        val resolverDefault = orderApkInstallerTargets(
            candidates = candidates,
            defaultTarget = ApkInstallerTarget("android", "com.android.internal.app.ResolverActivity"),
        )
        assertEquals("com.android.packageinstaller", resolverDefault.first()?.packageName)

        val thirdPartyDefault = orderApkInstallerTargets(
            candidates = candidates,
            defaultTarget = ApkInstallerTarget(thirdParty.packageName, thirdParty.className),
        )
        assertEquals("com.android.packageinstaller", thirdPartyDefault.first()?.packageName)
    }

    @Test
    fun returnsImplicitFallbackEvenWhenNoCandidatesAndDeduplicatesRepeatedComponents() {
        assertEquals(listOf(null), orderApkInstallerTargets(emptyList()))

        val duplicated = listOf(
            candidate("com.android.packageinstaller"),
            candidate("com.android.packageinstaller"),
        )
        val plan = orderApkInstallerTargets(duplicated)
        assertEquals(2, plan.size)
        assertNull(plan.last())
        assertEquals(plan.toSet().size, plan.size)
    }

    @Test
    fun unknownSystemInstallerPackageIsStillPreferredBeforeImplicitFallback() {
        val plan = orderApkInstallerTargets(
            listOf(
                candidate("com.oem.rominstaller", system = false),
                candidate("com.oem.packageinstaller.custom", cls = "com.oem.packageinstaller.custom.MainInstallActivity", system = true),
            )
        )
        assertEquals("com.oem.packageinstaller.custom", plan.first()?.packageName)
        assertNull(plan.last())
    }

    @Test
    fun foregroundCompletionAutoInstallsOnlyOnceAcrossReentryRotationAndResume() {
        val machine = ApkInstallFlowMachine()
        val path = "/cache/common/updates/a.apk"
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(1L, completed = false, background = false, savedPath = "", nowMs = 100L, hasInstallPermission = true),
        )

        machine.onHostResume(nowMs = 100L, hasInstallPermission = true)
        assertEquals(
            ApkInstallFlowDecision.LaunchInstaller(path),
            machine.onDownloadState(1L, completed = true, background = false, savedPath = path, nowMs = 200L, hasInstallPermission = true),
        )

        // 模拟系统安装器前台：宿主 onPause 后又 onResume，用户取消安装返回
        machine.onHostPause()
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onHostResume(nowMs = 300L, hasInstallPermission = true),
        )
        // 模拟旋转屏幕 / 离开重进检查更新页后再次收到同一 Completed 状态
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(1L, completed = true, background = false, savedPath = path, nowMs = 400L, hasInstallPermission = true),
        )
    }

    @Test
    fun explicitNewDownloadOfSameVersionCanAutoInstallAgain() {
        val machine = ApkInstallFlowMachine()
        val path = "/cache/common/updates/a.apk"
        machine.onHostResume(nowMs = 100L, hasInstallPermission = true)
        machine.onDownloadState(1L, completed = true, background = false, savedPath = path, nowMs = 200L, hasInstallPermission = true)

        assertEquals(
            ApkInstallFlowDecision.LaunchInstaller(path),
            machine.onDownloadState(2L, completed = true, background = false, savedPath = path, nowMs = 900L, hasInstallPermission = true),
        )
    }

    @Test
    fun backgroundDownloadOrClosedDialogDoesNotAutoInstallEvenAfterReturningForeground() {
        val machine = ApkInstallFlowMachine()
        machine.onHostResume(nowMs = 100L, hasInstallPermission = true)
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(1L, completed = true, background = true, savedPath = "/p.apk", nowMs = 200L, hasInstallPermission = true),
        )
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(1L, completed = true, background = false, savedPath = "/p.apk", nowMs = 250L, hasInstallPermission = true),
        )

        // 下载完成时 App 在后台（未 RESUMED），回到前台也不补弹安装器
        machine.onHostPause()
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(2L, completed = true, background = false, savedPath = "/p2.apk", nowMs = 300L, hasInstallPermission = true),
        )
        assertEquals(ApkInstallFlowDecision.None, machine.onHostResume(nowMs = 400L, hasInstallPermission = true))
    }

    @Test
    fun unknownSourcesPermissionGrantContinuesInstallOnceOnReturn() {
        val machine = ApkInstallFlowMachine()
        machine.onHostResume(nowMs = 100L, hasInstallPermission = false)
        val decision = machine.requestInstall("/p.apk", nowMs = 200L, hasInstallPermission = false)
        assertEquals(ApkInstallFlowDecision.OpenUnknownSourcesSettings("/p.apk"), decision)

        // 尚未离开当前页面时不消费待安装标记
        assertEquals(ApkInstallFlowDecision.None, machine.onHostResume(nowMs = 210L, hasInstallPermission = false))
        assertEquals("/p.apk", machine.pendingPermission?.path)

        machine.onHostPause()
        assertEquals(
            ApkInstallFlowDecision.LaunchInstaller("/p.apk"),
            machine.onHostResume(nowMs = 1000L, hasInstallPermission = true),
        )
        // 返回系统安装器后再次 resume 不重复拉起
        machine.onHostPause()
        assertEquals(ApkInstallFlowDecision.None, machine.onHostResume(nowMs = 1500L, hasInstallPermission = true))
        assertNull(machine.pendingPermission)
    }

    @Test
    fun unknownSourcesPermissionDeniedClearsPendingWithoutLoopingSettings() {
        val machine = ApkInstallFlowMachine()
        machine.onHostResume(nowMs = 100L, hasInstallPermission = false)
        machine.requestInstall("/p.apk", nowMs = 200L, hasInstallPermission = false)
        machine.onHostPause()

        val result = machine.onHostResume(nowMs = 1000L, hasInstallPermission = false)
        assertTrue(result is ApkInstallFlowDecision.ShowMessage)
        assertFalse(result is ApkInstallFlowDecision.OpenUnknownSourcesSettings)
        assertNull(machine.pendingPermission)
        assertEquals(ApkInstallFlowDecision.None, machine.onHostResume(nowMs = 1200L, hasInstallPermission = true))
    }

    @Test
    fun autoInstallWithoutPermissionWaitsForSettingsReturnThenLaunchesOnce() {
        val machine = ApkInstallFlowMachine()
        machine.onHostResume(nowMs = 100L, hasInstallPermission = false)
        val first = machine.onDownloadState(
            7L,
            completed = true,
            background = false,
            savedPath = "/p.apk",
            nowMs = 200L,
            hasInstallPermission = false,
        )
        assertEquals(ApkInstallFlowDecision.OpenUnknownSourcesSettings("/p.apk"), first)
        // 下载 Completed 状态在权限弹窗前继续发射，不会重复跳设置页
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(7L, completed = true, background = false, savedPath = "/p.apk", nowMs = 250L, hasInstallPermission = false),
        )

        machine.onHostPause()
        assertEquals(
            ApkInstallFlowDecision.LaunchInstaller("/p.apk"),
            machine.onHostResume(nowMs = 800L, hasInstallPermission = true),
        )
    }

    @Test
    fun restoredPendingPermissionSurvivesProcessRecreationOnceAndExpiresAfterTimeout() {
        val saved = PendingInstallPermission("/p.apk", requestedAtMs = 1000L)
        val machine = ApkInstallFlowMachine()
        machine.restorePendingPermission(saved, nowMs = 2000L)
        assertEquals(
            ApkInstallFlowDecision.LaunchInstaller("/p.apk"),
            machine.onHostResume(nowMs = 2100L, hasInstallPermission = true),
        )
        assertNull(machine.pendingPermission)
        assertEquals(ApkInstallFlowDecision.None, machine.onHostResume(nowMs = 2200L, hasInstallPermission = true))

        val expiredMachine = ApkInstallFlowMachine()
        expiredMachine.restorePendingPermission(saved, nowMs = saved.requestedAtMs + PENDING_INSTALL_PERMISSION_TIMEOUT_MS + 1L)
        assertNull(expiredMachine.pendingPermission)
        assertEquals(ApkInstallFlowDecision.None, expiredMachine.onHostResume(nowMs = 999999L, hasInstallPermission = true))

        // 运行中超时的待授权请求返回后也不继续拉起
        expiredMachine.requestInstall("/p.apk", nowMs = 0L, hasInstallPermission = false)
        expiredMachine.onHostPause()
        val timedOut = expiredMachine.onHostResume(
            nowMs = PENDING_INSTALL_PERMISSION_TIMEOUT_MS + 10L,
            hasInstallPermission = true,
        )
        assertTrue(timedOut is ApkInstallFlowDecision.ShowMessage)
        assertNull(expiredMachine.pendingPermission)
    }

    @Test
    fun manualInstallConsumingDownloadIdPreventsPendingAutoInstallForSameSession() {
        val machine = ApkInstallFlowMachine()
        machine.markDownloadHandled(11L)
        machine.onHostResume(nowMs = 100L, hasInstallPermission = true)
        assertEquals(
            ApkInstallFlowDecision.None,
            machine.onDownloadState(11L, completed = true, background = false, savedPath = "/p.apk", nowMs = 200L, hasInstallPermission = true),
        )
    }

    @Test
    fun permissionSettingsLaunchFailureClearsPendingState() {
        val machine = ApkInstallFlowMachine()
        machine.requestInstall("/p.apk", nowMs = 100L, hasInstallPermission = false)
        machine.onPermissionSettingsLaunchFailed()
        assertNull(machine.pendingPermission)
        machine.onHostPause()
        assertEquals(ApkInstallFlowDecision.None, machine.onHostResume(nowMs = 200L, hasInstallPermission = true))
    }

    @Test
    fun manualInstallWithPermissionClearsStalePendingPermission() {
        val machine = ApkInstallFlowMachine()
        machine.requestInstall("/old.apk", nowMs = 100L, hasInstallPermission = false)
        assertEquals(
            ApkInstallFlowDecision.LaunchInstaller("/new.apk"),
            machine.requestInstall("/new.apk", nowMs = 200L, hasInstallPermission = true),
        )
        assertNull(machine.pendingPermission)
    }
}
