package com.par9uet.jm.data.models

/** 本地屏蔽的漫画摘要：冗余名称与封面地址，保证离线也能在屏蔽列表中展示并移除。 */
data class BlockedComic(
    val id: Int,
    val name: String = "",
    val coverUrl: String = "",
)
