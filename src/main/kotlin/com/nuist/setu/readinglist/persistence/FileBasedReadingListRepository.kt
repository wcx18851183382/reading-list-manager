package com.nuist.setu.readinglist.persistence

import com.nuist.setu.readinglist.domain.ReadingList
import com.nuist.setu.readinglist.domain.Result
import com.nuist.setu.readinglist.exception.PersistenceException
import java.io.File

/**
 * File-based implementation of ReadingListRepository.
 * Uses JSON serialization and atomic file writes.
 */
@Suppress("TooGenericExceptionCaught")
class FileBasedReadingListRepository(
    private val storage: FileStorage,
) : ReadingListRepository {

    constructor(dataFile: File) : this(FileStorage(dataFile))

    constructor(dataPath: String) : this(File(dataPath))

    override fun save(readingList: ReadingList): Result<Unit> {
        return try {
            storage.write(readingList)
            Result.success(Unit)
        } catch (e: PersistenceException) {
            Result.failure("Failed to save reading list: ${e.message}", e)
        } catch (e: Exception) {
            Result.failure("Unexpected error while saving: ${e.message}", e)
        }
    }

    override fun load(): Result<ReadingList> {
        return try {
            val readingList = storage.read()
            if (readingList != null) {
                Result.success(readingList)
            } else {
                // No data exists, return empty reading list
                Result.success(ReadingList())
            }
        } catch (e: PersistenceException) {
            Result.failure("Failed to load reading list: ${e.message}", e)
        } catch (e: Exception) {
            Result.failure("Unexpected error while loading: ${e.message}", e)
        }
    }

    override fun exists(): Boolean {
        return storage.exists()
    }

    override fun delete(): Result<Unit> {
        return try {
            storage.delete()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to delete data: ${e.message}", e)
        }
    }

    companion object {
        /**
         * Creates a repository with the default data location.
         */
        fun withDefaultLocation(): FileBasedReadingListRepository {
            val userHome = System.getProperty("user.home")
            val dataDir = File(userHome, ".reading-list")
            dataDir.mkdirs()
            val dataFile = File(dataDir, "reading-list.json")
            return FileBasedReadingListRepository(dataFile)
        }
    }
}
