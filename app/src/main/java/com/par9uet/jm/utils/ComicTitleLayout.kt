package com.par9uet.jm.utils

/**
 * 详情页标题按长度分档的字号（sp）。
 *
 * 头部卡片右侧列宽有限，长标题若一直用 headlineSmall 会不断换行把作者与数据行挤出首屏，
 * 这里按标题长度逐档缩小字号，配合 maxLines 让卡片高度可控。
 */
internal fun comicTitleFontSizeSp(titleLength: Int): Int = when {
    titleLength <= 12 -> 24
    titleLength <= 24 -> 21
    titleLength <= 40 -> 18
    else -> 16
}
