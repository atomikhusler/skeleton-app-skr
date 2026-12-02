package com.studio.skeleton.features.example

import com.studio.skeleton.core.data.BackupContributor
import com.studio.skeleton.core.data.SafeResult
import com.studio.skeleton.core.data.SampleItem
import com.studio.skeleton.core.data.SampleItemDao
import com.studio.skeleton.core.data.runSafe
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ExampleRepository(
    private val sampleItemDao: SampleItemDao,
) : BackupContributor {
    override val key: String = BACKUP_KEY

    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun observeItems(): Flow<List<SampleItem>> = sampleItemDao.observeAll()

    suspend fun addItem(title: String): SafeResult<Unit> = runSafe {
        val cleanedTitle = title.trim()
        require(cleanedTitle.isNotEmpty()) { "Title cannot be blank." }
        sampleItemDao.insert(SampleItem(title = cleanedTitle))
        Unit
    }

    suspend fun deleteItem(id: Long): SafeResult<Unit> = runSafe {
        sampleItemDao.deleteById(id)
    }

    override suspend fun exportJson(): String {
        val snapshot = sampleItemDao.getAll().map { item ->
            BackupSampleItem(
                id = item.id,
                title = item.title,
                createdAt = item.createdAt,
            )
        }
        return json.encodeToString(snapshot)
    }

    override suspend fun importJson(json: String) {
        val decoded = this.json.decodeFromString<List<BackupSampleItem>>(json)
        val restored = decoded
            .filter { it.title.isNotBlank() }
            .map { dto ->
                SampleItem(
                    id = dto.id,
                    title = dto.title.trim(),
                    createdAt = dto.createdAt,
                )
            }
        sampleItemDao.deleteAll()
        if (restored.isNotEmpty()) {
            sampleItemDao.insertAll(restored)
        }
    }

    @Serializable
    private data class BackupSampleItem(
        val id: Long,
        val title: String,
        val createdAt: Long,
    )

    companion object {
        const val BACKUP_KEY: String = "example_items"
    }
}
