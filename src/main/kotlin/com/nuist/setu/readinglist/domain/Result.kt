package com.nuist.setu.readinglist.domain

/**
 * Represents the result of an operation that can either succeed or fail.
 * This is used instead of exceptions for expected error cases.
 *
 * @param T The type of the success value.
 */
sealed class Result<out T> {
    /**
     * Represents a successful operation with a value.
     */
    data class Success<T>(val value: T) : Result<T>()

    /**
     * Represents a failed operation with an error message.
     */
    data class Failure(val error: String, val exception: Exception? = null) : Result<Nothing>()

    /**
     * Returns true if this is a Success.
     */
    fun isSuccess(): Boolean = this is Success

    /**
     * Returns true if this is a Failure.
     */
    fun isFailure(): Boolean = this is Failure

    /**
     * Returns the value if Success, or null if Failure.
     */
    fun getOrNull(): T? = when (this) {
        is Success -> value
        is Failure -> null
    }

    /**
     * Returns the value if Success, or throws an exception if Failure.
     */
    fun getOrThrow(): T = when (this) {
        is Success -> value
        is Failure -> throw exception ?: RuntimeException(error)
    }

    /**
     * Returns the value if Success, or the default value if Failure.
     */
    fun getOrDefault(default: @UnsafeVariance T): T = when (this) {
        is Success -> value
        is Failure -> default
    }

    /**
     * Transforms the value if Success, keeping the same Result type if Failure.
     */
    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> Failure(error, exception)
    }

    /**
     * Transforms the value if Success with a function that returns Result.
     */
    fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(value)
        is Failure -> Failure(error, exception)
    }

    /**
     * Executes the given action if this is a Success.
     */
    fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(value)
        return this
    }

    /**
     * Executes the given action if this is a Failure.
     */
    fun onFailure(action: (String) -> Unit): Result<T> {
        if (this is Failure) action(error)
        return this
    }

    companion object {
        /**
         * Creates a Success result.
         */
        fun <T> success(value: T): Result<T> = Success(value)

        /**
         * Creates a Failure result.
         */
        fun <T> failure(error: String, exception: Exception? = null): Result<T> =
            Failure(error, exception)
    }
}
