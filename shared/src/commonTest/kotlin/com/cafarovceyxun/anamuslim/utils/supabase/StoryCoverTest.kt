package com.cafarovceyxun.anamuslim.utils.supabase

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StoryCoverTest {
    private val image = SuggestionMedia("image.jpg")
    private val video = SuggestionMedia("video.mp4", SuggestionMediaType.VIDEO)
    private val autoCover = video.copy(poster = "auto.jpg", poster_auto = true)
    private val chosenCover = video.copy(poster = "chosen.jpg")

    @Test
    fun chosenCoverWinsThenAnImageThenTheFirstVideo() {
        assertEquals(chosenCover, listOf(image, chosenCover).coverItem())
        assertEquals(image, listOf(autoCover, image).coverItem())
        assertEquals(autoCover, listOf(autoCover).coverItem())
        assertEquals(null, emptyList<SuggestionMedia>().coverItem())
    }

    @Test
    fun textCoversOnlyAutomaticVideoCoversAndTextStories() {
        assertTrue(null.showsTextOnCover())
        assertTrue(video.showsTextOnCover())
        assertTrue(autoCover.showsTextOnCover())
        assertFalse(chosenCover.showsTextOnCover())
        assertFalse(image.showsTextOnCover())
    }

    @Test
    fun coverTextSkipsTheGreeting() {
        listOf(
            "və Aleykumus sələm Dua əlavə olundu",
            "və Aleykumus sələm və rahmətullahi və bərakəthu ! Dua əlavə olundu",
            "Və Aleykum salam və rahmətullahi və bərakəthu Dua əlavə olundu",
            "Əs Sələmu aleykum \nDua əlavə olundu",
        ).forEach { assertEquals("Dua əlavə olundu", storyCoverText(it)) }

        assertEquals("Salam yazısı düzəldi", storyCoverText(" Salam yazısı düzəldi "))
        assertEquals("və Aleykumus salam!", storyCoverText("və Aleykumus salam!"))
    }

    @Test
    fun mediaSurvivesTheDatabaseForm() {
        val media = listOf(image, video, autoCover, chosenCover)

        assertEquals(media, Json.decodeFromString<List<SuggestionMedia>>(media.toMediaJson().toString()))
    }
}
