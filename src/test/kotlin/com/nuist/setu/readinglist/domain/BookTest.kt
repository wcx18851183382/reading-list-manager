package com.nuist.setu.readinglist.domain

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class BookTest {

    @Test
    fun `should create book with required fields`() {
        val book = Book(
            title = "Clean Code",
            author = "Robert Martin",
            isbn = 9780132350884L,
        )

        book.title shouldBe "Clean Code"
        book.author shouldBe "Robert Martin"
        book.isbn shouldBe 9780132350884L
        book.category shouldBe "Uncategorized"
        book.status shouldBe BookStatus.TO_READ
        book.rating shouldBe null
        book.notes shouldBe null
    }

    @Test
    fun `should create book with all fields`() {
        val book = Book(
            title = "Effective Kotlin",
            author = "Marcin Moskala",
            isbn = 9788395452840L,
            category = "Programming",
            status = BookStatus.READING,
            rating = 5,
            notes = "Excellent book",
        )

        book.title shouldBe "Effective Kotlin"
        book.author shouldBe "Marcin Moskala"
        book.isbn shouldBe 9788395452840L
        book.category shouldBe "Programming"
        book.status shouldBe BookStatus.READING
        book.rating shouldBe 5
        book.notes shouldBe "Excellent book"
    }

    @Test
    fun `should reject blank title`() {
        assertThrows<IllegalArgumentException> {
            Book(title = "", author = "Author", isbn = 123L)
        }

        assertThrows<IllegalArgumentException> {
            Book(title = "   ", author = "Author", isbn = 123L)
        }
    }

    @Test
    fun `should reject blank author`() {
        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "", isbn = 123L)
        }

        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "   ", isbn = 123L)
        }
    }

    @Test
    fun `should reject invalid ISBN`() {
        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "Author", isbn = 0L)
        }

        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "Author", isbn = -123L)
        }
    }

    @Test
    fun `should reject invalid rating`() {
        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "Author", isbn = 123L, rating = 0)
        }

        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "Author", isbn = 123L, rating = 6)
        }

        assertThrows<IllegalArgumentException> {
            Book(title = "Title", author = "Author", isbn = 123L, rating = -1)
        }
    }

    @Test
    fun `should allow valid ratings`() {
        for (rating in 1..5) {
            val book = Book(title = "Title", author = "Author", isbn = 123L, rating = rating)
            book.rating shouldBe rating
        }
    }

    @Test
    fun `should update status`() {
        val book = Book(title = "Title", author = "Author", isbn = 123L)
        val updated = book.withStatus(BookStatus.READING)

        updated.status shouldBe BookStatus.READING
        updated.title shouldBe book.title
        updated.isbn shouldBe book.isbn
    }

    @Test
    fun `should update rating`() {
        val book = Book(title = "Title", author = "Author", isbn = 123L)
        val updated = book.withRating(4)

        updated.rating shouldBe 4
        updated.title shouldBe book.title
    }

    @Test
    fun `should update notes`() {
        val book = Book(title = "Title", author = "Author", isbn = 123L)
        val updated = book.withNotes("Great book!")

        updated.notes shouldBe "Great book!"
        updated.title shouldBe book.title
    }

    @Test
    fun `should update category`() {
        val book = Book(title = "Title", author = "Author", isbn = 123L)
        val updated = book.withCategory("Fiction")

        updated.category shouldBe "Fiction"
        updated.title shouldBe book.title
    }

    @Test
    fun `should reject blank category when updating`() {
        val book = Book(title = "Title", author = "Author", isbn = 123L)

        assertThrows<IllegalArgumentException> {
            book.withCategory("")
        }
    }

    @Test
    fun `should use ISBN for equality`() {
        val book1 = Book(title = "Title1", author = "Author1", isbn = 123L)
        val book2 = Book(title = "Title2", author = "Author2", isbn = 123L)
        val book3 = Book(title = "Title1", author = "Author1", isbn = 456L)

        book1 shouldBe book2
        book1 shouldNotBe book3
    }

    @Test
    fun `should use ISBN for hash code`() {
        val book1 = Book(title = "Title1", author = "Author1", isbn = 123L)
        val book2 = Book(title = "Title2", author = "Author2", isbn = 123L)

        book1.hashCode() shouldBe book2.hashCode()
    }

    @Test
    fun `should work correctly in Set`() {
        val book1 = Book(title = "Title1", author = "Author1", isbn = 123L)
        val book2 = Book(title = "Title2", author = "Author2", isbn = 123L)
        val book3 = Book(title = "Title3", author = "Author3", isbn = 456L)

        val set = mutableSetOf<Book>()
        set.add(book1)
        set.add(book2) // Should not be added (same ISBN)
        set.add(book3)

        set.size shouldBe 2
        set.contains(book1) shouldBe true
        set.contains(book2) shouldBe true
        set.contains(book3) shouldBe true
    }
}
