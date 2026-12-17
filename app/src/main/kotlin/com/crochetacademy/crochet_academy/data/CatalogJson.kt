package com.crochetacademy.crochet_academy.data

import android.content.Context
import kotlinx.serialization.json.Json

object CatalogJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(raw: String): Catalog = json.decodeFromString(raw)

    fun load(context: Context): Catalog {
        val raw = context.assets.open("content/catalog.json").bufferedReader().use { it.readText() }
        return parse(raw)
    }
}
