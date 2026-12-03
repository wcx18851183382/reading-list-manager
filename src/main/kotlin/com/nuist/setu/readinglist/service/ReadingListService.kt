package com.nuist.setu.readinglist.service

import com.nuist.setu.readinglist.domain.Book
import com.nuist.setu.readinglist.domain.BookStatus
import com.nuist.setu.readinglist.domain.Category
import com.nuist.setu.readinglist.domain.ReadingList
import com.nuist.setu.readinglist.domain.Result
import com.nuist.setu.readinglist.persistence.ReadingListRepository

/**
 * Service layer coordinating between CLI, domain, and persistence layers.
 */
class ReadingListService(private val repository: ReadingListRepository) {

    private var readingList: ReadingList = ReadingList()

    init {
        // Load from repository on initialization
        val result = repository.load()
        readingList = result.getOrDefault(ReadingList())
    }

    fun save(): Result<Unit> = repository.save(readingList)

    fun reload(): Result<ReadingList> {
        val result = repository.load()
        if (result.isSuccess()) {
            readingList = result.getOrNull() ?: ReadingList()
        }
        return result
    }

    // Book operations

    fun addBook(
        title: String,
        author: String,
        isbn: Long,
        category: String = ReadingList.DEFAULT_CATEGORY,
    ): Result<Book> {
        val book = try {
            Book(title, author, isbn, category)
        } catch (e: IllegalArgumentException) {
            return Result.failure(e.message ?: "Invalid book input", e)
        }
        return readingList.addBook(book).persist()
    }

    fun removeBook(isbn: Long): Result<Book> {
        return readingList.removeBook(isbn).persist()
    }

    fun listBooks(): List<Book> = readingList.getAllBooks()

    fun updateBookStatus(isbn: Long, status: BookStatus): Result<Book> {
        return readingList.updateBookStatus(isbn, status).persist()
    }

    fun updateBookRating(isbn: Long, rating: Int): Result<Book> {
        return readingList.updateBookRating(isbn, rating).persist()
    }

    fun updateBookNotes(isbn: Long, notes: String): Result<Book> {
        return readingList.updateBookNotes(isbn, notes).persist()
    }

    fun searchBooks(query: String): List<Book> = readingList.searchBooks(query)

    fun listBooksByStatus(status: BookStatus): List<Book> = readingList.getBooksByStatus(status)

    fun moveBookToCategory(isbn: Long, category: String): Result<Book> {
        return readingList.moveBookToCategory(isbn, category).persist()
    }

    // Category operations

    fun addCategory(name: String, description: String? = null, parent: String? = null): Result<Category> {
        val category = try {
            Category(name, description, parent)
        } catch (e: IllegalArgumentException) {
            return Result.failure(e.message ?: "Invalid category input", e)
        }
        return readingList.addCategory(category).persist()
    }

    fun listCategories(): List<Category> = readingList.getAllCategories()

    fun getRootCategories(): List<Category> = readingList.getRootCategories()

    fun removeCategory(name: String): Result<Category> {
        return readingList.removeCategory(name).persist()
    }

    // Statistics

    fun getStatistics(): Map<String, Int> = readingList.getStatistics()

    fun getCurrentReadingList(): ReadingList = readingList

    /**
     * Persists the current state after a successful domain change. If the save
     * fails, the persistence [Result.Failure] is returned instead of silently
     * reporting success, so the CLI can surface the data-loss risk to the user.
     */
    private fun <T> Result<T>.persist(): Result<T> = when (this) {
        is Result.Success -> when (val saved = save()) {
            is Result.Success -> this
            is Result.Failure -> saved
        }
        is Result.Failure -> this
    }
}
