package com.cafarovceyxun.anamuslim.utils

import com.cafarovceyxun.anamuslim.api.ChapterInfoApi
import com.cafarovceyxun.anamuslim.utils.chapterInfo.ChapterInfoUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * The chapter-info `language` arrives from an exported activity / quran.com link and becomes part
 * of a cache file name — it must never carry path parts.
 */
class ChapterInfoLanguageTest {

    @Test
    fun plainLanguageTagsPassThrough() {
        assertEquals("en", ChapterInfoUtils.sanitizeLanguage("en"))
        assertEquals("az", ChapterInfoUtils.sanitizeLanguage(" AZ "))
        assertEquals("pt-br", ChapterInfoUtils.sanitizeLanguage("pt-BR"))
        assertEquals("zh_hans", ChapterInfoUtils.sanitizeLanguage("zh_hans"))
        assertEquals("fil", ChapterInfoUtils.sanitizeLanguage("fil"))
    }

    @Test
    fun anythingElseFallsBackToEnglish() {
        listOf(
            null, "", "   ", "../../x", "..", "en/../../x", "en\\..\\x", "en%2F..",
            "en.json", "e", "english-language-name", "a b", "en\u0000",
        ).forEach { assertEquals("en", ChapterInfoUtils.sanitizeLanguage(it), "input: $it") }
    }

    @Test
    fun onlyMirroredLanguagesAreRequested() {
        // Upstream (and our mirror) hold only English and Arabic; az/tr/ru read English.
        assertEquals("ar", ChapterInfoApi.mirroredLanguage("ar"))
        assertEquals("en", ChapterInfoApi.mirroredLanguage("en"))
        listOf("az", "tr", "ru", "pt-br").forEach {
            assertEquals("en", ChapterInfoApi.mirroredLanguage(it), "input: $it")
        }
    }

    @Test
    fun filePathNeverEscapesItsFolder() {
        val path = ChapterInfoUtils.prepareChapterInfoFilePath("../../../shared_prefs/x", 1)
        assertFalse(".." in path, path)
        assertEquals(2, path.split('/', '\\').size, path)
    }
}
