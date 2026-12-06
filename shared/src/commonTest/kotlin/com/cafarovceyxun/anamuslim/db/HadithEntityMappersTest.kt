package com.cafarovceyxun.anamuslim.db

import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithBookEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.toModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Türkcə rejim məlumat qatında tətbiq olunur — ekranlar yalnız `text_az`/`name` oxuyur, ona görə
 * əvəzləmənin özü burada yoxlanılır.
 */
class HadithEntityMappersTest {

    private val hadith = HadithEntity(
        id = 1, hadith_no = 1, text_ar = "ar", text_az = "az mətn", source = "az mənbə", note = "az qeyd",
        text_tr = "tr metin", source_tr = "tr kaynak", note_tr = null,
    )

    @Test
    fun turkishModeUsesTurkishColumns() {
        val model = hadith.toModel(turkish = true)
        assertEquals("tr metin", model.text_az)
        assertEquals("tr kaynak", model.source)
        // Türkcə qeyd yoxdursa azərbaycanca qeyd türkcə mətnin altına düşməməlidir.
        assertNull(model.note)
        assertEquals("ar", model.text_ar)
    }

    @Test
    fun azerbaijaniModeIgnoresTurkishColumns() {
        val model = hadith.toModel(turkish = false)
        assertEquals("az mətn", model.text_az)
        assertEquals("az mənbə", model.source)
        assertEquals("az qeyd", model.note)
    }

    @Test
    fun hadithWithoutTurkishTextStaysAzerbaijaniWhole() {
        // Əslən türkcə cild (my1) və ya hələ sinxron olunmamış baza: mətn, mənbə və qeyd birlikdə qalır.
        val model = hadith.copy(text_tr = " ", source_tr = "tr kaynak").toModel(turkish = true)
        assertEquals("az mətn", model.text_az)
        assertEquals("az mənbə", model.source)
        assertEquals("az qeyd", model.note)
    }

    @Test
    fun turkishMissingSourceFallsBackToAzerbaijani() {
        val model = hadith.copy(source_tr = null).toModel(turkish = true)
        assertEquals("tr metin", model.text_az)
        assertEquals("az mənbə", model.source)
    }

    @Test
    fun levelNamesFallBackWhenNoTurkishName() {
        val book = HadithBookEntity(slug = "b", volume_slug = "v", book_no = 1, name = "İman kitabı", name_tr = "İman Kitabı")
        assertEquals("İman Kitabı", book.toModel(turkish = true).name)
        assertEquals("İman kitabı", book.toModel(turkish = false).name)
        assertEquals("İman kitabı", book.copy(name_tr = null).toModel(turkish = true).name)
    }
}
