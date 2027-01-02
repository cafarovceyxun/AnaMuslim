package com.cafarovceyxun.anamuslim.utils.hadith

import com.cafarovceyxun.anamuslim.utils.supabase.DailyContent
import com.cafarovceyxun.anamuslim.utils.supabase.Hadith
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame

class HadithHonorificsTest {

    /** Səbilur-Rəşad 1844: işarədən sonra vergül gəlir, durğu işarələri və boşluqlar yerində qalmalıdır. */
    @Test
    fun signsBecomeWords() {
        assertEquals("سَمِعْتُ الْبَرَاءَ، رَضِيَ اللَّهُ عَنْهُ، يَقُولُ", spellOutHonorifics("سَمِعْتُ الْبَرَاءَ، \uFD41، يَقُولُ"))
        assertEquals("قَالَ اللَّهُ عَزَّ وَجَلَّ: ", spellOutHonorifics("قَالَ اللَّهُ \uFDFF: "))
    }

    /** Hər işarə öz şəxsindədir: «ondan», «ikisindən», «onlardan» bir-birinə qarışmamalıdır. */
    @Test
    fun personAndNumberAreKept() {
        assertEquals("عَائِشَةَ رَضِيَ اللَّهُ عَنْهَا", spellOutHonorifics("عَائِشَةَ \uFD42"))
        assertEquals("ابْنِ عُمَرَ رَضِيَ اللَّهُ عَنْهُمَا", spellOutHonorifics("ابْنِ عُمَرَ \uFD44"))
        assertEquals("الصَّحَابَةِ رَضِيَ اللَّهُ عَنْهُمْ", spellOutHonorifics("الصَّحَابَةِ \uFD43"))
        assertEquals("مَرْيَمَ عَلَيْهَا السَّلَامُ", spellOutHonorifics("مَرْيَمَ \uFD4D"))
    }

    /** `ﷺ` olduğu kimi qalır; işarəsiz mətn yenidən qurulmur. */
    @Test
    fun otherTextIsLeftAlone() {
        val text = "رَسُولُ اللَّهِ ﷺ قَالَ"
        assertSame(text, spellOutHonorifics(text))
        assertFalse(hasHonorificSigns(text))
    }

    /** Redaktorun oxuduğu mətn dəyişməməlidir — bax [displayArabic]. */
    @Test
    fun theStoredTextIsUnchanged() {
        val hadith = Hadith(id = 1, hadith_no = 1, text_ar = "عُمَرَ \uFD44", text_az = "")
        assertEquals("عُمَرَ رَضِيَ اللَّهُ عَنْهُمَا", hadith.displayArabic)
        assertEquals("عُمَرَ \uFD44", hadith.text_ar)
    }

    @Test
    fun theDailyHadithIsSpelledOutToo() {
        val daily = DailyContent(content_type = DailyContent.CONTENT_TYPE_HADITH, text_ar = "tam", text_az = "", excerpt_ar = "اللَّهِ \uFDFF")
        assertEquals("اللَّهِ عَزَّ وَجَلَّ", daily.displayTextAr)
        assertEquals("عُمَرَ رَضِيَ اللَّهُ عَنْهُ", daily.copy(text_ar = "عُمَرَ \uFD41", excerpt_ar = null).displayTextAr)
    }
}
