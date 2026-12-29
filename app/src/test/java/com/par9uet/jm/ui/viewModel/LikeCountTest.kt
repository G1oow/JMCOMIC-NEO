package com.par9uet.jm.ui.viewModel

import org.junit.Assert.assertEquals
import org.junit.Test

class LikeCountTest {
    @Test
    fun likingAddsOne() {
        assertEquals(6, nextLikeCount(likeCount = 5, liked = true))
    }

    @Test
    fun unlikingRemovesOne() {
        assertEquals(4, nextLikeCount(likeCount = 5, liked = false))
    }

    @Test
    fun unlikingNeverDropsBelowZero() {
        assertEquals(0, nextLikeCount(likeCount = 0, liked = false))
        assertEquals(0, nextLikeCount(likeCount = -3, liked = false))
    }
}
