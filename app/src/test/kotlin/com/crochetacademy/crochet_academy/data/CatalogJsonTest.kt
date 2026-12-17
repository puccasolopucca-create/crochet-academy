package com.crochetacademy.crochet_academy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogJsonTest {
    @Test
    fun bundledCatalogKeepsLessonsPatternsImagesAndTutorials() {
        val root = File("src/main/assets")
        val catalog = CatalogJson.parse(File(root, "content/catalog.json").readText())
        assertEquals(15, catalog.lessons.size)
        assertEquals(12, catalog.patterns.size)
        assertEquals(6, catalog.categories.size)
        assertEquals("hook", catalog.category("beginner")?.art)
        assertEquals(ImageAssetPaths.category("beginner"), catalog.category("beginner")?.image)
        assertEquals(ImageAssetPaths.category("home"), catalog.category("home")?.image)
        assertEquals(1, catalog.patterns.count { it.featured })
        val chain = catalog.lesson("chain-stitch")
        assertEquals("81oLzs9hrlE", chain?.youtubeId)
        assertEquals(ImageAssetPaths.lesson("chain-stitch"), chain?.image)
        assertTrue(chain?.steps?.isNotEmpty() == true)
        assertTrue(chain?.title?.fr != chain?.title?.en)
        assertEquals(null, catalog.lesson("single-crochet")?.youtubeId)
        assertEquals(ImageAssetPaths.pattern("blush-market-tote"), catalog.pattern("blush-market-tote")?.image)
        val images = (
            catalog.lessons.map { it.image } +
                catalog.patterns.map { it.image } +
                catalog.categories.map { it.image }
            ).filterNotNull()
        assertEquals(33, images.size)
        assertEquals(images.size, images.toSet().size)
        images.forEach { path ->
            val asset = catalogImageAsset(path)
            assertTrue(asset?.endsWith(".webp") == true)
            val file = File(root, asset!!)
            assertTrue(path, file.exists())
            val header = file.inputStream().use { it.readNBytes(12) }
            assertEquals('R'.code.toByte(), header[0])
            assertEquals('I'.code.toByte(), header[1])
            assertEquals('F'.code.toByte(), header[2])
            assertEquals('F'.code.toByte(), header[3])
            assertEquals('W'.code.toByte(), header[8])
            assertEquals('E'.code.toByte(), header[9])
            assertEquals('B'.code.toByte(), header[10])
            assertEquals('P'.code.toByte(), header[11])
        }
        val pngBackups = File(root, "images").listFiles { file -> file.extension == "png" }.orEmpty()
        assertEquals(19, pngBackups.size)
        listOf("clothing", "flowers").forEach { id ->
            val file = File(root, "images/categories/$id.webp")
            assertTrue(file.exists())
        }
    }

    @Test
    fun plannedWebpPathsAreUniqueAndDoNotReplaceCurrentPngs() {
        val lessons = listOf(
            "holding-the-hook",
            "chain-stitch",
            "single-crochet",
            "turning-chains",
            "magic-ring",
            "read-a-pattern",
            "double-crochet",
            "shaping",
            "in-the-round",
            "color-changes",
            "granny-square",
            "amigurumi-shaping",
            "textured-stitches",
            "garment-fit",
            "invisible-finish",
        )
        val patterns = listOf(
            "blush-market-tote",
            "cedar-fox",
            "pocket-bear",
            "sleepy-whale",
            "drawstring-pouch",
            "river-scarf",
            "weekend-beanie",
            "meadow-daisy",
            "linen-rose",
            "heirloom-blanket",
            "plant-hanger",
            "linen-coasters",
        )
        val categories = listOf(
            "beginner",
            "intermediate",
            "advanced",
            "amigurumi",
            "bags",
            "home",
            "clothing",
            "flowers",
        )
        val planned = lessons.map { ImageAssetPaths.lesson(it) } +
            patterns.map { ImageAssetPaths.pattern(it) } +
            categories.map { ImageAssetPaths.category(it) }
        assertEquals(35, planned.size)
        assertEquals(planned.size, planned.toSet().size)
        assertTrue(planned.all { catalogImageAsset(it)?.endsWith(".webp") == true })
        assertEquals("assets/images/lessons/holding-the-hook.webp", ImageAssetPaths.lesson("holding-the-hook"))
        assertEquals("assets/images/patterns/blush-market-tote.webp", ImageAssetPaths.pattern("blush-market-tote"))
        assertEquals("assets/images/categories/home.webp", ImageAssetPaths.category("home"))
    }
}
