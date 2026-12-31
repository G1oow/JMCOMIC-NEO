package com.par9uet.jm.repository.impl

import com.par9uet.jm.retrofit.model.NetWorkResult
import com.par9uet.jm.utils.parseFullSignRewardClaimJson
import io.github.jukomu.jmcomic.core.constant.JmConstants
import io.github.jukomu.jmcomic.core.crypto.JmCryptoTool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class EmbeddedDailyFilterParserTest {

    private val timestamp = "1760000000"

    private fun encryptApiData(plainJson: String, ts: String = timestamp): String {
        val keyBytes = JmCryptoTool.md5Hex(ts + JmConstants.APP_DATA_SECRET).toByteArray(StandardCharsets.UTF_8)
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"))
        val encrypted = cipher.doFinal(plainJson.toByteArray(StandardCharsets.UTF_8))
        return Base64.getEncoder().encodeToString(encrypted)
    }

    @Test
    fun decryptsOuterEnvelopeEvenWhenBusinessStatusIsFailure() {
        val plain = """{"status":"fail","msg":"本月尚未满足全签条件"}"""
        val encoded = encryptApiData(plain)
        val body = """{"code":200,"data":"$encoded"}"""

        val parsed = parseEmbeddedDirectDataResponse(body, timestamp)

        assertTrue(parsed is EmbeddedDirectJsonResult.Success)
        val decoded = (parsed as EmbeddedDirectJsonResult.Success).decodedJson
        assertEquals(
            NetWorkResult.Error("本月尚未满足全签条件"),
            parseFullSignRewardClaimJson(decoded),
        )
    }

    @Test
    fun decryptsClaimSuccessPayload() {
        val plain = """{"status":"ok","msg":"领取成功"}"""
        val encoded = encryptApiData(plain)
        val body = """{"code":200,"data":"$encoded"}"""

        val parsed = parseEmbeddedDirectDataResponse(body, timestamp)
        assertTrue(parsed is EmbeddedDirectJsonResult.Success)
        assertEquals(plain, (parsed as EmbeddedDirectJsonResult.Success).decodedJson)
    }

    @Test
    fun failsOnOuterHttpBusinessErrorCodeOrInvalidPayload() {
        val unauthorized = parseEmbeddedDirectDataResponse("""{"code":401,"errorMsg":"请先登录"}""", timestamp)
        assertEquals(EmbeddedDirectJsonResult.Failure("请先登录"), unauthorized)

        assertTrue(parseEmbeddedDirectDataResponse("not json", timestamp) is EmbeddedDirectJsonResult.Failure)
        assertTrue(parseEmbeddedDirectDataResponse("""{"code":200,"data":null}""", timestamp) is EmbeddedDirectJsonResult.Failure)
        assertTrue(parseEmbeddedDirectDataResponse("""{"code":200,"data":"!!!bad-base64!!!"}""", timestamp) is EmbeddedDirectJsonResult.Failure)

        val arrayEncoded = encryptApiData("[1,2]")
        val arrayJson = parseEmbeddedDirectDataResponse(
            """{"code":200,"data":"$arrayEncoded"}""",
            timestamp,
        )
        assertTrue(arrayJson is EmbeddedDirectJsonResult.Failure)
    }
}
