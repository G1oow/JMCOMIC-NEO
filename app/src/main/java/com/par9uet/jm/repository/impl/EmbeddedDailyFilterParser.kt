package com.par9uet.jm.repository.impl

import com.google.gson.JsonParser
import io.github.jukomu.jmcomic.core.constant.JmConstants
import io.github.jukomu.jmcomic.core.crypto.JmCryptoTool

sealed class EmbeddedDirectJsonResult {
    data class Success(val decodedJson: String) : EmbeddedDirectJsonResult()
    data class Failure(val reason: String) : EmbeddedDirectJsonResult()
}

/**
 * 解密内置 API 直连响应的外层信封并返回明文 JSON，不在此处判断业务 status：
 * 业务拒绝（如未满足全签条件）同样说明线路可用，由上层映射回执文案，避免误判换线重投写请求。
 */
internal fun parseEmbeddedDirectDataResponse(
    responseBody: String,
    timestamp: String,
): EmbeddedDirectJsonResult {
    if (responseBody.isBlank()) {
        return EmbeddedDirectJsonResult.Failure("接口响应为空")
    }
    val root = runCatching {
        JsonParser.parseString(responseBody).takeIf { it.isJsonObject }?.asJsonObject
    }.getOrNull() ?: return EmbeddedDirectJsonResult.Failure("接口响应不是有效 JSON")

    val code = root.get("code")?.takeIf { !it.isJsonNull }?.let { element ->
        runCatching { element.asInt }.getOrNull()
    }
    if (code != 200) {
        val errorMsg = root.get("errorMsg")
            ?.takeIf { !it.isJsonNull }
            ?.let { runCatching { it.asString }.getOrNull() }
            ?.takeIf { it.isNotBlank() }
        return EmbeddedDirectJsonResult.Failure(errorMsg ?: "接口返回错误码：${code ?: "未知"}")
    }

    val encodedData = root.get("data")
        ?.takeIf { !it.isJsonNull }
        ?.let { runCatching { it.asString }.getOrNull() }
        ?.takeIf { it.isNotBlank() && it != "[]" }
        ?: return EmbeddedDirectJsonResult.Failure("接口未返回有效数据")

    val decodedJson = try {
        JmCryptoTool.decryptApiResponse(encodedData, timestamp, JmConstants.APP_DATA_SECRET)
    } catch (error: Exception) {
        return EmbeddedDirectJsonResult.Failure("接口数据解密失败：${error.message ?: "未知错误"}")
    }
    val isObject = runCatching {
        JsonParser.parseString(decodedJson).isJsonObject
    }.getOrDefault(false)
    return if (isObject) {
        EmbeddedDirectJsonResult.Success(decodedJson)
    } else {
        EmbeddedDirectJsonResult.Failure("接口解密数据格式异常")
    }
}
