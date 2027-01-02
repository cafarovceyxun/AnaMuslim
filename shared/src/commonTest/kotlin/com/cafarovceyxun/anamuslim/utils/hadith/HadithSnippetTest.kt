package com.cafarovceyxun.anamuslim.utils.hadith

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HadithSnippetTest {

    @Test
    fun findsTheCitationInEverySpelling() {
        assertEquals("Bəqərə", findHadithCitation("…çıxarın} (Bəqərə, 187).", 187..187)?.name)
        assertEquals("Leyl", findHadithCitation("\"asanlaşdırarıq\" sözünədək (Leyl 5-10)", 7..7)?.name)
        assertEquals("Mutaffifin", findHadithCitation("(Mutaffifin surəsi, 6-cı ayətini) zikr etdi", 6..6)?.name)
        assertEquals("Ali-İmran", findHadithCitation("(Ali-İmran, 169-170)", 169..170)?.name)
        assertEquals("Muddəssir", findHadithCitation("sözünə qədər (Muddəssir 1–5) ayələrini", 1..5)?.name)
    }

    @Test
    fun hadithSourceIsNotACitation() {
        assertNull(findHadithCitation("dedi: {{Oxu!}} (Buxari-187).", 187..187))
        assertNull(findHadithCitation("(Nəsai, \"əl-Kubra\"-11135)", 111..111))
    }

    @Test
    fun picksTheCitationOfTheAskedVerse() {
        val text = "{…} (Ən'am, 82) sonra {…} (Loğman, 13) oxudu"
        assertEquals("Loğman", findHadithCitation(text, 13..13)?.name)
        assertNull(findHadithCitation(text, 14..14))
    }

    @Test
    fun snippetSkipsTheChainOfNarrators() {
        val text = "1424. Bizə Affan danışdı, bizə Şu'bə danışdı, dedi:\r\n\"(Bir dəfə) bir kişi Kəhf surəsini oxudu\"."
        assertEquals("… \"(Bir dəfə) bir kişi Kəhf surəsini oxudu\".", hadithListSnippet(text, null))
    }

    @Test
    fun snippetShowsTheTextAroundTheCitation() {
        val text = "1. Bizə danışdı:\n\"" + "uzun hekayət ".repeat(60) + "sonra bu ayət nazil oldu:{Ey iman gətirənlər!} (Maidə, 101)\"."
        val citation = assertNotNull(findHadithCitation(text, 101..101))
        val snippet = hadithListSnippet(text, citation)
        assertTrue("(Maidə, 101)" in snippet, snippet)
        assertTrue(snippet.startsWith("… "), snippet)
        assertFalse('{' in snippet || '}' in snippet, snippet)
    }

    @Test
    fun plainTextWithoutMarksIsKeptWhole() {
        assertEquals("Hədisin mətni", hadithListSnippet("Hədisin  mətni", null))
        assertEquals("", hadithListSnippet("", null))
    }
}
