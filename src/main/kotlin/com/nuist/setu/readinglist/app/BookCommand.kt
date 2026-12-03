package com.nuist.setu.readinglist.app

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.UsageError
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.enum
import com.github.ajalt.clikt.parameters.types.int
import com.github.ajalt.clikt.parameters.types.long
import com.nuist.setu.readinglist.domain.BookStatus
import com.nuist.setu.readinglist.domain.Result
import com.nuist.setu.readinglist.service.ReadingListService

class BookCommand(private val service: ReadingListService) : CliktCommand(
    name = "book",
    help = "Manage books in your reading list",
) {
    init {
        subcommands(
            AddBook(service),
            ListBooks(service),
            RemoveBook(service),
            UpdateBook(service),
            MoveBook(service),
            SearchBook(service),
        )
    }

    override fun run() = Unit
}

class AddBook(private val service: ReadingListService) : CliktCommand(
    name = "add",
    help = "Add a new book",
) {
    private val title by argument(help = "Book title")
    private val author by argument(help = "Author name")
    private val isbn by argument(help = "ISBN number").long()
    private val category by option("--category", "-c", help = "Category").default("Uncategorized")

    override fun run() {
        val result = service.addBook(title, author, isbn, category)
        if (result.isSuccess()) {
            echo("✓ Book added successfully: $title")
        } else {
            echo("✗ Failed: ${(result as Result.Failure).error}", err = true)
        }
    }
}

class ListBooks(private val service: ReadingListService) : CliktCommand(
    name = "list",
    help = "List all books",
) {
    private val status by option("--status", "-s", help = "Filter by reading status")
        .enum<BookStatus>()

    override fun run() {
        val books = status?.let { service.listBooksByStatus(it) } ?: service.listBooks()
        if (books.isEmpty()) {
            echo("No books in your reading list.")
        } else {
            echo("Reading List (${books.size} books):")
            echo("-".repeat(80))
            books.forEach { book ->
                echo("ISBN: ${book.isbn} | ${book.title} by ${book.author}")
                echo("  Category: ${book.category} | Status: ${book.status}")
                book.rating?.let { echo("  Rating: ${"★".repeat(it)}${"☆".repeat(5 - it)}") }
                book.notes?.let { echo("  Notes: $it") }
                echo("-".repeat(80))
            }
        }
    }
}

class RemoveBook(private val service: ReadingListService) : CliktCommand(
    name = "remove",
    help = "Remove a book",
) {
    private val isbn by argument(help = "ISBN number").long()

    override fun run() {
        val result = service.removeBook(isbn)
        if (result.isSuccess()) {
            echo("✓ Book removed successfully")
        } else {
            echo("✗ Failed: ${(result as Result.Failure).error}", err = true)
        }
    }
}

class UpdateBook(private val service: ReadingListService) : CliktCommand(
    name = "update",
    help = "Update book status, rating or notes",
) {
    private val isbn by argument(help = "ISBN number").long()
    private val status by option("--status", "-s", help = "Status: TO_READ, READING, COMPLETED")
        .enum<BookStatus>()
    private val rating by option("--rating", "-r", help = "Rating (1-5)").int()
    private val notes by option("--notes", "-n", help = "Personal notes for the book")

    override fun run() {
        if (status == null && rating == null && notes == null) {
            throw UsageError("Provide at least one of --status, --rating or --notes to update the book.")
        }

        status?.let {
            val result = service.updateBookStatus(isbn, it)
            if (result.isSuccess()) {
                echo("✓ Status updated to $it")
            } else {
                echo("✗ Failed: ${(result as Result.Failure).error}", err = true)
            }
        }

        rating?.let {
            val result = service.updateBookRating(isbn, it)
            if (result.isSuccess()) {
                echo("✓ Rating updated to $it stars")
            } else {
                echo("✗ Failed: ${(result as Result.Failure).error}", err = true)
            }
        }

        notes?.let {
            val result = service.updateBookNotes(isbn, it)
            if (result.isSuccess()) {
                echo("✓ Notes updated")
            } else {
                echo("✗ Failed: ${(result as Result.Failure).error}", err = true)
            }
        }
    }
}

class MoveBook(private val service: ReadingListService) : CliktCommand(
    name = "move",
    help = "Move a book to another category",
) {
    private val isbn by argument(help = "ISBN number").long()
    private val category by option("--category", "-c", help = "Target category").required()

    override fun run() {
        val result = service.moveBookToCategory(isbn, category)
        if (result.isSuccess()) {
            echo("✓ Book moved to $category")
        } else {
            echo("✗ Failed: ${(result as Result.Failure).error}", err = true)
        }
    }
}

class SearchBook(private val service: ReadingListService) : CliktCommand(
    name = "search",
    help = "Search books by title or author (case-insensitive)",
) {
    private val query by argument(help = "Search text matched against title and author")

    override fun run() {
        val books = service.searchBooks(query)
        if (books.isEmpty()) {
            echo("No books match \"$query\".")
        } else {
            echo("Search results (${books.size}):")
            echo("-".repeat(80))
            books.forEach { book ->
                echo("ISBN: ${book.isbn} | ${book.title} by ${book.author}")
                echo("  Category: ${book.category} | Status: ${book.status}")
                echo("-".repeat(80))
            }
        }
    }
}
