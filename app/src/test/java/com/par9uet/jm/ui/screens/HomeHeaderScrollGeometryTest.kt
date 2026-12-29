package com.par9uet.jm.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeHeaderScrollGeometryTest {
    private val geometry = HomeHeaderScrollGeometry(
        titleBlockPx = 74f,
        searchRowPx = 46f,
        collapseOverscanPx = 3f,
    )

    @Test
    fun travelCoversTitleBlockAndSearchRow() {
        assertEquals(120f, geometry.travelPx, 0.001f)
    }

    @Test
    fun barsKeepOneToOneWithListWhileTitleBlockScrollsOut() {
        // 「发现」块还在视口里（0..74）：各栏位只跟着列表位移，不做额外收缩
        listOf(0f, 20f, 60f, 73.9f).forEach { offset ->
            assertEquals(offset, geometry.titleTranslationPx(offset), 0.001f)
            assertEquals(offset, geometry.barTranslationPx(offset), 0.001f)
            assertEquals(0f, geometry.searchOverscanPx(offset), 0.001f)
        }
    }

    @Test
    fun searchRowScrollsOutOnlyAfterTitleBlockIsGone() {
        // 「发现」块正好滚出视口：标题块钉住，搜索栏继续跟着列表往上走
        assertEquals(74f, geometry.titleTranslationPx(74f), 0.001f)
        assertEquals(74f, geometry.barTranslationPx(74f), 0.001f)
        assertEquals(0f, geometry.searchOverscanPx(74f), 0.001f)
        assertEquals(74f, geometry.titleTranslationPx(100f), 0.001f)
        assertEquals(100f, geometry.barTranslationPx(100f), 0.001f)
    }

    @Test
    fun pinsCategoryRowAndClearsSearchBorderAfterTravel() {
        // 行程走完：搜索栏完全滚出、分类行钉在顶部，搜索框再多滑出一点避免留残线
        assertEquals(120f, geometry.barTranslationPx(120f), 0.001f)
        assertEquals(3f, geometry.searchOverscanPx(120f), 0.001f)
        assertEquals(120f, geometry.barTranslationPx(400f), 0.001f)
        assertEquals(3f, geometry.searchOverscanPx(400f), 0.001f)
    }

    @Test
    fun clampedWhenListPullsBackPastTop() {
        // 顶部橡皮筋回弹给出负偏移时栏位不反向位移
        assertEquals(0f, geometry.titleTranslationPx(-40f), 0.001f)
        assertEquals(0f, geometry.barTranslationPx(-40f), 0.001f)
        assertEquals(0f, geometry.searchOverscanPx(-40f), 0.001f)
    }
}
