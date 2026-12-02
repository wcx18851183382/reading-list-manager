package com.nuist.setu.readinglist.persistence

import com.nuist.setu.readinglist.domain.Book
import com.nuist.setu.readinglist.domain.BookStatus
import com.nuist.setu.readinglist.domain.Category
import com.nuist.setu.readinglist.domain.ReadingList
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

class ReadingListRepositoryTest {

    private lateinit var testDir: File
    private lateinit var testFile: File
    private lateinit var repository: FileBasedReadingListRepository

    @BeforeEach
    fun setup() {
        testDir = Files.createTempDirectory("reading-list-repo-test").toFile()
        testFile = File(testDir, "reading-list.json")
        repository = FileBasedReadingListRepository(testFile)
    }

    @AfterEach
    fun cleanup() {
        testDir.deleteRecursively()
    }

    @Test
    fun `should save and load empty reading list`() {
        val readingList = ReadingList()

        val saveResult = repository.save(readingList)
        saveResult.isSuccess() shouldBe true

        val loadResult = repository.load()
        loadResult.isSuccess() shouldBe true
        loadResult.getOrNull()?.getTotalBooks() shouldBe 0
    }

    @Test
    fun `should save and load reading list with books`() {
        val readingList = ReadingList()
        readingList.addBook(Book("Clean Code", "Robert Martin", 123L))
        readingList.addBook(Book("Effective Java", "Joshua Bloch", 456L, status = BookStatus.READING))

        repository.save(readingList)

        val loadResult = repository.load()
        val loaded = loadResult.getOrNull()

        loaded?.getTotalBooks() shouldBe 2
        loaded?.findBook(123L)?.title shouldBe "Clean Code"
        loaded?.findBook(456L)?.status shouldBe BookStatus.READING
    }

    @Test
    fun `should save and load reading list with categories`() {
        val readingList = ReadingList()
        readingList.addCategory(Category("Fiction", "Fiction books"))
        readingList.addCategory(Category("SciFi", "Science fiction", parent = "Fiction"))

        repository.save(readingList)

        val loadResult = repository.load()
        val loaded = loadResult.getOrNull()

        loaded?.getCategoryCount() shouldBe 2
        loaded?.findCategory("Fiction")?.description shouldBe "Fiction books"
        loaded?.findCategory("SciFi")?.parent shouldBe "Fiction"
    }

    @Test
    fun `should return empty reading list when no data exists`() {
        repository.exists() shouldBe false

        val loadResult = repository.load()

        loadResult.isSuccess() shouldBe true
        loadResult.getOrNull()?.getTotalBooks() shouldBe 0
        loadResult.getOrNull()?.getCategoryCount() shouldBe 0
    }

    @Test
    fun `should check if data exists`() {
        repository.exists() shouldBe false

        repository.save(ReadingList())

        repository.exists() shouldBe true
    }

    @Test
    fun `should delete data`() {
        val readingList = ReadingList()
        readingList.addBook(Book("Test", "Author", 123L))
        repository.save(readingList)

        repository.exists() shouldBe true

        val deleteResult = repository.delete()
        deleteResult.isSuccess() shouldBe true

        repository.exists() shouldBe false
    }

    @Test
    fun `should preserve book properties across save and load`() {
        val readingList = ReadingList()
        readingList.addBook(
            Book(
                title = "Effective Kotlin",
                author = "Marcin Moskala",
                isbn = 789L,
                category = "Programming",
                status = BookStatus.COMPLETED,
                rating = 5,
                notes = "Excellent book on Kotlin best practices",
            ),
        )

        repository.save(readingList)
        val loaded = repository.load().getOrNull()
        val book = loaded?.findBook(789L)

        book?.title shouldBe "Effective Kotlin"
        book?.author shouldBe "Marcin Moskala"
        book?.category shouldBe "Programming"
        book?.status shouldBe BookStatus.COMPLETED
        book?.rating shouldBe 5
        book?.notes shouldBe "Excellent book on Kotlin best practices"
    }

    @Test
    fun `should handle multiple save operations`() {
        val readingList = ReadingList()

        // First save
        readingList.addBook(Book("Book1", "Author1", 1L))
        repository.save(readingList)

        // Second save with more data
        readingList.addBook(Book("Book2", "Author2", 2L))
        repository.save(readingList)

        // Third save with even more data
        readingList.addBook(Book("Book3", "Author3", 3L))
        repository.save(readingList)

        val loaded = repository.load().getOrNull()
        loaded?.getTotalBooks() shouldBe 3
    }

    @Test
    fun `should create repository with default location`() {
        val defaultRepo = FileBasedReadingListRepository.withDefaultLocation()

        val readingList = ReadingList()
        readingList.addBook(Book("Test", "Author", 999L))

        val saveResult = defaultRepo.save(readingList)
        saveResult.isSuccess() shouldBe true

        val loadResult = defaultRepo.load()
        loadResult.isSuccess() shouldBe true
        loadResult.getOrNull()?.findBook(999L)?.title shouldBe "Test"

        // Cleanup
        defaultRepo.delete()
    }
}
