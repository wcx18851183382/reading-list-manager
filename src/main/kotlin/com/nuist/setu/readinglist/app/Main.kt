package com.nuist.setu.readinglist.app

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.subcommands
import com.nuist.setu.readinglist.persistence.FileBasedReadingListRepository
import com.nuist.setu.readinglist.service.ReadingListService

fun main(args: Array<String>) {
    val repository = FileBasedReadingListRepository.withDefaultLocation()
    val service = ReadingListService(repository)

    ReadingListApp(service).main(args)
}

class ReadingListApp(private val service: ReadingListService) : CliktCommand(
    name = "reading-list",
    help = "A personal reading list manager",
) {

    init {
        subcommands(
            BookCommand(service),
            CategoryCommand(service),
            StatsCommand(service),
        )
    }

    override fun run() {
        // Parent command does nothing on its own
    }
}
