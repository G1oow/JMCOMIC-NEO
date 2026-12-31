package com.par9uet.jm.utils

import com.google.gson.Gson
import com.par9uet.jm.data.models.SignInHistoryMonth
import com.par9uet.jm.retrofit.model.NetWorkResult
import com.par9uet.jm.retrofit.model.SignInHistoryFilterResponse

internal const val FULL_SIGN_REWARD_SUCCESS_MESSAGE = "全签奖励领取成功"
internal const val FULL_SIGN_REWARD_HINT = "＊整月签到，可额外获得全签礼"

internal fun defaultSignInHistoryYear(titles: List<String>, currentYear: Int): String? {
    titles.firstOrNull { it.trim() == currentYear.toString() }?.let { return it }
    val numericYears = titles.mapNotNull { title ->
        title.trim().toIntOrNull()?.let { year -> title to year }
    }
    return numericYears.maxByOrNull { it.second }?.first ?: titles.firstOrNull()
}

internal fun isMonthFullySigned(signedDays: Collection<Boolean>): Boolean =
    signedDays.isNotEmpty() && signedDays.all { it }

internal fun isValidFullSignRewardMonth(month: Int): Boolean = month in 1..12

internal fun fullSignRewardSubmissionKey(userId: Int, year: Int, month: Int): String =
    "$userId|$year|$month"

internal fun hasObtainedMonthReward(
    months: List<SignInHistoryMonth>,
    year: Int,
    month: Int,
): Boolean = months.any { item ->
    item.year.trim() == year.toString() &&
        item.month.trim().toIntOrNull() == month &&
        !item.img.isNullOrBlank()
}

// 与 SDK ApiParser.parseActionData 的业务状态判定保持一致：
// error/errorMsg、非 ok/success/1 的 status、非 200 的 code 均视为业务失败。
internal fun dailyFilterBusinessError(
    status: String?,
    code: String?,
    msg: String?,
    error: String?,
    errorMsg: String?,
    fallbackMessage: String,
): String? {
    val errorText = sequenceOf(error, errorMsg)
        .mapNotNull { raw -> raw?.trim()?.takeIf { it.isNotEmpty() && !it.equals("false", ignoreCase = true) } }
        .firstOrNull()
    val statusError = status != null &&
        !status.equals("ok", ignoreCase = true) &&
        !status.equals("success", ignoreCase = true) &&
        status != "1"
    val codeError = code != null && code.trim() != "200"
    if (errorText == null && !statusError && !codeError) return null

    return sequenceOf(errorText, msg?.trim())
        .firstOrNull { !it.isNullOrEmpty() }
        ?: fallbackMessage
}

internal fun parseFullSignRewardClaimPayload(
    payload: SignInHistoryFilterResponse,
): NetWorkResult<String> {
    val error = dailyFilterBusinessError(
        status = payload.status,
        code = payload.code,
        msg = payload.msg,
        error = payload.error,
        errorMsg = payload.errorMsg,
        fallbackMessage = "全签奖励暂不可领取",
    )
    if (error != null) return NetWorkResult.Error(error)
    if (payload.status == null && payload.msg.isNullOrBlank()) {
        return NetWorkResult.Error("全签奖励返回结果不完整，请刷新确认是否已领取")
    }
    val message = payload.msg?.trim()?.takeIf { it.isNotEmpty() } ?: FULL_SIGN_REWARD_SUCCESS_MESSAGE
    return NetWorkResult.Success(message)
}

internal fun parseFullSignRewardClaimJson(
    decodedJson: String,
    gson: Gson = Gson(),
): NetWorkResult<String> {
    val payload = try {
        gson.fromJson(decodedJson, SignInHistoryFilterResponse::class.java)
    } catch (e: Exception) {
        null
    } ?: return NetWorkResult.Error("全签奖励返回结果格式异常，请刷新确认是否已领取")
    return parseFullSignRewardClaimPayload(payload)
}

internal const val REWARD_CALENDAR_MONTH_COUNT = 12

internal fun buildRewardCalendarMonths(
    yearTitle: String?,
    months: List<SignInHistoryMonth>,
): List<SignInHistoryMonth> {
    val byMonth = months.mapNotNull { item ->
        item.month.trim().toIntOrNull()
            ?.takeIf { it in 1..REWARD_CALENDAR_MONTH_COUNT }
            ?.let { month -> month to item }
    }.toMap()
    return (1..REWARD_CALENDAR_MONTH_COUNT).map { month ->
        byMonth[month] ?: SignInHistoryMonth(
            id = "",
            year = yearTitle.orEmpty(),
            month = month.toString(),
            img = null,
        )
    }
}

internal fun obtainedRewardMonthCount(months: List<SignInHistoryMonth>): Int =
    months.count { !it.img.isNullOrBlank() }

internal fun isRewardMonthCurrent(
    month: SignInHistoryMonth,
    currentYear: Int,
    currentMonth: Int,
): Boolean = month.year.trim().toIntOrNull() == currentYear &&
    month.month.trim().toIntOrNull() == currentMonth
