package com.par9uet.jm.store

import com.google.gson.JsonParser
import com.par9uet.jm.data.models.LocalSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {
    private val manager = BackupManager()

    @Test
    fun createdBackupContainsNoAiSections() {
        val json = manager.createBackup(
            localSetting = LocalSetting(theme = "dark"),
            options = BackupContentOptions(),
            protectionType = BACKUP_PROTECTION_PASSWORD,
            password = "1234",
        )
        val root = JsonParser.parseString(json).asJsonObject
        val data = root.getAsJsonObject("data")
        assertTrue(data.has("localSetting"))
        assertFalse(data.has("aiChats"))
        assertFalse(data.has("aiPersonas"))
        val meta = root.getAsJsonObject("meta")
        assertFalse(meta.has("includeAiChats"))
        assertFalse(meta.has("includePersonas"))
    }

    @Test
    fun legacyBackupWithAiSectionsStillParsesOtherContent() {
        val legacy = """
            {
              "meta": {
                "version": 4,
                "timestamp": 1730000000000,
                "protectionType": "password",
                "passwordHash": "abc",
                "includeLocalSetting": true,
                "includeDownloadPath": false,
                "includeAiChats": true,
                "includePersonas": true,
                "includeComicCache": false,
                "comicCacheCount": 0
              },
              "data": {
                "localSetting": { "theme": "dark" },
                "aiChats": [ { "id": "c1", "messages": [] } ],
                "aiPersonas": [ { "id": "p1", "name": "assistant" } ]
              }
            }
        """.trimIndent()
        val backup = manager.parseBackup(legacy).getOrThrow()
        assertTrue(backup.meta.includeLocalSetting)
        assertEquals("dark", manager.extractLocalSetting(backup)?.theme)
        assertTrue(backup.data.has("aiChats"))
    }

    @Test
    fun contentOptionsIsEmptyWhenNothingSelected() {
        assertTrue(BackupContentOptions(includeLocalSetting = false).isEmpty)
        assertFalse(BackupContentOptions().isEmpty)
    }
}
