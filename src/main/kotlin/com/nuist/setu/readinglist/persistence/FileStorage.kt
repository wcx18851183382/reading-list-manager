package com.nuist.setu.readinglist.persistence

import com.nuist.setu.readinglist.domain.ReadingList
import com.nuist.setu.readinglist.exception.PersistenceException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.moveTo

/**
 * Handles low-level file operations with atomic writes and backup support.
 * Uses a temp-file-then-rename strategy to ensure data integrity.
 */
@Suppress("TooGenericExceptionCaught")
class FileStorage(private val dataFile: File) {

    private val backupFile = File(dataFile.parent, "${dataFile.name}.backup")
    private val tempFile = File(dataFile.parent, "${dataFile.name}.tmp")

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    /**
     * Writes data to file atomically.
     * Process: write to temp file -> create backup -> rename temp to main file.
     */
    fun write(data: ReadingList) {
        try {
            // Ensure parent directory exists
            dataFile.parentFile?.mkdirs()

            // Write to temporary file first
            val jsonString = json.encodeToString(data)
            tempFile.writeText(jsonString, Charsets.UTF_8)

            // Create backup if main file exists
            if (dataFile.exists()) {
                try {
                    dataFile.copyTo(backupFile, overwrite = true)
                } catch (e: IOException) {
                    // Backup failure is not critical, continue with write
                    println("Warning: Failed to create backup: ${e.message}")
                }
            }

            // Atomic rename: temp file becomes the main file
            Path(tempFile.absolutePath).moveTo(Path(dataFile.absolutePath), overwrite = true)
        } catch (e: Exception) {
            // Clean up temp file if something went wrong
            if (tempFile.exists()) {
                tempFile.delete()
            }
            throw PersistenceException("Failed to write data to file: ${dataFile.absolutePath}", e)
        }
    }

    /**
     * Reads data from file. Attempts recovery from backup if main file is corrupted.
     */
    fun read(): ReadingList? {
        return try {
            if (!dataFile.exists()) {
                return null
            }

            val content = dataFile.readText(Charsets.UTF_8)
            json.decodeFromString<ReadingList>(content)
        } catch (e: Throwable) {
            // Try to recover from backup
            if (backupFile.exists()) {
                try {
                    println("Warning: Main file corrupted, attempting recovery from backup")
                    val content = backupFile.readText(Charsets.UTF_8)
                    val data = json.decodeFromString<ReadingList>(content)

                    // Restore backup to main file
                    backupFile.copyTo(dataFile, overwrite = true)
                    return data
                } catch (backupError: Throwable) {
                    throw PersistenceException(
                        "Failed to read data from both main and backup files",
                        backupError as? Exception,
                    )
                }
            }
            throw PersistenceException("Failed to read data from file: ${dataFile.absolutePath}", e as? Exception)
        }
    }

    /**
     * Deletes the data file and backup.
     */
    fun delete() {
        dataFile.delete()
        backupFile.delete()
        tempFile.delete()
    }

    /**
     * Returns true if the data file exists.
     */
    fun exists(): Boolean = dataFile.exists()

    /**
     * Returns the absolute path of the data file.
     */
    fun getPath(): String = dataFile.absolutePath
}
