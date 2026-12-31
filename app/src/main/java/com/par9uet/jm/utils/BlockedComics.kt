package com.par9uet.jm.utils

import com.par9uet.jm.data.models.BlockedComic
import com.par9uet.jm.data.models.Comic

/**
 * Gson 反序列化旧配置或备份时可能给出 null 列表、null 元素或 null 字段，统一重建为干净且按 id 去重的列表。
 */
fun normalizeBlockedComicList(list: List<BlockedComic>?): List<BlockedComic> {
    if (list.isNullOrEmpty()) return emptyList()
    return list.mapNotNull { item ->
        runCatching {
            if (item.id <= 0) {
                null
            } else {
                BlockedComic(
                    id = item.id,
                    name = item.name.orEmpty(),
                    coverUrl = item.coverUrl.orEmpty(),
                )
            }
        }.getOrNull()
    }.distinctBy { it.id }
}

fun List<Comic>.filterBlockedComics(blockedComicIds: Collection<Int>): List<Comic> {
    if (blockedComicIds.isEmpty()) return this
    val idSet = if (blockedComicIds is Set<Int>) blockedComicIds else blockedComicIds.toSet()
    return filterNot { it.id in idSet }
}
