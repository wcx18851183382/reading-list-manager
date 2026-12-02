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
    fun addBook(title: String, author: String, isbn: Long, category: String = "Uncategorized"): Result<Book> {
        val book = Book(title, author, isbn, category)
        val result = readingList.addBook(book)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    fun removeBook(isbn: Long): Result<Book> {
        val result = readingList.removeBook(isbn)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    fun listBooks(): List<Book> = readingList.getAllBooks()

    fun updateBookStatus(isbn: Long, status: BookStatus): Result<Book> {
        val result = readingList.updateBookStatus(isbn, status)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    fun updateBookRating(isbn: Long, rating: Int): Result<Book> {
        val result = readingList.updateBookRating(isbn, rating)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    fun searchBooks(query: String): List<Book> = readingList.searchBooks(query)

    fun listBooksByStatus(status: BookStatus): List<Book> = readingList.getBooksByStatus(status)

    fun moveBookToCategory(isbn: Long, category: String): Result<Book> {
        val result = readingList.moveBookToCategory(isbn, category)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    // Category operations
    fun addCategory(name: String, description: String? = null, parent: String? = null): Result<Category> {
        val category = Category(name, description, parent)
        val result = readingList.addCategory(category)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    fun listCategories(): List<Category> = readingList.getAllCategories()

    fun getRootCategories(): List<Category> = readingList.getRootCategories()

    fun removeCategory(name: String): Result<Category> {
        val result = readingList.removeCategory(name)
        if (result.isSuccess()) {
            save()
        }
        return result
    }

    // Statistics
    fun getStatistics(): Map<String, Int> = readingList.getStatistics()

    fun getCurrentReadingList(): ReadingList = readingList
}
