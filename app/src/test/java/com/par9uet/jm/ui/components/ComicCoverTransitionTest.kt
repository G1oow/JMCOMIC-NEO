package com.par9uet.jm.ui.components

import com.par9uet.jm.ui.theme.appMotionPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComicCoverTransitionTest {
    @Test
    fun sharedCoverUsesReturnTransitionOnlyWhileReturning() {
        // push 进详情：返回栈 [列表, 详情]，目标排在后面 → 前进过渡
        assertFalse(sharedCoverReturning(order = listOf("list", "detail"), from = "list", to = "detail"))
        // 预测性返回预览与返回提交：目标是前面的列表页 → 返回过渡
        assertTrue(sharedCoverReturning(order = listOf("list", "detail"), from = "detail", to = "list"))
        // 返回提交后详情页已经出栈
        assertTrue(sharedCoverReturning(order = listOf("list"), from = "detail", to = "list"))
        // 取消手势回到当前页、静止或无过渡 → 不按返回处理
        assertFalse(sharedCoverReturning(order = listOf("list", "detail"), from = "detail", to = "detail"))
        assertFalse(sharedCoverReturning(order = listOf("list"), from = "list", to = "list"))
        assertFalse(sharedCoverReturning(order = listOf("list"), from = null, to = null))
    }

    @Test
    fun sharedCoverReturnDurationMatchesPagePopTransition() {
        val motion = appMotionPolicy(35, 1f)
        assertEquals(motion.popMs, sharedCoverAnimationMs(returning = true, motion = motion))
        assertEquals(motion.sharedElementMs, sharedCoverAnimationMs(returning = false, motion = motion))
        val disabled = appMotionPolicy(35, 0f)
        assertEquals(0, sharedCoverAnimationMs(returning = true, motion = disabled))
        assertEquals(0, sharedCoverAnimationMs(returning = false, motion = disabled))
    }
}
