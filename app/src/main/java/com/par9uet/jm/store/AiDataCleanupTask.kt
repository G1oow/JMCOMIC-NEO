package com.par9uet.jm.store

import android.content.Context
import com.par9uet.jm.storage.SecureStorage
import com.par9uet.jm.task.AppInitTask
import com.par9uet.jm.task.AppTaskInfo
import com.par9uet.jm.utils.log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * NEO 已取消 App 内 AI 功能，启动时清理旧版本遗留的对话记录、人格面具与 AI 搜索设置，
 * 避免升级后这些数据继续占用加密存储与私有目录。
 */
class AiDataCleanupTask(
    private val secureStorage: SecureStorage,
    context: Context,
) : AppInitTask {
    private val chatDirectory = File(context.filesDir, LEGACY_CHAT_DIRECTORY)

    override suspend fun init() {
        withContext(Dispatchers.IO) {
            LEGACY_STORAGE_KEYS.forEach { key ->
                if (secureStorage.sharedPreferences.contains(key)) {
                    secureStorage.remove(key)
                }
            }
            if (chatDirectory.exists()) {
                chatDirectory.deleteRecursively()
                log("清理旧版 AI 数据", "已移除旧版 AI 对话目录")
            }
        }
    }

    override fun getAppTaskInfo(): AppTaskInfo = AppTaskInfo(
        taskName = "清理旧版 AI 数据",
        sort = 6,
    )

    companion object {
        // 与原 AiChatStorage / PersonaStorage 使用的键保持一致，升级后一次性移除
        private val LEGACY_STORAGE_KEYS = listOf(
            "aiChatConversations",
            "aiSearchSettings",
            "aiPersonas",
            "aiPersonaActiveId",
        )
        private const val LEGACY_CHAT_DIRECTORY = "ai-history"
    }
}
