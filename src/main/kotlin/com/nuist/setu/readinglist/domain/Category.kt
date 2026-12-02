package com.nuist.setu.readinglist.domain

import kotlinx.serialization.Serializable

/**
 * Represents a category for organizing books.
 * Supports a parent-child hierarchy.
 *
 * @property name The unique name of the category.
 * @property description Optional description of the category.
 * @property parent The name of the parent category, if this is a subcategory.
 */
@Serializable
data class Category(
    val name: String,
    val description: String? = null,
    val parent: String? = null,
) {
    init {
        require(name.isNotBlank()) { "Category name cannot be blank" }
        parent?.let {
            require(it.isNotBlank()) { "Parent category name cannot be blank" }
            require(it != name) { "Category cannot be its own parent" }
        }
    }

    /**
     * Returns true if this is a root category (no parent).
     */
    fun isRoot(): Boolean = parent == null

    /**
     * Returns true if this is a subcategory (has a parent).
     */
    fun isSubcategory(): Boolean = parent != null

    /**
     * Creates a copy with updated description.
     */
    fun withDescription(newDescription: String): Category = copy(description = newDescription)

    /**
     * Returns the full path of this category (e.g., "Technology > Programming").
     */
    fun fullPath(categories: Map<String, Category>): String {
        val path = mutableListOf(name)
        var current = parent

        while (current != null) {
            path.add(0, current)
            current = categories[current]?.parent
        }

        return path.joinToString(" > ")
    }
}
