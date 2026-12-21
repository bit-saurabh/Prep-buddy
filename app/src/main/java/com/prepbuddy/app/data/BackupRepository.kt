package com.prepbuddy.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.withTransaction
import java.io.*
import java.time.Clock
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// The only access point for user settings. Hold publication until the Room commit succeeds.
// Re-read after the barrier so a transient value cannot escape after compensation.
internal class SettingsStore(private val disk: DataStore<Preferences>) : DataStore<Preferences> by disk {
    private val barrier = Mutex()
    override val data = disk.data.map { barrier.withLock { disk.data.first() } }.distinctUntilChanged()

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences) =
        barrier.withLock { disk.updateData(transform) }

    suspend fun replace(db: PrepDatabase, value: Preferences, change: suspend (Preferences) -> Unit) {
        var previous: Preferences? = null
        var written = false
        var held = false
        try {
            db.withTransaction {
                // Other repositories can read preferences in a Room transaction, so acquire Room first.
                barrier.lock()
                held = true
                val old = disk.data.first()
                previous = old
                change(old)
                disk.updateData { value }
                written = true
            }
        } catch (failure: Throwable) {
            if (written) disk.updateData { requireNotNull(previous) }
            throw failure
        } finally {
            if (held) barrier.unlock()
        }
    }
}

internal data class SafetyCopy(val file: File, val time: Long)

internal class SafetyFiles(private val folder: File) {
    fun list() = folder.listFiles().orEmpty().mapNotNull { file ->
        if (!file.isFile || file.extension != "json") null else
            file.nameWithoutExtension.substringBefore('-').toLongOrNull()?.let { SafetyCopy(file, it) }
    }.sortedByDescending { it.file.nameWithoutExtension.substringAfter('-').toLongOrNull() ?: 0 }

    fun save(image: BackupImage) {
        check(folder.isDirectory || folder.mkdirs())
        val previous = list()
        val number = (previous.firstOrNull()?.file?.nameWithoutExtension?.substringAfter('-')?.toLongOrNull() ?: 0L) + 1
        val pending = File.createTempFile("safety-", ".tmp", folder)
        try {
            pending.outputStream().use { stream ->
                // Keep the descriptor open until the encoder has flushed and the file is durable.
                image.write(object : FilterOutputStream(stream) {
                    override fun close() = flush()
                    override fun write(b: ByteArray, off: Int, len: Int) = out.write(b, off, len)
                })
                stream.fd.sync()
            }
            check(readBackup(pending.inputStream()) == image)
            check(pending.renameTo(File(folder, "${image.exportedAt}-$number.json")))
            previous.drop(2).forEach { check(it.file.delete()) }
        } finally {
            if (pending.exists()) pending.delete()
        }
    }
}

internal data class ImportPreview(val image: BackupImage, val safety: Boolean)

internal class BackupRepository(
    private val db: PrepDatabase, private val settings: SettingsStore, private val files: SafetyFiles,
    private val events: EventRepository, private val clock: Clock,
    private val exclusive: suspend (suspend () -> Unit) -> Unit = { it() },
    private val refresh: suspend () -> Unit = {},
) {
    private val lock = Mutex()
    private val database get() = db.openHelper.writableDatabase

    private suspend fun <T> operation(code: String, block: suspend () -> T): T = withContext(Dispatchers.IO) {
        lock.withLock {
            try {
                val result = block()
                runCatching { events.record(code) }
                result
            } catch (failure: Exception) {
                runCatching { events.record("BACKUP_FAILED", reason = code) }
                throw failure
            }
        }
    }

    suspend fun copies() = withContext(Dispatchers.IO) { files.list().take(3) }

    suspend fun snapshot() = db.withTransaction {
        BackupImage(clock.millis(), database.captureTables(), settings.data.first())
    }

    suspend fun export(copy: SafetyCopy?, open: () -> OutputStream) = operation("BACKUP_EXPORT") {
        val image = if (copy == null) snapshot() else readBackup(copy.file.inputStream())
        image.validate()
        image.write(open())
    }

    suspend fun preview(copy: SafetyCopy?, open: () -> InputStream) = operation("BACKUP_VALIDATED") {
        ImportPreview(readBackup(copy?.file?.inputStream() ?: open()), copy != null)
    }

    suspend fun confirm(preview: ImportPreview): Boolean =
        operation(if (preview.safety) "BACKUP_RESTORE" else "BACKUP_IMPORT") {
            val image = preview.image
            image.validate()
            withContext(NonCancellable) {
                exclusive {
                    settings.replace(db, image.settings) { previous ->
                        files.save(BackupImage(clock.millis(), database.captureTables(), previous))
                        database.replaceTables(image.tables)
                    }
                }
                // Refresh cannot undo a committed replacement. Report it separately.
                runCatching { refresh() }.onFailure {
                    runCatching { events.record("BACKUP_FAILED", reason = "RESCHEDULE") }
                }.isSuccess
            }
        }
}
