package com.nuist.setu.readinglist.domain

import kotlinx.serialization.Serializable

/**
 * Represents a book in the reading list.
 *
 * @property title The title of the book.
 * @property author The author of the book.
 * @property isbn The ISBN number of the book (used as unique identifier).
 * @property category The category name the book belongs to.
 * @property status The current reading status.
 * @property rating Optional rating (1-5), null if not rated.
 * @property notes Optional personal notes about the book.
 */
@Serializable
data class Book(
    val title: String,
    val author: String,
    val isbn: Long,
    val category: String = "Uncategorized",
    val status: BookStatus = BookStatus.TO_READ,
    val rating: Int? = null,
    val notes: String? = null,
) {
    init {
        require(title.isNotBlank()) { "Book title cannot be blank" }
        require(author.isNotBlank()) { "Book author cannot be blank" }
        require(isbn > 0) { "ISBN must be positive" }
        rating?.let {
            require(it in 1..5) { "Rating must be between 1 and 5" }
        }
    }

    /**
     * Creates a copy of this book with updated status.
     */
    fun withStatus(newStatus: BookStatus): Book = copy(status = newStatus)

    /**
     * Creates a copy of this book with updated rating.
     */
    fun withRating(newRating: Int): Book {
        require(newRating in 1..5) { "Rating must be between 1 and 5" }
        return copy(rating = newRating)
    }

    /**
     * Creates a copy of this book with updated notes.
     */
    fun withNotes(newNotes: String): Book = copy(notes = newNotes)

    /**
     * Creates a copy of this book with updated category.
     */
    fun withCategory(newCategory: String): Book {
        require(newCategory.isNotBlank()) { "Category cannot be blank" }
        return copy(category = newCategory)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Book) return false
        return isbn == other.isbn
    }

    override fun hashCode(): Int = isbn.hashCode()
}
