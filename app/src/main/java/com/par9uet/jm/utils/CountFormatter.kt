package com.par9uet.jm.utils

import kotlin.math.roundToLong

/**
 * 把阅读/喜欢/评论等计数格式化为「万」单位，最多保留 1 位小数并去掉尾随 `.0`。
 *
 * 直接插值浮点除法的结果会带出 `6.1356997万` 这类长尾小数，所有计数展示统一走这里。
 */
internal fun formatWanCount(value: Int): String {
    if (value < 10000) return value.toString()
    // 以 0.1 万为单位取整，避免浮点尾数直接进入字符串。
    val tenths = (value / 1000.0).roundToLong()
    val integerPart = tenths / 10
    val decimalPart = tenths % 10
    return if (decimalPart == 0L) "${integerPart}万" else "${integerPart}.${decimalPart}万"
}

/**
 * 详情页阅读/喜欢/评论计数，统一以 K 为单位：
 * - < 1000：原样输出；
 * - 1000–9999：保留 1 位小数并去掉尾随 `.0`（1000 → 1K、6100 → 6.1K）；
 * - ≥ 10000：四舍五入到整数 K（61357 → 61K）。
 */
internal fun formatKCount(value: Int): String {
    if (value < 1000) return value.toString()
    if (value < 10000) {
        // 以 0.1K 为单位取整，避免浮点尾数直接进入字符串。
        val tenths = (value / 100.0).roundToLong()
        val integerPart = tenths / 10
        val decimalPart = tenths % 10
        return if (decimalPart == 0L) "${integerPart}K" else "${integerPart}.${decimalPart}K"
    }
    return "${(value / 1000.0).roundToLong()}K"
}
