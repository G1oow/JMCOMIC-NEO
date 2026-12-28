package com.par9uet.jm.utils

/**
 * 详情页标题按长度分档的字号比例，乘以主题 headlineSmall 的字号后使用。
 *
 * 头部卡片右侧列宽有限，长标题若一直用原字号会不断换行把作者与数据行挤出首屏，
 * 这里按标题长度逐档缩小比例，配合 maxLines 让卡片高度可控。
 * 用比例而不是固定 sp，短标题才能与主题字号一致，主题字号变化时档位也跟着走。
 */
internal fun comicTitleScale(titleLength: Int): Float = when {
    titleLength <= 12 -> 1f
    titleLength <= 24 -> 0.9f
    titleLength <= 40 -> 0.8f
    else -> 0.7f
}
