package com.cafarovceyxun.anamuslim.utils.hadith

import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithVerseLinkEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HadithVerseLinksTest {

    private fun link(
        hadith: Long,
        chapter: Int,
        verses: IntRange?,
        kind: HadithVerseLinkKind = HadithVerseLinkKind.QUOTE,
        repeat: Boolean = false,
    ) = HadithVerseLink(hadith, chapter, verses, kind, repeat)

    @Test
    fun rangeCountsForEveryVerseInside() {
        val index = HadithVerseLinkIndex(listOf(link(1, 2, 285..286)))
        assertEquals(0, index.countForVerse(2, 284))
        assertEquals(1, index.countForVerse(2, 285))
        assertEquals(1, index.countForVerse(2, 286))
        assertEquals(0, index.countForVerse(3, 285))
    }

    @Test
    fun repeatedHadithIsListedOnceButKeepsItsOwnVerses() {
        val index = HadithVerseLinkIndex(listOf(link(1, 33, 23..23), link(2, 33, 23..23, repeat = true)))
        assertEquals(1, index.countForVerse(33, 23))
        assertEquals(1, index.countForChapter(33))
        assertEquals(listOf(1L), index.forVerse(33, 23).map { it.hadithId })
        assertEquals(1, index.forHadith(2).size)
    }

    @Test
    fun oneHadithWithTwoRangesIsOneHadith() {
        val index = HadithVerseLinkIndex(listOf(link(1, 24, 11..20), link(1, 24, 22..22), link(1, 24, 15..16)))
        assertEquals(1, index.countForChapter(24))
        assertEquals(1, index.countForVerse(24, 15))
        assertEquals(1, index.forVerse(24, 15).size)
    }

    @Test
    fun verseListPutsRevelationFirstAndTheChapterLast() {
        val index = HadithVerseLinkIndex(
            listOf(
                link(1, 5, 3..3, HadithVerseLinkKind.CHAPTER),
                link(2, 5, 3..3, HadithVerseLinkKind.QUOTE),
                link(3, 5, 3..3, HadithVerseLinkKind.REVELATION),
            ),
        )
        assertEquals(listOf(3L, 2L, 1L), index.forVerse(5, 3).map { it.hadithId })
    }

    @Test
    fun surahListStartsWithTheWholeSurahThenFollowsVerseOrder() {
        val index = HadithVerseLinkIndex(
            listOf(link(1, 2, 255..255), link(2, 2, 58..58), link(3, 2, null, HadithVerseLinkKind.SURAH)),
        )
        assertEquals(listOf(3L, 2L, 1L), index.forChapter(2).map { it.hadithId })
        assertEquals(0, index.countForVerse(2, 0))
    }

    @Test
    fun hadithShowsItsOwnVersesBeforeTheChapterOnes() {
        val index = HadithVerseLinkIndex(
            listOf(link(1, 2, 30..34, HadithVerseLinkKind.CHAPTER), link(1, 38, 75..75)),
        )
        assertEquals(listOf(38, 2), index.forHadith(1).map { it.chapterNo })
    }

    @Test
    fun rowBecomesALinkAndUnknownKindIsSkipped() {
        val row = HadithVerseLinkEntity(id = 1, hadith_id = 7, chapter_no = 2, verse_no = 190, verse_end = 192, kind = "chapter")
        assertEquals(190..192, row.toLink()?.verses)
        assertEquals(5..5, row.copy(verse_no = 5, verse_end = null).toLink()?.verses)
        assertNull(row.copy(verse_no = null, verse_end = null, kind = "surah").toLink()?.verses)
        assertNull(row.copy(kind = "something-new").toLink())
        assertTrue(HadithVerseLinkKind.entries.all { HadithVerseLinkKind.of(it.key) == it })
    }
}
