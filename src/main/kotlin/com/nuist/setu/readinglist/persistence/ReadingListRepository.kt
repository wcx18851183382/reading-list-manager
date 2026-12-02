package com.nuist.setu.readinglist.persistence

import com.nuist.setu.readinglist.domain.ReadingList
import com.nuist.setu.readinglist.domain.Result

/**
 * Repository interface for reading list persistence.
 * Abstracts the storage mechanism to allow different implementations.
 */
interface ReadingListRepository {
    /**
     * Saves the reading list to persistent storage.
     */
    fun save(readingList: ReadingList): Result<Unit>

    /**
     * Loads the reading list from persistent storage.
     * Returns an empty ReadingList if no data exists.
     */
    fun load(): Result<ReadingList>

    /**
     * Returns true if persisted data exists.
     */
    fun exists(): Boolean

    /**
     * Deletes all persisted data.
     */
    fun delete(): Result<Unit>
}
