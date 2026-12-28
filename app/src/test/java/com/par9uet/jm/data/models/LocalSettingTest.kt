package com.par9uet.jm.data.models

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalSettingTest {
    @Test
    fun ignoresRemovedAiFieldsInLegacyJson() {
        val legacy = """{"theme":"dark","showAiEntry":true,"aiModel":"notrack-ai"}"""
        val setting = Gson().fromJson(legacy, LocalSetting::class.java)
        assertEquals("dark", setting.theme)
    }
}
