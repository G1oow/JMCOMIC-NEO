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
