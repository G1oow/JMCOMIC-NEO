package com.par9uet.jm.utils

import com.par9uet.jm.data.models.SignInHistoryMonth
import com.par9uet.jm.retrofit.model.NetWorkResult
import com.par9uet.jm.retrofit.model.SignInHistoryFilterResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SignInRewardTest {

    @Test
    fun prefersCurrentYearWhenServerReturnsOldestFirst() {
        val titles = listOf("2024", "2025", "2026")

        assertEquals("2026", defaultSignInHistoryYear(titles, currentYear = 2026))
        assertEquals("2025", defaultSignInHistoryYear(titles, currentYear = 2025))
    }

    @Test
    fun fallsBackToLargestYearWhenCurrentYearIsMissing() {
        val titles = listOf("2023", "2025", "2024")

        assertEquals("2025", defaultSignInHistoryYear(titles, currentYear = 2026))
    }

    @Test
    fun fallsBackToFirstOptionForNonNumericOrEmptyTitles() {
        assertEquals("全部", defaultSignInHistoryYear(listOf("全部", "近期"), currentYear = 2026))
        assertEquals(" 2024 ", defaultSignInHistoryYear(listOf(" 2024 ", "非年份"), currentYear = 2026))
        assertNull(defaultSignInHistoryYear(emptyList(), currentYear = 2026))
    }

    @Test
    fun checksFullMonthSignedOnlyWhenNonEmptyAndAllSigned() {
        assertFalse(isMonthFullySigned(emptyList()))
        assertTrue(isMonthFullySigned(listOf(true, true, true)))
        assertFalse(isMonthFullySigned(listOf(true, false)))
    }

    @Test
    fun validatesRewardMonthRange() {
        assertFalse(isValidFullSignRewardMonth(0))
        assertTrue(isValidFullSignRewardMonth(1))
        assertTrue(isValidFullSignRewardMonth(12))
        assertFalse(isValidFullSignRewardMonth(13))
    }

    @Test
    fun scopesLocalFullSignRewardKeyByUserYearAndMonth() {
        assertEquals(fullSignRewardSubmissionKey(1, 2026, 3), fullSignRewardSubmissionKey(1, 2026, 3))
        assertNotEquals(fullSignRewardSubmissionKey(1, 2026, 3), fullSignRewardSubmissionKey(2, 2026, 3))
        assertNotEquals(fullSignRewardSubmissionKey(1, 2026, 3), fullSignRewardSubmissionKey(1, 2025, 3))
        assertNotEquals(fullSignRewardSubmissionKey(1, 2026, 3), fullSignRewardSubmissionKey(1, 2026, 4))
    }

    @Test
    fun detectsObtainedMonthRewardByYearMonthAndImage() {
        val months = listOf(
            SignInHistoryMonth(id = "1", year = "2026", month = "03", img = "https://cdn.example/3.png"),
            SignInHistoryMonth(id = "2", year = "2026", month = "4", img = " "),
            SignInHistoryMonth(id = "3", year = "2025", month = "5", img = "https://cdn.example/old.png"),
        )

        assertTrue(hasObtainedMonthReward(months, year = 2026, month = 3))
        assertFalse(hasObtainedMonthReward(months, year = 2026, month = 4))
        assertFalse(hasObtainedMonthReward(months, year = 2026, month = 5))
        assertTrue(hasObtainedMonthReward(months, year = 2025, month = 5))
    }

    @Test
    fun matchesSdkBusinessErrorRules() {
        assertNull(dailyFilterBusinessError("ok", null, null, null, null, "失败"))
        assertNull(dailyFilterBusinessError("SUCCESS", "200", null, "false", null, "失败"))
        assertNull(dailyFilterBusinessError(null, "200", "已领取", null, null, "失败"))
        assertNull(dailyFilterBusinessError("1", null, null, null, null, "失败"))

        assertEquals(
            "本月尚未满足全签条件",
            dailyFilterBusinessError("error", "200", "本月尚未满足全签条件", null, null, "失败"),
        )
        assertEquals("业务码错误", dailyFilterBusinessError(null, "500", "业务码错误", null, null, "失败"))
        assertEquals("参数异常", dailyFilterBusinessError("ok", "200", "msg", "参数异常", "备用错误", "失败"))
        assertEquals("失败", dailyFilterBusinessError("fail", null, "  ", null, null, "失败"))
    }

    @Test
    fun parsesClaimPayloadReceiptAndFallbackMessage() {
        val success = parseFullSignRewardClaimPayload(
            SignInHistoryFilterResponse(status = "ok", msg = "  全签礼已发放  ")
        )
        assertEquals(NetWorkResult.Success("全签礼已发放"), success)

        val fallback = parseFullSignRewardClaimPayload(
            SignInHistoryFilterResponse(status = "ok", msg = " ")
        )
        assertEquals(NetWorkResult.Success(FULL_SIGN_REWARD_SUCCESS_MESSAGE), fallback)

        val rejected = parseFullSignRewardClaimJson("""{"status":"fail","msg":"本月已领取过全签奖励"}""")
        assertEquals(NetWorkResult.Error("本月已领取过全签奖励"), rejected)
    }

    @Test
    fun rejectsIncompleteOrMalformedClaimJson() {
        assertTrue(parseFullSignRewardClaimJson("{}") is NetWorkResult.Error)
        assertTrue(parseFullSignRewardClaimJson("""{"list":[]}""") is NetWorkResult.Error)
        assertTrue(parseFullSignRewardClaimJson("not json") is NetWorkResult.Error)
        assertTrue(parseFullSignRewardClaimJson("[1,2]") is NetWorkResult.Error)
    }
}
