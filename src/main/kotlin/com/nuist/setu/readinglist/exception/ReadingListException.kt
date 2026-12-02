package com.nuist.setu.readinglist.exception

/**
 * Base sealed class for all reading list related exceptions.
 * Using a sealed hierarchy allows exhaustive when expressions.
 */
sealed class ReadingListException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Thrown when a book is not found in the reading list.
 */
class BookNotFoundException(isbn: Long) :
    ReadingListException("Book with ISBN $isbn not found")

/**
 * Thrown when attempting to add a book that already exists (duplicate ISBN).
 */
class DuplicateBookException(isbn: Long) :
    ReadingListException("Book with ISBN $isbn already exists")

/**
 * Thrown when a category is not found.
 */
class CategoryNotFoundException(categoryName: String) :
    ReadingListException("Category '$categoryName' not found")

/**
 * Thrown when attempting to add a category that already exists.
 */
class DuplicateCategoryException(categoryName: String) :
    ReadingListException("Category '$categoryName' already exists")

/**
 * Thrown when input validation fails.
 */
class InvalidInputException(message: String, cause: Throwable? = null) :
    ReadingListException(message, cause)

/**
 * Thrown when a persistence operation fails.
 */
class PersistenceException(message: String, cause: Throwable? = null) :
    ReadingListException(message, cause)

/**
 * Thrown when attempting to create a circular category hierarchy.
 */
class CircularCategoryException(categoryName: String) :
    ReadingListException("Category '$categoryName' would create a circular hierarchy")
