package com.cafarovceyxun.anamuslim.compose.utils.preferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeAppearanceTest {

    @Test
    fun `nothing stored means the first preset`() {
        assertEquals(HomePreset.DEFAULT, HomePreset.matching(HomeAppearance.parse("")))
        assertEquals(0, HomePreset.DEFAULT.ordinal)
        assertEquals(7, HomePreset.entries.size)
    }

    @Test
    fun `every preset survives a round trip and stays distinguishable`() {
        HomePreset.entries.forEach { preset ->
            val parsed = HomeAppearance.parse(preset.appearance.serialize())
            assertEquals(preset, HomePreset.matching(parsed))
        }
    }

    @Test
    fun `the card size is kept within bounds and does not unmatch a preset`() {
        val small = HomePreset.PANEL.appearance.copy(prayerSize = 20)
        assertEquals(small, HomeAppearance.parse(small.serialize()))
        assertEquals(HomePreset.PANEL, HomePreset.matching(small))
        assertEquals(100, HomeAppearance.parse("prayer_size=900").prayerSize)
        assertEquals(100, HomeAppearance.parse("prayer_size=x").prayerSize)
    }

    /** Rəng dəstini yalnız istifadəçi özü seçir — hazır görünüşlər tətbiqin mövzusunu izləyir. */
    @Test
    fun `every preset follows the app theme`() {
        HomePreset.entries.forEach { assertEquals(HomeColors.NEUTRAL, it.appearance.colors) }
    }

    @Test
    fun `broken or unknown values fall back one by one`() {
        val parsed = HomeAppearance.parse("prayer=ring;guides=qeyri_movcud;;=;colors")

        assertEquals(HomeAppearance(prayer = HomePrayerStyle.RING), parsed)
        assertNull(HomePreset.matching(parsed))
    }

    @Test
    fun `stored keys are unique within a choice`() {
        listOf(
            HomeColors.entries,
            HomeSurface.entries,
            HomeCorners.entries,
            HomeStoriesStyle.entries,
            HomePrayerStyle.entries,
            HomeLunarStyle.entries,
            HomeVerseStyle.entries,
            HomeGuidesStyle.entries,
            HomeReadingStyle.entries,
            HomeListStyle.entries,
        ).forEach { options ->
            assertEquals(options.size, options.distinctBy { (it as HomeStyle).key }.size)
        }
    }

    /** Görünüş dəyişmək istifadəçinin gizlətdiyi bölməni geri gətirməməlidir. */
    @Test
    fun `a preset keeps hidden sections hidden and lists every section once`() {
        val current = HomePreferences.parse("prayer,!suggestions,stories")

        HomePreset.entries.forEach { preset ->
            val layout = preset.layoutFrom(current)

            assertEquals(HomeSection.entries.toSet(), layout.map { it.section }.toSet())
            assertEquals(HomeSection.entries.size, layout.size)
            assertEquals(HomeSection.STORIES, layout.first().section)
            val names = layout.map { it.section }
            assertEquals(names.indexOf(HomeSection.PRAYER) + 1, names.indexOf(HomeSection.LUNAR))
            assertTrue(layout.none { it.section == HomeSection.SUGGESTIONS && it.visible })
        }
    }

    @Test
    fun `presets that show the verse on the page turn its section on`() {
        fun verseVisible(preset: HomePreset) = preset.layoutFrom(HomePreferences.parse(""))
            .single { it.section == HomeSection.VERSE }.visible

        assertTrue(verseVisible(HomePreset.MUSHAF))
        assertTrue(!verseVisible(HomePreset.PANEL))
    }
}
