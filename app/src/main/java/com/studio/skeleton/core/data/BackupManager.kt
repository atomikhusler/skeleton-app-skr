package com.studio.skeleton.core.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface BackupContributor {
    val key: String
    suspend fun exportJson(): String
    suspend fun importJson(json: String)
}

@Serializable
data class BackupEnvelope(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long,
    val sections: Map<String, String>,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION: Int = 1
    }
}

class BackupManager(
    private val context: Context,
    private val contributors: List<BackupContributor>,
) {
    private val appContext: Context = context.applicationContext

    private val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportToUri(uri: Uri): SafeResult<Unit> = withContext(Dispatchers.IO) {
        runSafe {
            val sections = buildMap {
                contributors.forEach { contributor ->
                    put(contributor.key, contributor.exportJson())
                }
            }
            val envelope = BackupEnvelope(
                schemaVersion = BackupEnvelope.CURRENT_SCHEMA_VERSION,
                exportedAtEpochMs = System.currentTimeMillis(),
                sections = sections,
            )
            val payload = json.encodeToString(envelope)
            val outputStream = appContext.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Unable to open output stream for backup file.")
            outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(payload)
            }
        }
    }

    suspend fun importFromUri(uri: Uri): SafeResult<Unit> = withContext(Dispatchers.IO) {
        runSafe {
            val inputStream = appContext.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Unable to open input stream for backup file.")
            val rawJson = inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                reader.readText()
            }
            require(rawJson.isNotBlank()) { "Backup file is empty." }

            val envelope = json.decodeFromString<BackupEnvelope>(rawJson)
            require(envelope.schemaVersion in 1..BackupEnvelope.CURRENT_SCHEMA_VERSION) {
                "Unsupported backup schema version: ${envelope.schemaVersion}"
            }

            contributors.forEach { contributor ->
                val sectionJson = envelope.sections[contributor.key]
                if (sectionJson != null) {
                    contributor.importJson(sectionJson)
                }
            }
        }
    }
}
