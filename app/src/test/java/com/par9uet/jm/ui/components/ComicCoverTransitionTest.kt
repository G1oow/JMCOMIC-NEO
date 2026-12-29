package com.par9uet.jm.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComicCoverTransitionTest {
    @Test
    fun sharedCoverOnlySuspendsWhileAPreviewedPageIsNotOnTop() {
        // 预测性返回预览：上一页已进场（PreEnter）但栈顶仍是当前页，封面必须留在原页
        assertTrue(sharedCoverSuspended(isTopEntry = false, entering = true))
        // 正常 push（新页进场且在栈顶）/ 正常 pop（目标页已出栈到栈顶）/ 静止，照常飞封面
        assertFalse(sharedCoverSuspended(isTopEntry = true, entering = true))
        assertFalse(sharedCoverSuspended(isTopEntry = false, entering = false))
        assertFalse(sharedCoverSuspended(isTopEntry = true, entering = false))
    }
}
