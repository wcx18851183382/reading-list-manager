package com.nuist.setu.readinglist.service

import com.nuist.setu.readinglist.domain.BookStatus
import com.nuist.setu.readinglist.domain.ReadingList
import com.nuist.setu.readinglist.domain.Result
import com.nuist.setu.readinglist.persistence.FileBasedReadingListRepository
import com.nuist.setu.readinglist.persistence.ReadingListRepository
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

/**
 * Tests for the service layer: business coordination between CLI, domain and persistence.
 * Uses an isolated temporary repository so tests never touch the real home directory.
 */
class ReadingListServiceTest {

    private lateinit var testDir: File
    private lateinit var repository: FileBasedReadingListRepository
    private lateinit var service: ReadingListService

    @BeforeEach
    fun setup() {
        testDir = Files.createTempDirectory("reading-list-service-test").toFile()
        repository = FileBasedReadingListRepository(File(testDir, "reading-list.json"))
        service = ReadingListService(repository)
    }

    @AfterEach
    fun cleanup() {
        testDir.deleteRecursively()
    }

    @Test
    fun `should add a book and list it`() {
        val result = service.addBook("Clean Code", "Robert Martin", 123L, "Programming")

        result.isSuccess() shouldBe true
        service.listBooks().size shouldBe 1
        service.listBooks().first().isbn shouldBe 123L
    }

    @Test
    fun `should reject duplicate ISBN`() {
        service.addBook("First", "Author", 123L)
        val duplicate = service.addBook("Second", "Other", 123L)

        duplicate.isFailure() shouldBe true
        service.listBooks().size shouldBe 1
    }

    @Test
    fun `should remove an existing book`() {
        service.addBook("Clean Code", "Robert Martin", 123L)

        val result = service.removeBook(123L)

        result.isSuccess() shouldBe true
        service.listBooks() shouldBe emptyList()
    }

    @Test
    fun `should fail when removing a missing book`() {
        val result = service.removeBook(999L)

        result.isFailure() shouldBe true
    }

    @Test
    fun `should update book status`() {
        service.addBook("Clean Code", "Robert Martin", 123L)

        val result = service.updateBookStatus(123L, BookStatus.READING)

        result.isSuccess() shouldBe true
        service.listBooks().first().status shouldBe BookStatus.READING
    }

    @Test
    fun `should fail to update status of missing book`() {
        val result = service.updateBookStatus(999L, BookStatus.COMPLETED)

        result.isFailure() shouldBe true
    }

    @Test
    fun `should update book rating`() {
        service.addBook("Clean Code", "Robert Martin", 123L)

        val result = service.updateBookRating(123L, 5)

        result.isSuccess() shouldBe true
        service.listBooks().first().rating shouldBe 5
    }

    @Test
    fun `should reject rating outside 1 to 5`() {
        service.addBook("Clean Code", "Robert Martin", 123L)

        val tooHigh = service.updateBookRating(123L, 6)
        val tooLow = service.updateBookRating(123L, 0)

        tooHigh.isFailure() shouldBe true
        tooLow.isFailure() shouldBe true
    }

    @Test
    fun `should search books by title or author`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        service.addBook("Effective Kotlin", "Marcin Moskala", 456L)

        val byTitle = service.searchBooks("kotlin")
        val byAuthor = service.searchBooks("martin")

        byTitle.size shouldBe 1
        byTitle.first().isbn shouldBe 456L
        byAuthor.size shouldBe 1
        byAuthor.first().isbn shouldBe 123L
    }

    @Test
    fun `should add a category and reject duplicates`() {
        val result = service.addCategory("Fiction", "Fiction books")

        result.isSuccess() shouldBe true
        service.listCategories().size shouldBe 1

        val duplicate = service.addCategory("Fiction")
        duplicate.isFailure() shouldBe true
    }

    @Test
    fun `should reject category with unknown parent`() {
        val result = service.addCategory("SciFi", parent = "MissingParent")

        result.isFailure() shouldBe true
    }

    @Test
    fun `should list root categories`() {
        service.addCategory("Fiction")
        service.addCategory("SciFi", parent = "Fiction")

        val roots = service.getRootCategories()

        roots.size shouldBe 1
        roots.first().name shouldBe "Fiction"
    }

    @Test
    fun `should compute statistics`() {
        service.addBook("To Read Book", "Author", 1L)
        service.addBook("Reading Book", "Author", 2L)
        service.addBook("Done Book", "Author", 3L)
        service.updateBookStatus(2L, BookStatus.READING)
        service.updateBookStatus(3L, BookStatus.COMPLETED)
        service.addCategory("Programming")

        val stats = service.getStatistics()

        stats["total"] shouldBe 3
        stats["toRead"] shouldBe 1
        stats["reading"] shouldBe 1
        stats["completed"] shouldBe 1
        // Three books are filed under the auto-created "Uncategorized" category,
        // plus the explicitly added "Programming" category.
        stats["categories"] shouldBe 2
    }

    @Test
    fun `should move a book to another category`() {
        service.addBook("Clean Code", "Martin", 123L, "Programming")

        val result = service.moveBookToCategory(123L, "Fiction")

        result.isSuccess() shouldBe true
        service.listBooks().first().category shouldBe "Fiction"
    }

    @Test
    fun `should fail to move a missing book`() {
        val result = service.moveBookToCategory(999L, "Fiction")

        result.isFailure() shouldBe true
    }

    @Test
    fun `should remove a category and move its books to uncategorized`() {
        service.addBook("Clean Code", "Martin", 123L, "Programming")

        val result = service.removeCategory("Programming")

        result.isSuccess() shouldBe true
        service.listCategories().none { it.name == "Programming" } shouldBe true
        service.listBooks().first().category shouldBe "Uncategorized"
    }

    @Test
    fun `should fail to remove a missing category`() {
        val result = service.removeCategory("NoSuchCategory")

        result.isFailure() shouldBe true
    }

    @Test
    fun `should filter books by status`() {
        service.addBook("A", "Author", 1L)
        service.addBook("B", "Author", 2L)
        service.updateBookStatus(2L, BookStatus.READING)

        val reading = service.listBooksByStatus(BookStatus.READING)

        reading.size shouldBe 1
        reading.first().isbn shouldBe 2L
    }

    @Test
    fun `should persist changes and reload them from storage`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        service.addCategory("Programming")

        // A fresh service instance over the same repository reloads persisted state.
        val reloaded = ReadingListService(repository)

        reloaded.listBooks().size shouldBe 1
        reloaded.listCategories().size shouldBe 2
    }

    @Test
    fun `should reject blank title as a failure result without throwing`() {
        val result = service.addBook("", "Author", 123L)

        result.isFailure() shouldBe true
        service.listBooks() shouldBe emptyList()
    }

    @Test
    fun `should reject blank author as a failure result without throwing`() {
        val result = service.addBook("Title", "   ", 123L)

        result.isFailure() shouldBe true
        service.listBooks() shouldBe emptyList()
    }

    @Test
    fun `should reject non-positive ISBN as a failure result without throwing`() {
        val result = service.addBook("Title", "Author", 0L)

        result.isFailure() shouldBe true
        service.listBooks() shouldBe emptyList()
    }

    @Test
    fun `should update book notes`() {
        service.addBook("Clean Code", "Martin", 123L)

        val result = service.updateBookNotes(123L, "Re-read chapter two")

        result.isSuccess() shouldBe true
        service.listBooks().first().notes shouldBe "Re-read chapter two"
    }

    @Test
    fun `should persist notes and reload them from storage`() {
        service.addBook("Clean Code", "Martin", 123L)
        service.updateBookNotes(123L, "Solid notes")

        val reloaded = ReadingListService(repository)

        reloaded.listBooks().first().notes shouldBe "Solid notes"
    }

    @Test
    fun `should register default category after removing a category`() {
        service.addBook("Clean Code", "Martin", 123L, "Programming")

        service.removeCategory("Programming")

        val categories = service.listCategories()
        categories.any { it.name == "Uncategorized" } shouldBe true
        service.listBooks().first().category shouldBe "Uncategorized"
    }

    @Test
    fun `should report failure when saving fails instead of silent success`() {
        val failingRepository = object : ReadingListRepository {
            override fun save(readingList: ReadingList): Result<Unit> =
                Result.failure("Simulated write failure")

            override fun load(): Result<ReadingList> = repository.load()

            override fun exists(): Boolean = repository.exists()

            override fun delete(): Result<Unit> = repository.delete()
        }
        val failingService = ReadingListService(failingRepository)

        val result = failingService.addBook("Clean Code", "Martin", 123L)

        result.isFailure() shouldBe true
        (result as Result.Failure).error shouldBe "Simulated write failure"
    }
}
