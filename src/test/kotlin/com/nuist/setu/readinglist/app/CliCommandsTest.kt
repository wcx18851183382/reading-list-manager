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
}
