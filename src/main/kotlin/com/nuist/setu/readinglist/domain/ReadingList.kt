package com.nuist.setu.readinglist.domain

import kotlinx.serialization.Serializable

/**
 * Main container for managing books and categories.
 * Uses two non-trivial data structures:
 * - MutableSet<Book> for O(1) lookup and automatic deduplication by ISBN
 * - MutableMap<String, Category> (TreeMap) for alphabetically sorted categories
 */
@Serializable
data class ReadingList(
    private val books: MutableSet<Book> = mutableSetOf(),
    private val categories: MutableMap<String, Category> = sortedMapOf(),
) {

    // ===== Book Operations =====

    /**
     * Adds a book to the reading list.
     * @throws DuplicateBookException if a book with the same ISBN already exists.
     */
    fun addBook(book: Book): Result<Book> {
        if (books.any { it.isbn == book.isbn }) {
            return Result.failure("Book with ISBN ${book.isbn} already exists")
        }

        // Auto-create category if it doesn't exist
        if (!categories.containsKey(book.category)) {
            categories[book.category] = Category(book.category)
        }

        books.add(book)
        return Result.success(book)
    }

    /**
     * Removes a book by ISBN.
     * @throws BookNotFoundException if the book doesn't exist.
     */
    fun removeBook(isbn: Long): Result<Book> {
        val book = books.find { it.isbn == isbn }
            ?: return Result.failure("Book with ISBN $isbn not found")

        books.remove(book)
        return Result.success(book)
    }

    /**
     * Finds a book by ISBN.
     */
    fun findBook(isbn: Long): Book? = books.find { it.isbn == isbn }

    /**
     * Updates a book's status.
     */
    fun updateBookStatus(isbn: Long, status: BookStatus): Result<Book> {
        val book = findBook(isbn)
            ?: return Result.failure("Book with ISBN $isbn not found")

        books.remove(book)
        val updated = book.withStatus(status)
        books.add(updated)
        return Result.success(updated)
    }

    /**
     * Updates a book's rating.
     */
    fun updateBookRating(isbn: Long, rating: Int): Result<Book> {
        if (rating !in 1..5) {
            return Result.failure("Rating must be between 1 and 5")
        }

        val book = findBook(isbn)
            ?: return Result.failure("Book with ISBN $isbn not found")

        books.remove(book)
        val updated = book.withRating(rating)
        books.add(updated)
        return Result.success(updated)
    }

    /**
     * Updates a book's notes.
     */
    fun updateBookNotes(isbn: Long, notes: String): Result<Book> {
        val book = findBook(isbn)
            ?: return Result.failure("Book with ISBN $isbn not found")

        books.remove(book)
        val updated = book.withNotes(notes)
        books.add(updated)
        return Result.success(updated)
    }

    /**
     * Moves a book to a different category.
     */
    fun moveBookToCategory(isbn: Long, categoryName: String): Result<Book> {
        if (categoryName.isBlank()) {
            return Result.failure("Category name cannot be blank")
        }

        val book = findBook(isbn)
            ?: return Result.failure("Book with ISBN $isbn not found")

        // Auto-create category if it doesn't exist
        if (!categories.containsKey(categoryName)) {
            categories[categoryName] = Category(categoryName)
        }

        books.remove(book)
        val updated = book.withCategory(categoryName)
        books.add(updated)
        return Result.success(updated)
    }

    // ===== Category Operations =====

    /**
     * Adds a category.
     * @throws DuplicateCategoryException if the category already exists.
     */
    fun addCategory(category: Category): Result<Category> {
        if (categories.containsKey(category.name)) {
            return Result.failure("Category '${category.name}' already exists")
        }

        // Check parent exists if specified
        category.parent?.let { parentName ->
            if (!categories.containsKey(parentName)) {
                return Result.failure("Parent category '$parentName' does not exist")
            }

            // Check for circular reference
            if (wouldCreateCircularHierarchy(category.name, parentName)) {
                return Result.failure("Would create circular category hierarchy")
            }
        }

        categories[category.name] = category
        return Result.success(category)
    }

    /**
     * Removes a category. Books in this category will be moved to "Uncategorized".
     */
    fun removeCategory(name: String): Result<Category> {
        val category = categories[name]
            ?: return Result.failure("Category '$name' not found")

        // Move books to "Uncategorized"
        books.filter { it.category == name }.forEach { book ->
            books.remove(book)
            books.add(book.withCategory("Uncategorized"))
        }

        // Update child categories to have no parent
        categories.values.filter { it.parent == name }.forEach { child ->
            categories[child.name] = child.copy(parent = null)
        }

        categories.remove(name)
        return Result.success(category)
    }

    /**
     * Finds a category by name.
     */
    fun findCategory(name: String): Category? = categories[name]

    /**
     * Returns all categories in alphabetical order (thanks to TreeMap).
     */
    fun getAllCategories(): List<Category> = categories.values.toList()

    /**
     * Returns root categories (no parent) in alphabetical order.
     */
    fun getRootCategories(): List<Category> =
        categories.values.filter { it.isRoot() }.toList()

    /**
     * Returns subcategories of a given category.
     */
    fun getSubcategories(parentName: String): List<Category> =
        categories.values.filter { it.parent == parentName }.toList()

    /**
     * Checks if adding a parent would create a circular hierarchy.
     */
    private fun wouldCreateCircularHierarchy(categoryName: String, parentName: String): Boolean {
        var current: String? = parentName
        val visited = mutableSetOf<String>()

        while (current != null) {
            if (current == categoryName) return true
            if (visited.contains(current)) return true
            visited.add(current)
            current = categories[current]?.parent
        }

        return false
    }

    // ===== Query Operations =====

    /**
     * Returns all books in insertion order.
     */
    fun getAllBooks(): List<Book> = books.toList()

    /**
     * Returns books in a specific category.
     */
    fun getBooksByCategory(categoryName: String): List<Book> =
        books.filter { it.category == categoryName }.toList()

    /**
     * Returns books with a specific status.
     */
    fun getBooksByStatus(status: BookStatus): List<Book> =
        books.filter { it.status == status }.toList()

    /**
     * Returns books by author.
     */
    fun getBooksByAuthor(author: String): List<Book> =
        books.filter { it.author.contains(author, ignoreCase = true) }.toList()

    /**
     * Searches books by title or author.
     */
    fun searchBooks(query: String): List<Book> =
        books.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.author.contains(query, ignoreCase = true)
        }.toList()

    // ===== Statistics =====

    /**
     * Returns the total number of books.
     */
    fun getTotalBooks(): Int = books.size

    /**
     * Returns the number of books with a specific status.
     */
    fun getBookCountByStatus(status: BookStatus): Int =
        books.count { it.status == status }

    /**
     * Returns the number of categories.
     */
    fun getCategoryCount(): Int = categories.size

    /**
     * Returns statistics as a map.
     */
    fun getStatistics(): Map<String, Int> = mapOf(
        "total" to books.size,
        "toRead" to getBookCountByStatus(BookStatus.TO_READ),
        "reading" to getBookCountByStatus(BookStatus.READING),
        "completed" to getBookCountByStatus(BookStatus.COMPLETED),
        "categories" to categories.size,
    )
}
