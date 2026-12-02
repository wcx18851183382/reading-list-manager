package com.nuist.setu.readinglist.persistence

import com.nuist.setu.readinglist.domain.Book
import com.nuist.setu.readinglist.domain.Category
import com.nuist.setu.readinglist.domain.ReadingList
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

class FileStorageTest {

    private lateinit var testDir: File
    private lateinit var testFile: File
    private lateinit var storage: FileStorage

    @BeforeEach
    fun setup() {
        testDir = Files.createTempDirectory("reading-list-test").toFile()
        testFile = File(testDir, "test-data.json")
        storage = FileStorage(testFile)
    }

    @AfterEach
    fun cleanup() {
        testDir.deleteRecursively()
    }

    @Test
    fun `should write and read data`() {
        val data = ReadingList()
        data.addBook(Book("Test Book", "Author", 123L))

        storage.write(data)
        val loaded = storage.read()

        loaded shouldNotBe null
        loaded?.getTotalBooks() shouldBe 1
        loaded?.findBook(123L)?.title shouldBe "Test Book"
    }

    @Test
    fun `should return null when file does not exist`() {
        val loaded = storage.read()

        loaded shouldBe null
    }

    @Test
    fun `should create parent directories if needed`() {
        val deepFile = File(testDir, "nested/deep/data.json")
        val deepStorage = FileStorage(deepFile)

        val data = ReadingList()
        data.addBook(Book("Nested", "Author", 1L))
        deepStorage.write(data)

        deepFile.exists() shouldBe true
        deepFile.parentFile.exists() shouldBe true
    }

    @Test
    fun `should create backup on subsequent writes`() {
        val backupFile = File(testDir, "test-data.json.backup")

        // First write
        val data1 = ReadingList()
        data1.addBook(Book("First", "Author", 1L))
        storage.write(data1)
        backupFile.exists() shouldBe false

        // Second write should create backup
        val data2 = ReadingList()
        data2.addBook(Book("Second", "Author", 2L))
        storage.write(data2)
        backupFile.exists() shouldBe true

        // Main file should have the second data
        val loaded = storage.read()
        loaded?.findBook(2L)?.title shouldBe "Second"
    }

    @Test
    fun `should recover from backup if main file is corrupted`() {
        // Write valid data
        val data1 = ReadingList()
        data1.addBook(Book("Original", "Author", 1L))
        storage.write(data1)

        // Write again to create backup (backup will have data1)
        val data2 = ReadingList()
        data2.addBook(Book("Second", "Author", 2L))
        storage.write(data2)

        // Corrupt main file
        testFile.writeText("invalid json {{{")

        // Should recover from backup (which contains data1)
        val loaded = storage.read()
        loaded?.findBook(1L)?.title shouldBe "Original"
    }

    @Test
    fun `should check if file exists`() {
        storage.exists() shouldBe false

        val data = ReadingList()
        storage.write(data)

        storage.exists() shouldBe true
    }

    @Test
    fun `should delete files`() {
        val data1 = ReadingList()
        storage.write(data1)

        val data2 = ReadingList()
        data2.addBook(Book("Test", "Author", 1L))
        storage.write(data2) // Creates backup

        val backupFile = File(testDir, "test-data.json.backup")
        testFile.exists() shouldBe true
        backupFile.exists() shouldBe true

        storage.delete()

        testFile.exists() shouldBe false
        backupFile.exists() shouldBe false
    }

    @Test
    fun `should return correct path`() {
        storage.getPath() shouldBe testFile.absolutePath
    }

    @Test
    fun `should preserve categories across write and read`() {
        val data = ReadingList()
        data.addCategory(Category("Fiction", "Fiction books"))
        data.addCategory(Category("SciFi", parent = "Fiction"))

        storage.write(data)
        val loaded = storage.read()

        loaded?.getCategoryCount() shouldBe 2
        loaded?.findCategory("Fiction")?.description shouldBe "Fiction books"
        loaded?.findCategory("SciFi")?.parent shouldBe "Fiction"
    }
}
