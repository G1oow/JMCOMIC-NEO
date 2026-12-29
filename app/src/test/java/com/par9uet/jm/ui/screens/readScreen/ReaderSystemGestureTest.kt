package com.par9uet.jm.ui.screens.readScreen

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderSystemGestureTest {
    @Test
    fun onlyHorizontalPageModeExcludesSystemBackGesture() {
        assertTrue(readerExcludesSystemBackGesture("page"))
        // 滚动模式只做纵向滚动、点击模式不响应拖动，边缘横滑仍是系统返回手势
        assertFalse(readerExcludesSystemBackGesture("scroll"))
        assertFalse(readerExcludesSystemBackGesture("tap"))
        assertFalse(readerExcludesSystemBackGesture(""))
    }
}
