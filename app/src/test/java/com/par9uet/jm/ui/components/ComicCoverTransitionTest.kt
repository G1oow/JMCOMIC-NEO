package com.par9uet.jm.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComicCoverTransitionTest {
    @Test
    fun sharedCoverOnlySuspendsWhileReturning() {
        // push 进详情：返回栈 [列表, 详情]，目标排在后面 → 照常飞封面
        assertFalse(sharedCoverSuspended(order = listOf("list", "detail"), from = "list", to = "detail"))
        // 预测性返回预览与返回提交：目标是前面的列表页 → 暂停封面飞行
        assertTrue(sharedCoverSuspended(order = listOf("list", "detail"), from = "detail", to = "list"))
        // 返回提交后详情页已经出栈
        assertTrue(sharedCoverSuspended(order = listOf("list"), from = "detail", to = "list"))
        // 静止或无过渡
        assertFalse(sharedCoverSuspended(order = listOf("list"), from = "list", to = "list"))
        assertFalse(sharedCoverSuspended(order = listOf("list"), from = null, to = null))
    }
}
