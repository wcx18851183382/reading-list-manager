package com.nuist.setu.readinglist.app

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.option
import com.nuist.setu.readinglist.service.ReadingListService

class CategoryCommand(private val service: ReadingListService) : CliktCommand(
    name = "category",
    help = "Manage categories",
) {
    init {
        subcommands(AddCategory(service), ListCategories(service), RemoveCategory(service))
    }

    override fun run() = Unit
}

class AddCategory(private val service: ReadingListService) : CliktCommand(
    name = "add",
    help = "Add a new category",
) {
    private val name by argument(help = "Category name")
    private val description by option("--description", "-d", help = "Category description")
    private val parent by option("--parent", "-p", help = "Parent category name")

    override fun run() {
        val result = service.addCategory(name, description, parent)
        if (result.isSuccess()) {
            echo("✓ Category added: $name")
        } else {
            echo("✗ Failed: ${(result as com.nuist.setu.readinglist.domain.Result.Failure).error}", err = true)
        }
    }
}

class ListCategories(private val service: ReadingListService) : CliktCommand(
    name = "list",
    help = "List all categories",
) {
    override fun run() {
        val categories = service.listCategories()
        if (categories.isEmpty()) {
            echo("No categories defined.")
        } else {
            echo("Categories (${categories.size}):")
            categories.forEach { category ->
                val indent = if (category.parent != null) "  → " else ""
                echo("$indent${category.name}")
                category.description?.let { echo("    $it") }
            }
        }
    }
}

class RemoveCategory(private val service: ReadingListService) : CliktCommand(
    name = "remove",
    help = "Remove a category; its books move to Uncategorized",
) {
    private val name by argument(help = "Category name")

    override fun run() {
        val result = service.removeCategory(name)
        if (result.isSuccess()) {
            echo("✓ Category removed: $name")
        } else {
            echo("✗ Failed: ${(result as com.nuist.setu.readinglist.domain.Result.Failure).error}", err = true)
        }
    }
}

class StatsCommand(private val service: ReadingListService) : CliktCommand(
    name = "stats",
    help = "Show reading list statistics",
) {
    override fun run() {
        val stats = service.getStatistics()
        echo("Reading List Statistics")
        echo("=".repeat(40))
        echo("Total books: ${stats["total"]}")
        echo("To read: ${stats["toRead"]}")
        echo("Currently reading: ${stats["reading"]}")
        echo("Completed: ${stats["completed"]}")
        echo("Categories: ${stats["categories"]}")
    }
}
