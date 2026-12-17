package com.crochetacademy.crochet_academy

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crochetacademy.crochet_academy.data.Catalog
import com.crochetacademy.crochet_academy.data.CatalogJson
import com.crochetacademy.crochet_academy.data.FavoriteEntity
import com.crochetacademy.crochet_academy.data.ProgressEntity
import com.crochetacademy.crochet_academy.data.StudioDatabase
import com.crochetacademy.crochet_academy.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val database = StudioDatabase.get(application)
    private val preferences = UserPreferences(application)

    private val _catalog = MutableStateFlow<Catalog?>(null)
    private val _catalogError = MutableStateFlow(false)
    val catalog: StateFlow<Catalog?> = _catalog
    val catalogError: StateFlow<Boolean> = _catalogError

    val favoriteLessons: StateFlow<Set<String>> = database.favorites().observe()
        .map { rows -> rows.filter { it.kind == KIND_LESSON }.map { it.contentId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val favoritePatterns: StateFlow<Set<String>> = database.favorites().observe()
        .map { rows -> rows.filter { it.kind == KIND_PATTERN }.map { it.contentId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val progress: StateFlow<Map<String, Set<Int>>> = database.progress().observe()
        .map { rows ->
            rows.groupBy { it.contentId }
                .mapValues { entry -> entry.value.map { it.stepIndex }.toSet() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val language: StateFlow<String> = preferences.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en")

    init {
        reloadCatalog()
    }

    fun reloadCatalog() {
        viewModelScope.launch {
            _catalogError.value = false
            runCatching { CatalogJson.load(getApplication()) }
                .onSuccess { _catalog.value = it }
                .onFailure { _catalogError.value = true }
        }
    }

    fun toggleLessonFavorite(id: String) = toggleFavorite(id, KIND_LESSON, favoriteLessons.value)

    fun togglePatternFavorite(id: String) = toggleFavorite(id, KIND_PATTERN, favoritePatterns.value)

    private fun toggleFavorite(id: String, kind: String, current: Set<String>) {
        viewModelScope.launch {
            if (id in current) {
                database.favorites().delete(id)
            } else {
                database.favorites().insert(FavoriteEntity(id, kind))
            }
        }
    }

    fun toggleStep(contentId: String, index: Int) {
        val done = progress.value[contentId].orEmpty().contains(index)
        viewModelScope.launch {
            if (done) {
                database.progress().delete(contentId, index)
            } else {
                database.progress().insert(ProgressEntity(contentId, index))
            }
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { preferences.setLanguage(code) }
    }

    fun resetLearning() {
        viewModelScope.launch {
            database.favorites().clear()
            database.progress().clear()
        }
    }

    companion object {
        const val KIND_LESSON = "lesson"
        const val KIND_PATTERN = "pattern"
    }
}

fun progressStatus(done: Int, total: Int): String = when {
    total <= 0 || done <= 0 -> "notStarted"
    done >= total -> "finished"
    else -> "inProgress"
}
