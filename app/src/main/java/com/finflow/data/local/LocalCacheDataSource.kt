package com.finflow.data.local

import android.content.Context
import com.finflow.data.model.CategoryDto
import com.finflow.data.model.TransactionDto
import com.finflow.data.model.UserProfileDto
import com.finflow.data.model.WalletDto
import com.finflow.data.model.toDto
import com.finflow.domain.model.Category
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.UserProfile
import com.finflow.domain.model.Wallet
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

@Serializable
data class UserCacheSnapshot(
    val profile: UserProfileDto? = null,
    val wallets: List<WalletDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val transactions: List<TransactionDto> = emptyList()
)

class LocalCacheDataSource(
    private val cacheDirProvider: () -> File? = { null }
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Volatile
    private var appFilesDir: File? = null

    @Volatile
    var onSavedListener: (() -> Unit)? = null

    fun init(context: Context) {
        appFilesDir = context.applicationContext.filesDir
    }

    @Synchronized
    fun load(uid: String): UserCacheSnapshot? {
        val file = resolveFile(uid) ?: return null
        if (!file.exists()) return null
        return runCatching {
            val content = file.readText(Charsets.UTF_8)
            if (content.isBlank()) null else json.decodeFromString<UserCacheSnapshot>(content)
        }.getOrNull()
    }

    @Synchronized
    fun save(
        uid: String,
        profile: UserProfile?,
        wallets: List<Wallet>,
        categories: List<Category>,
        transactions: List<Transaction>
    ) {
        val targetFile = resolveFile(uid) ?: return
        val snapshot = UserCacheSnapshot(
            profile = profile?.toDto(),
            wallets = wallets.map { it.toDto() },
            categories = categories.map { it.toDto() },
            transactions = transactions.map { it.toDto() }
        )
        runCatching {
            val encoded = json.encodeToString(snapshot)
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
            tempFile.writeText(encoded, Charsets.UTF_8)
            Files.move(
                tempFile.toPath(),
                targetFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        }.onFailure {
            runCatching { targetFile.writeText(json.encodeToString(snapshot), Charsets.UTF_8) }
        }
        onSavedListener?.invoke()
    }

    private fun resolveFile(uid: String): File? {
        val dir = appFilesDir ?: cacheDirProvider() ?: return null
        if (!dir.exists()) dir.mkdirs()
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "default" }
        return File(dir, "finflow_cache_$safeUid.json")
    }
}
