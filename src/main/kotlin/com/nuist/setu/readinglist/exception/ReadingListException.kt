package com.nuist.setu.readinglist.exception

/**
 * Base sealed class for reading list related exceptions.
 *
 * Expected, recoverable error cases (missing book, duplicate ISBN, invalid input,
 * unknown category, circular hierarchy) are reported through the [Result] type
 * instead of being thrown. This hierarchy is reserved for unexpected failures at
 * the persistence boundary, where a low-level IO or serialization error cannot be
 * expressed as a plain validation message.
 */
sealed class ReadingListException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Thrown when a persistence operation (read, write, delete) fails.
 */
class PersistenceException(message: String, cause: Throwable? = null) :
    ReadingListException(message, cause)
