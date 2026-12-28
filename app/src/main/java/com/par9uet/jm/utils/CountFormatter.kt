package com.par9uet.jm.utils

/**
 * 把阅读/喜欢/评论等计数格式化为「万」单位：小于 10000 原样输出，其余最多保留 1 位小数
 * 并去掉尾随 `.0`。
 *
 * 直接插值浮点除法的结果会带出 `6.1356997万` 这类长尾小数，所有计数展示统一走这里。
 */
internal fun formatWanCount(value: Int): String {
    if (value < WAN_THRESHOLD) return value.toString()
    return formatTenths(value, tenthsDivisor = 1000, unit = "万")
}

/**
 * 计数展示（详情页统计、评论列表点赞），统一以 K/M 为单位：
 * - < 1000：原样输出；
 * - 1000–9999：保留 1 位小数并去掉尾随 `.0`（1000 → 1K、6100 → 6.1K），
 *   该区间按 0.1K 四舍五入，9950 及以上会进位成 10K；
 * - ≥ 10000：四舍五入到整数 K（61357 → 61K）；整数 K 进位到 1000 时改用 M，
 *   保留 1 位小数并去掉尾随 `.0`（999999 → 1M、1234567 → 1.2M）；
 * - M 档不再向上进位：1000000000 仍输出 `1000M`（计数源是 Int，实际不会出现 G 级读数）。
 */
internal fun formatKCount(value: Int): String {
    if (value < K_THRESHOLD) return value.toString()
    if (value < K_DECIMAL_LIMIT) return formatTenths(value, tenthsDivisor = 100, unit = "K")
    val thousands = roundHalfUp(value, 1000)
    // 整数 K 进位到 1000K 时改用 M，避免出现「1000K」这类读数
    return if (thousands < K_ROLLOVER) {
        "${thousands}K"
    } else {
        formatTenths(value, tenthsDivisor = 100_000, unit = "M")
    }
}

private const val WAN_THRESHOLD = 10000
private const val K_THRESHOLD = 1000
private const val K_DECIMAL_LIMIT = 10000
private const val K_ROLLOVER = 1000L

/**
 * 以 0.1 个 [unit] 为单位四舍五入后拼接文本：[tenthsDivisor] 是「0.1 个单位」对应的数值步长。
 * 进位全用整数运算，浮点尾数不会进入字符串。
 */
private fun formatTenths(value: Int, tenthsDivisor: Int, unit: String): String {
    val tenths = roundHalfUp(value, tenthsDivisor)
    val integerPart = tenths / 10
    val decimalPart = tenths % 10
    return if (decimalPart == 0L) "$integerPart$unit" else "$integerPart.$decimalPart$unit"
}

// 转成 Long 再加半值，避免 value 逼近 Int.MAX_VALUE 时溢出
private fun roundHalfUp(value: Int, divisor: Int): Long =
    (value.toLong() + divisor / 2) / divisor
