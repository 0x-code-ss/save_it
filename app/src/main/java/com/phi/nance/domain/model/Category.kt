package com.phi.nance.domain.model

enum class Category(val label: String) {
    FOOD("Food"),
    TRANSPORT("Transport"),
    SHOPPING("Shopping"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health"),
    BILLS("Bills"),
    OTHER("Other");

    companion object {
        fun fromSlug(slug: String): Category =
            entries.firstOrNull { it.name.equals(slug, ignoreCase = true) } ?: OTHER

        val all: List<Category> get() = entries.toList()
    }
}
