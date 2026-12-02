package com.nuist.setu.readinglist.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CategoryTest {

    @Test
    fun `should create category with name only`() {
        val category = Category(name = "Fiction")

        category.name shouldBe "Fiction"
        category.description shouldBe null
        category.parent shouldBe null
    }

    @Test
    fun `should create category with all fields`() {
        val category = Category(
            name = "Science Fiction",
            description = "Sci-fi books",
            parent = "Fiction",
        )

        category.name shouldBe "Science Fiction"
        category.description shouldBe "Sci-fi books"
        category.parent shouldBe "Fiction"
    }

    @Test
    fun `should reject blank name`() {
        assertThrows<IllegalArgumentException> {
            Category(name = "")
        }

        assertThrows<IllegalArgumentException> {
            Category(name = "   ")
        }
    }

    @Test
    fun `should reject blank parent`() {
        assertThrows<IllegalArgumentException> {
            Category(name = "Child", parent = "")
        }

        assertThrows<IllegalArgumentException> {
            Category(name = "Child", parent = "   ")
        }
    }

    @Test
    fun `should reject self as parent`() {
        assertThrows<IllegalArgumentException> {
            Category(name = "Category", parent = "Category")
        }
    }

    @Test
    fun `should identify root category`() {
        val root = Category(name = "Fiction")
        root.isRoot() shouldBe true
        root.isSubcategory() shouldBe false
    }

    @Test
    fun `should identify subcategory`() {
        val sub = Category(name = "SciFi", parent = "Fiction")
        sub.isRoot() shouldBe false
        sub.isSubcategory() shouldBe true
    }

    @Test
    fun `should update description`() {
        val category = Category(name = "Fiction")
        val updated = category.withDescription("Fiction books")

        updated.description shouldBe "Fiction books"
        updated.name shouldBe category.name
    }

    @Test
    fun `should build full path for root category`() {
        val category = Category(name = "Technology")
        val categories = mapOf("Technology" to category)

        category.fullPath(categories) shouldBe "Technology"
    }

    @Test
    fun `should build full path for subcategory`() {
        val tech = Category(name = "Technology")
        val prog = Category(name = "Programming", parent = "Technology")
        val kotlin = Category(name = "Kotlin", parent = "Programming")

        val categories = mapOf(
            "Technology" to tech,
            "Programming" to prog,
            "Kotlin" to kotlin,
        )

        kotlin.fullPath(categories) shouldBe "Technology > Programming > Kotlin"
        prog.fullPath(categories) shouldBe "Technology > Programming"
        tech.fullPath(categories) shouldBe "Technology"
    }
}
