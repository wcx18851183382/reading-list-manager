package com.nuist.setu.readinglist.domain

/**
 * Represents the reading status of a book.
 */
enum class BookStatus {
    /** Book is in the reading list but not started yet. */
    TO_READ,

    /** Book is currently being read. */
    READING,

    /** Book has been finished. */
    COMPLETED,
}
