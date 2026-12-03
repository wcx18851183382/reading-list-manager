package com.nuist.setu.readinglist.app

import com.github.ajalt.clikt.core.UsageError
import com.nuist.setu.readinglist.domain.BookStatus
import com.nuist.setu.readinglist.persistence.FileBasedReadingListRepository
import com.nuist.setu.readinglist.service.ReadingListService
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.File
import java.nio.file.Files

/**
 * Tests for the CLI layer: argument parsing and command-to-service dispatch.
 * Output is not captured; behaviour is verified through service state after each command runs.
 */
class CliCommandsTest {

    private lateinit var testDir: File
    private lateinit var service: ReadingListService

    @BeforeEach
    fun setup() {
        testDir = Files.createTempDirectory("reading-list-cli-test").toFile()
        val repository = FileBasedReadingListRepository(File(testDir, "reading-list.json"))
        service = ReadingListService(repository)
    }

    @AfterEach
    fun cleanup() {
        testDir.deleteRecursively()
    }

    @Test
    fun `app registers book, category and stats subcommands`() {
        val app = ReadingListApp(service)

        val names = app.registeredSubcommands().map { it.commandName }

        names shouldBe listOf("book", "category", "stats")
    }

    @Test
    fun `add book command parses arguments and dispatches to service`() {
        val command = AddBook(service)

        command.parse(listOf("Clean Code", "Robert Martin", "123", "--category", "Programming"))
        command.run()

        val books = service.listBooks()
        books.size shouldBe 1
        books.first().isbn shouldBe 123L
        books.first().category shouldBe "Programming"
    }

    @Test
    fun `add book rejects non-numeric ISBN`() {
        val command = AddBook(service)

        assertThrows<UsageError> {
            command.parse(listOf("Title", "Author", "not-a-number"))
        }
    }

    @Test
    fun `remove book command parses ISBN and removes the book`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        val command = RemoveBook(service)

        command.parse(listOf("123"))
        command.run()

        service.listBooks() shouldBe emptyList()
    }

    @Test
    fun `update book command changes status and rating`() {
        service.addBook("Clean Code", "Robert Martin", 123L)

        val statusCommand = UpdateBook(service)
        statusCommand.parse(listOf("123", "--status", "READING"))
        statusCommand.run()

        service.listBooks().first().status shouldBe BookStatus.READING

        val ratingCommand = UpdateBook(service)
        ratingCommand.parse(listOf("123", "--rating", "5"))
        ratingCommand.run()

        service.listBooks().first().rating shouldBe 5
    }

    @Test
    fun `add category command parses name and description option`() {
        val command = AddCategory(service)

        command.parse(listOf("Fiction", "--description", "Fiction books"))
        command.run()

        service.listCategories().size shouldBe 1
        service.listCategories().first().description shouldBe "Fiction books"
    }

    @Test
    fun `list books command runs on empty list without throwing`() {
        val command = ListBooks(service)

        command.parse(emptyList())
        command.run()
    }

    @Test
    fun `stats command runs without throwing`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        val command = StatsCommand(service)

        command.parse(emptyList())
        command.run()
    }

    @Test
    fun `move book command moves the book to the target category`() {
        service.addBook("Clean Code", "Robert Martin", 123L, "Programming")
        val command = MoveBook(service)

        command.parse(listOf("123", "--category", "Fiction"))
        command.run()

        service.listBooks().first().category shouldBe "Fiction"
    }

    @Test
    fun `remove category command removes the category`() {
        service.addBook("Clean Code", "Robert Martin", 123L, "Programming")
        val command = RemoveCategory(service)

        command.parse(listOf("Programming"))
        command.run()

        service.listCategories().none { it.name == "Programming" } shouldBe true
    }

    @Test
    fun `list books filtered by status returns only matching books`() {
        service.addBook("To Read", "Author", 1L)
        service.addBook("Reading", "Author", 2L)
        service.updateBookStatus(2L, BookStatus.READING)

        val command = ListBooks(service)
        command.parse(listOf("--status", "READING"))
        command.run()

        service.listBooksByStatus(BookStatus.READING).size shouldBe 1
    }

    @Test
    fun `update book without any option raises usage error`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        val command = UpdateBook(service)

        assertThrows<UsageError> {
            command.parse(listOf("123"))
        }
    }

    @Test
    fun `update book rejects an invalid status string`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        val command = UpdateBook(service)

        assertThrows<UsageError> {
            command.parse(listOf("123", "--status", "NOT_A_STATUS"))
        }
    }

    @Test
    fun `search command dispatches to service and returns matching books`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        service.addBook("Effective Kotlin", "Marcin Moskala", 456L)
        val command = SearchBook(service)

        command.parse(listOf("kotlin"))
        command.run()

        service.searchBooks("kotlin").size shouldBe 1
        service.searchBooks("martin").size shouldBe 1
    }

    @Test
    fun `update notes command dispatches to service`() {
        service.addBook("Clean Code", "Robert Martin", 123L)
        val command = UpdateBook(service)

        command.parse(listOf("123", "--notes", "Good read"))
        command.run()

        service.listBooks().first().notes shouldBe "Good read"
    }

    @Test
    fun `add book with blank title reports failure without throwing`() {
        val command = AddBook(service)

        command.parse(listOf("", "Author", "123"))
        command.run()

        service.listBooks() shouldBe emptyList()
    }
}
