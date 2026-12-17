package com.crochetacademy.crochet_academy.data

import kotlinx.serialization.Serializable

@Serializable
data class LText(
    val en: String = "",
    val fr: String = "",
) {
    fun text(language: String): String = if (language == "fr" && fr.isNotBlank()) fr else en

    fun matches(query: String): Boolean {
        val needle = query.trim()
        if (needle.isEmpty()) return true
        return en.contains(needle, ignoreCase = true) || fr.contains(needle, ignoreCase = true)
    }
}

@Serializable
data class Lesson(
    val id: String,
    val level: String = "beginner",
    val title: LText = LText(),
    val summary: LText = LText(),
    val outcomes: List<LText> = emptyList(),
    val steps: List<LText> = emptyList(),
    val minutes: Int = 0,
    val art: String = "yarn",
    val addedAt: String = "",
    val popular: Boolean = false,
    val image: String? = null,
    val youtubeId: String? = null,
) {
    fun matches(query: String): Boolean {
        if (query.trim().isEmpty()) return true
        return title.matches(query) ||
            summary.matches(query) ||
            outcomes.any { it.matches(query) } ||
            steps.any { it.matches(query) }
    }
}

@Serializable
data class CrochetPattern(
    val id: String,
    val category: String = "homeDecor",
    val level: String = "beginner",
    val title: LText = LText(),
    val summary: LText = LText(),
    val materials: List<LText> = emptyList(),
    val steps: List<LText> = emptyList(),
    val minutes: Int = 0,
    val art: String = "yarn",
    val addedAt: String = "",
    val featured: Boolean = false,
    val recommended: Boolean = false,
    val image: String? = null,
    val youtubeId: String? = null,
) {
    fun matches(query: String): Boolean {
        if (query.trim().isEmpty()) return true
        return title.matches(query) ||
            summary.matches(query) ||
            materials.any { it.matches(query) } ||
            steps.any { it.matches(query) }
    }
}

@Serializable
data class CatalogCategory(
    val id: String,
    val title: LText = LText(),
    val summary: LText = LText(),
    val art: String = "",
    val sortOrder: Int = 0,
    val image: String? = null,
)

@Serializable
data class Catalog(
    val lessons: List<Lesson> = emptyList(),
    val patterns: List<CrochetPattern> = emptyList(),
    val categories: List<CatalogCategory> = emptyList(),
) {
    fun lesson(id: String): Lesson? = lessons.firstOrNull { it.id == id }

    fun pattern(id: String): CrochetPattern? = patterns.firstOrNull { it.id == id }

    fun category(id: String): CatalogCategory? = categories.firstOrNull { it.id == id }

    val featured: CrochetPattern? get() = patterns.firstOrNull { it.featured }

    val popularLessons: List<Lesson> get() = lessons.filter { it.popular }

    val recommendedPatterns: List<CrochetPattern> get() = patterns.filter { it.recommended }

    fun recent(limit: Int = 5): List<LibraryItem> =
        (lessons.map { LibraryItem.LessonItem(it) } + patterns.map { LibraryItem.PatternItem(it) })
            .sortedByDescending { it.addedAt }
            .take(limit)
}

object ImageAssetPaths {
    const val LESSONS = "assets/images/lessons"
    const val PATTERNS = "assets/images/patterns"
    const val CATEGORIES = "assets/images/categories"

    fun lesson(id: String): String = "$LESSONS/$id.webp"

    fun pattern(id: String): String = "$PATTERNS/$id.webp"

    fun category(id: String): String = "$CATEGORIES/$id.webp"
}

fun catalogImageAsset(path: String?): String? {
    val asset = path?.removePrefix("assets/") ?: return null
    val nested = asset.startsWith("images/") && !asset.contains("..")
    val supported = asset.endsWith(".png") || asset.endsWith(".webp")
    return asset.takeIf { nested && supported }
}

sealed interface LibraryItem {
    val id: String
    val addedAt: String
    val title: LText
    val image: String?
    val minutes: Int
    val level: String

    data class LessonItem(val lesson: Lesson) : LibraryItem {
        override val id: String get() = lesson.id
        override val addedAt: String get() = lesson.addedAt
        override val title: LText get() = lesson.title
        override val image: String? get() = lesson.image
        override val minutes: Int get() = lesson.minutes
        override val level: String get() = lesson.level
    }

    data class PatternItem(val pattern: CrochetPattern) : LibraryItem {
        override val id: String get() = pattern.id
        override val addedAt: String get() = pattern.addedAt
        override val title: LText get() = pattern.title
        override val image: String? get() = pattern.image
        override val minutes: Int get() = pattern.minutes
        override val level: String get() = pattern.level
    }
}
