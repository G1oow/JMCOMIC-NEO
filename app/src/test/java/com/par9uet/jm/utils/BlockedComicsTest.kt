package com.par9uet.jm.utils

import com.google.gson.Gson
import com.par9uet.jm.data.models.BlockedComic
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.data.models.LocalSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockedComicsTest {
    @Test
    fun filtersComicsByBlockedIdsOnly() {
        val first = Comic.create(id = 1, name = "a", authorList = emptyList())
        val second = Comic.create(id = 2, name = "b", authorList = emptyList())
        val third = Comic.create(id = 3, name = "c", authorList = emptyList())

        assertEquals(
            listOf(second),
            listOf(first, second, third).filterBlockedComics(listOf(1, 3)),
        )
        assertEquals(
            listOf(first, second, third),
            listOf(first, second, third).filterBlockedComics(emptyList<Int>()),
        )
    }

    @Test
    fun normalizesDirtyBlockedComicsAndKeepsFirstOrder() {
        val raw = listOf(
            BlockedComic(id = 10, name = "十", coverUrl = "c10"),
            BlockedComic(id = -1, name = "非法", coverUrl = ""),
            BlockedComic(id = 10, name = "重复", coverUrl = "other"),
            BlockedComic(id = 20, name = "二十", coverUrl = "c20"),
        )
        assertEquals(
            listOf(BlockedComic(10, "十", "c10"), BlockedComic(20, "二十", "c20")),
            normalizeBlockedComicList(raw),
        )
        assertEquals(emptyList<BlockedComic>(), normalizeBlockedComicList(null))
    }

    @Test
    fun repairsNullFieldsFromLegacyGsonJson() {
        val json = """{"blockedComicList":[{"id":7,"name":null,"coverUrl":null},null,{"id":8}]}"""
        val parsed = Gson().fromJson(json, LocalSetting::class.java)
        val normalized = normalizeBlockedComicList(parsed.blockedComicList)
        assertEquals(
            listOf(BlockedComic(7, "", ""), BlockedComic(8, "", "")),
            normalized,
        )
        assertTrue(normalizeBlockedComicList(null).isEmpty())
    }
}
