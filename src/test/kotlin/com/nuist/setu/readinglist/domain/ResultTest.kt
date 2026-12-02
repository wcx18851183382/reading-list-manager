package com.nuist.setu.readinglist.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ResultTest {

    @Test
    fun `should create success result`() {
        val result = Result.success(42)

        result.isSuccess() shouldBe true
        result.isFailure() shouldBe false
        result.getOrNull() shouldBe 42
    }

    @Test
    fun `should create failure result`() {
        val result = Result.failure<Int>("Error occurred")

        result.isSuccess() shouldBe false
        result.isFailure() shouldBe true
        result.getOrNull() shouldBe null
    }

    @Test
    fun `should get value from success`() {
        val result = Result.success("Hello")

        result.getOrThrow() shouldBe "Hello"
        result.getOrNull() shouldBe "Hello"
        result.getOrDefault("Default") shouldBe "Hello"
    }

    @Test
    fun `should get default from failure`() {
        val result = Result.failure<String>("Error")

        result.getOrNull() shouldBe null
        result.getOrDefault("Default") shouldBe "Default"
    }

    @Test
    fun `should throw from failure`() {
        val result = Result.failure<String>("Error occurred")

        assertThrows<RuntimeException> {
            result.getOrThrow()
        }
    }

    @Test
    fun `should throw custom exception from failure`() {
        val exception = IllegalStateException("Custom error")
        val result = Result.failure<String>("Error", exception)

        val thrown = assertThrows<IllegalStateException> {
            result.getOrThrow()
        }
        thrown.message shouldBe "Custom error"
    }

    @Test
    fun `should map success value`() {
        val result = Result.success(5)
        val mapped = result.map { it * 2 }

        mapped.isSuccess() shouldBe true
        mapped.getOrNull() shouldBe 10
    }

    @Test
    fun `should not map failure`() {
        val result = Result.failure<Int>("Error")
        val mapped = result.map { it * 2 }

        mapped.isFailure() shouldBe true
        (mapped as Result.Failure).error shouldBe "Error"
    }

    @Test
    fun `should flatMap success value`() {
        val result = Result.success(5)
        val flatMapped = result.flatMap {
            if (it > 0) {
                Result.success(it * 2)
            } else {
                Result.failure("Negative number")
            }
        }

        flatMapped.isSuccess() shouldBe true
        flatMapped.getOrNull() shouldBe 10
    }

    @Test
    fun `should flatMap to failure`() {
        val result = Result.success(-5)
        val flatMapped = result.flatMap {
            if (it > 0) {
                Result.success(it * 2)
            } else {
                Result.failure("Negative number")
            }
        }

        flatMapped.isFailure() shouldBe true
        (flatMapped as Result.Failure).error shouldBe "Negative number"
    }

    @Test
    fun `should not flatMap failure`() {
        val result = Result.failure<Int>("Error")
        val flatMapped = result.flatMap { Result.success(it * 2) }

        flatMapped.isFailure() shouldBe true
        (flatMapped as Result.Failure).error shouldBe "Error"
    }

    @Test
    fun `should execute onSuccess action`() {
        var executed = false
        var value = 0

        Result.success(42).onSuccess {
            executed = true
            value = it
        }

        executed shouldBe true
        value shouldBe 42
    }

    @Test
    fun `should not execute onSuccess for failure`() {
        var executed = false

        Result.failure<Int>("Error").onSuccess {
            executed = true
        }

        executed shouldBe false
    }

    @Test
    fun `should execute onFailure action`() {
        var executed = false
        var error = ""

        Result.failure<Int>("Something went wrong").onFailure {
            executed = true
            error = it
        }

        executed shouldBe true
        error shouldBe "Something went wrong"
    }

    @Test
    fun `should not execute onFailure for success`() {
        var executed = false

        Result.success(42).onFailure {
            executed = true
        }

        executed shouldBe false
    }

    @Test
    fun `should chain operations`() {
        val result = Result.success(10)
            .map { it * 2 }
            .map { it + 5 }
            .flatMap {
                if (it > 20) {
                    Result.success("Large: $it")
                } else {
                    Result.success("Small: $it")
                }
            }

        result.isSuccess() shouldBe true
        result.getOrNull() shouldBe "Large: 25"
    }

    @Test
    fun `should stop chain on failure`() {
        val result = Result.success(10)
            .map { it * 2 }
            .flatMap { Result.failure<Int>("Error occurred") }
            .map { it + 5 } // Should not execute

        result.isFailure() shouldBe true
        (result as Result.Failure).error shouldBe "Error occurred"
    }
}
