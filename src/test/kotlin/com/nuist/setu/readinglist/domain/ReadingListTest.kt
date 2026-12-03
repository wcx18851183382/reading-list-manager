package com.nuist.setu.readinglist.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ReadingListTest {

    private lateinit var readingList: ReadingList

    @BeforeEach
    fun setup() {
        readingList = ReadingList()
    }

    // ===== Book Operations =====

    @Test
    fun `should add book successfully`() {
        val book = Book("Clean Code", "Robert Martin", 9780132350884L)
        val result = readingList.addBook(book)

        result.isSuccess() shouldBe true
        result.getOrNull() shouldBe book
        readingList.getTotalBooks() shouldBe 1
    }

    @Test
    fun `should not add duplicate book`() {
        val book1 = Book("Title", "Author", 123L)
        val book2 = Book("Different Title", "Different Author", 123L)

        readingList.addBook(book1)
        val result = readingList.addBook(book2)

        result.isFailure() shouldBe true
        readingList.getTotalBooks() shouldBe 1
    }

    @Test
    fun `should auto-create category when adding book`() {
        val book = Book("Title", "Author", 123L, category = "Programming")
        readingList.addBook(book)

        readingList.findCategory("Programming") shouldBe Category("Programming")
        readingList.getCategoryCount() shouldBe 1
    }

    @Test
    fun `should remove book successfully`() {
        val book = Book("Title", "Author", 123L)
        readingList.addBook(book)

        val result = readingList.removeBook(123L)

        result.isSuccess() shouldBe true
        result.getOrNull() shouldBe book
        readingList.getTotalBooks() shouldBe 0
    }

    @Test
    fun `should fail to remove non-existent book`() {
        val result = readingList.removeBook(999L)

        result.isFailure() shouldBe true
        (result as Result.Failure).error shouldBe "Book with ISBN 999 not found"
    }

    @Test
    fun `should find book by ISBN`() {
        val book = Book("Title", "Author", 123L)
        readingList.addBook(book)

        val found = readingList.findBook(123L)

        found shouldBe book
    }

    @Test
    fun `should return null for non-existent book`() {
        val found = readingList.findBook(999L)

        found shouldBe null
    }

    @Test
    fun `should update book status`() {
        val book = Book("Title", "Author", 123L)
        readingList.addBook(book)

        val result = readingList.updateBookStatus(123L, BookStatus.READING)

        result.isSuccess() shouldBe true
        result.getOrNull()?.status shouldBe BookStatus.READING
        readingList.findBook(123L)?.status shouldBe BookStatus.READING
    }

    @Test
    fun `should update book rating`() {
        val book = Book("Title", "Author", 123L)
        readingList.addBook(book)

        val result = readingList.updateBookRating(123L, 5)

        result.isSuccess() shouldBe true
        result.getOrNull()?.rating shouldBe 5
        readingList.findBook(123L)?.rating shouldBe 5
    }

    @Test
    fun `should reject invalid rating`() {
        val book = Book("Title", "Author", 123L)
        readingList.addBook(book)

        val result = readingList.updateBookRating(123L, 10)

        result.isFailure() shouldBe true
    }

    @Test
    fun `should update book notes`() {
        val book = Book("Title", "Author", 123L)
        readingList.addBook(book)

        val result = readingList.updateBookNotes(123L, "Great book!")

        result.isSuccess() shouldBe true
        result.getOrNull()?.notes shouldBe "Great book!"
        readingList.findBook(123L)?.notes shouldBe "Great book!"
    }

    @Test
    fun `should move book to category`() {
        val book = Book("Title", "Author", 123L, category = "Old")
        readingList.addBook(book)

        val result = readingList.moveBookToCategory(123L, "New")

        result.isSuccess() shouldBe true
        readingList.findBook(123L)?.category shouldBe "New"
        readingList.findCategory("New") shouldBe Category("New")
    }

    // ===== Category Operations =====

    @Test
    fun `should add category successfully`() {
        val category = Category("Fiction", "Fiction books")
        val result = readingList.addCategory(category)

        result.isSuccess() shouldBe true
        readingList.getCategoryCount() shouldBe 1
        readingList.findCategory("Fiction") shouldBe category
    }

    @Test
    fun `should not add duplicate category`() {
        val category1 = Category("Fiction")
        val category2 = Category("Fiction", "Different description")

        readingList.addCategory(category1)
        val result = readingList.addCategory(category2)

        result.isFailure() shouldBe true
        readingList.getCategoryCount() shouldBe 1
    }

    @Test
    fun `should add subcategory`() {
        readingList.addCategory(Category("Fiction"))
        val result = readingList.addCategory(Category("SciFi", parent = "Fiction"))

        result.isSuccess() shouldBe true
        readingList.getCategoryCount() shouldBe 2
    }

    @Test
    fun `should fail to add subcategory with non-existent parent`() {
        val result = readingList.addCategory(Category("SciFi", parent = "Fiction"))

        result.isFailure() shouldBe true
        (result as Result.Failure).error shouldBe "Parent category 'Fiction' does not exist"
    }

    @Test
    fun `should detect circular category hierarchy`() {
        readingList.addCategory(Category("A"))
        readingList.addCategory(Category("B", parent = "A"))
        readingList.addCategory(Category("C", parent = "B"))

        // Try to make A a child of C (would create A -> B -> C -> A)
        val result = readingList.addCategory(Category("A", parent = "C"))

        result.isFailure() shouldBe true
    }

    @Test
    fun `should remove category and move books to Uncategorized`() {
        val category = Category("Fiction")
        readingList.addCategory(category)
        readingList.addBook(Book("Title", "Author", 123L, category = "Fiction"))

        val result = readingList.removeCategory("Fiction")

        result.isSuccess() shouldBe true
        readingList.findCategory("Fiction") shouldBe null
        readingList.findBook(123L)?.category shouldBe "Uncategorized"
        readingList.findCategory("Uncategorized") shouldBe Category("Uncategorized")
    }

    @Test
    fun `should get all categories in alphabetical order`() {
        readingList.addCategory(Category("Zebra"))
        readingList.addCategory(Category("Apple"))
        readingList.addCategory(Category("Middle"))

        val categories = readingList.getAllCategories()

        categories.size shouldBe 3
        categories[0].name shouldBe "Apple"
        categories[1].name shouldBe "Middle"
        categories[2].name shouldBe "Zebra"
    }

    @Test
    fun `should get root categories only`() {
        readingList.addCategory(Category("Fiction"))
        readingList.addCategory(Category("SciFi", parent = "Fiction"))
        readingList.addCategory(Category("NonFiction"))

        val roots = readingList.getRootCategories()

        roots.size shouldBe 2
        roots.map { it.name }.toSet() shouldBe setOf("Fiction", "NonFiction")
    }

    @Test
    fun `should get subcategories`() {
        readingList.addCategory(Category("Fiction"))
        readingList.addCategory(Category("SciFi", parent = "Fiction"))
        readingList.addCategory(Category("Fantasy", parent = "Fiction"))
        readingList.addCategory(Category("NonFiction"))

        val subs = readingList.getSubcategories("Fiction")

        subs.size shouldBe 2
        subs.map { it.name }.toSet() shouldBe setOf("SciFi", "Fantasy")
    }

    // ===== Query Operations =====

    @Test
    fun `should get all books`() {
        readingList.addBook(Book("Book1", "Author1", 1L))
        readingList.addBook(Book("Book2", "Author2", 2L))
        readingList.addBook(Book("Book3", "Author3", 3L))

        val books = readingList.getAllBooks()

        books.size shouldBe 3
    }

    @Test
    fun `should get books by category`() {
        readingList.addBook(Book("Book1", "Author1", 1L, category = "Fiction"))
        readingList.addBook(Book("Book2", "Author2", 2L, category = "Fiction"))
        readingList.addBook(Book("Book3", "Author3", 3L, category = "NonFiction"))

        val fictionBooks = readingList.getBooksByCategory("Fiction")

        fictionBooks.size shouldBe 2
        fictionBooks.all { it.category == "Fiction" } shouldBe true
    }

    @Test
    fun `should get books by status`() {
        readingList.addBook(Book("Book1", "Author1", 1L, status = BookStatus.TO_READ))
        readingList.addBook(Book("Book2", "Author2", 2L, status = BookStatus.READING))
        readingList.addBook(Book("Book3", "Author3", 3L, status = BookStatus.COMPLETED))

        val readingBooks = readingList.getBooksByStatus(BookStatus.READING)

        readingBooks.size shouldBe 1
        readingBooks[0].status shouldBe BookStatus.READING
    }

    @Test
    fun `should search books by title`() {
        readingList.addBook(Book("Clean Code", "Author1", 1L))
        readingList.addBook(Book("Effective Java", "Author2", 2L))
        readingList.addBook(Book("Clean Architecture", "Author3", 3L))

        val results = readingList.searchBooks("clean")

        results.size shouldBe 2
        results.map { it.title }.toSet() shouldBe setOf("Clean Code", "Clean Architecture")
    }

    @Test
    fun `should search books by author`() {
        readingList.addBook(Book("Book1", "Robert Martin", 1L))
        readingList.addBook(Book("Book2", "Joshua Bloch", 2L))
        readingList.addBook(Book("Book3", "Robert Johnson", 3L))

        val results = readingList.searchBooks("robert")

        results.size shouldBe 2
        results.all { it.author.contains("Robert", ignoreCase = true) } shouldBe true
    }

    // ===== Statistics =====

    @Test
    fun `should get statistics`() {
        readingList.addBook(Book("Book1", "Author", 1L, status = BookStatus.TO_READ))
        readingList.addBook(Book("Book2", "Author", 2L, status = BookStatus.READING))
        readingList.addBook(Book("Book3", "Author", 3L, status = BookStatus.COMPLETED))
        readingList.addBook(Book("Book4", "Author", 4L, status = BookStatus.COMPLETED))
        readingList.addCategory(Category("Fiction"))

        val stats = readingList.getStatistics()

        stats["total"] shouldBe 4
        stats["toRead"] shouldBe 1
        stats["reading"] shouldBe 1
        stats["completed"] shouldBe 2
        stats["categories"] shouldBe 2 // Auto-created "Uncategorized" + "Fiction"
    }

    @Test
    fun `should count books by status`() {
        readingList.addBook(Book("Book1", "Author", 1L, status = BookStatus.COMPLETED))
        readingList.addBook(Book("Book2", "Author", 2L, status = BookStatus.COMPLETED))
        readingList.addBook(Book("Book3", "Author", 3L, status = BookStatus.READING))

        readingList.getBookCountByStatus(BookStatus.COMPLETED) shouldBe 2
        readingList.getBookCountByStatus(BookStatus.READING) shouldBe 1
        readingList.getBookCountByStatus(BookStatus.TO_READ) shouldBe 0
    }
}
