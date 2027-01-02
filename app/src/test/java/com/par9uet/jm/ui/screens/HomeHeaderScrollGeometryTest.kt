package com.par9uet.jm.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

private const val TITLE_PX = 74f
private const val SEARCH_PX = 46f
private const val OVERSCAN_PX = 3f
private const val BUFFER_PX = 24f
private const val TRAVEL_PX = TITLE_PX + SEARCH_PX

class HomeHeaderScrollGeometryTest {

    @Test
    fun keepsCompactHeaderThroughStage1Buffer() {
        val geometry = HomeHeaderScrollGeometry(TITLE_PX, SEARCH_PX, OVERSCAN_PX, BUFFER_PX)
        // 偏移 120 → 96 的一阶段缓冲内顶栏保持收起：标题块钉在滑出位置，搜索栏完全滚出
        assertEquals(TITLE_PX, geometry.titleTranslationPx(TRAVEL_PX), 0f)
        assertEquals(TRAVEL_PX, geometry.barTranslationPx(TRAVEL_PX), 0f)
        assertEquals(TRAVEL_PX, geometry.barTranslationPx(TRAVEL_PX - BUFFER_PX), 0f)
    }

    @Test
    fun revealsSearchRowInStage2AfterBuffer() {
        val geometry = HomeHeaderScrollGeometry(TITLE_PX, SEARCH_PX, OVERSCAN_PX, BUFFER_PX)
        // 偏移 72 越过了 96 的缓冲边界，抵消缓冲后映射到 90：标题块已钉住、搜索栏部分滑入
        assertEquals(TITLE_PX, geometry.titleTranslationPx(72f), 0f)
        assertEquals(90f, geometry.barTranslationPx(72f), 0f)
    }

    @Test
    fun revealsTitleBlockLast() {
        val geometry = HomeHeaderScrollGeometry(TITLE_PX, SEARCH_PX, OVERSCAN_PX, BUFFER_PX)
        assertEquals(60f, geometry.titleTranslationPx(48f), 0f)
        assertEquals(0f, geometry.titleTranslationPx(0f), 0f)
        assertEquals(0f, geometry.barTranslationPx(0f), 0f)
    }

    @Test
    fun overscanOnlyWhenFullyCollapsed() {
        val geometry = HomeHeaderScrollGeometry(TITLE_PX, SEARCH_PX, OVERSCAN_PX, BUFFER_PX)
        assertEquals(OVERSCAN_PX, geometry.searchOverscanPx(TRAVEL_PX - BUFFER_PX), 0f)
        assertEquals(OVERSCAN_PX, geometry.searchOverscanPx(TRAVEL_PX + 40f), 0f)
        assertEquals(0f, geometry.searchOverscanPx(TRAVEL_PX - BUFFER_PX - 1f), 0f)
    }

    @Test
    fun zeroBufferMatchesSingleStageReveal() {
        val geometry = HomeHeaderScrollGeometry(TITLE_PX, SEARCH_PX, OVERSCAN_PX, 0f)
        assertEquals(100f, geometry.barTranslationPx(100f), 0f)
        assertEquals(TITLE_PX, geometry.titleTranslationPx(80f), 0f)
        assertEquals(60f, geometry.titleTranslationPx(60f), 0f)
        assertEquals(0f, geometry.searchOverscanPx(TRAVEL_PX - 1f), 0f)
        assertEquals(OVERSCAN_PX, geometry.searchOverscanPx(TRAVEL_PX), 0f)
    }
}
