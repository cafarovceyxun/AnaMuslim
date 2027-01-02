package com.cafarovceyxun.anamuslim.utils.hadith

import com.cafarovceyxun.anamuslim.utils.supabase.DuaSourceRef
import com.cafarovceyxun.anamuslim.utils.supabase.Hadith

/**
 * Bitişik yazılan ifadələr (﵁, ﷿ …) və sözlə yazılışı.
 *
 * Səbilur-Rəşadın ərəbcəsində onlar tək simvoldur (Unicode 14). Hədis oxucusunun Osman Taha və Ayət şriftlərində belə
 * simvol yoxdur, iOS-un və Android-in sistem şriftləri də onu tanımır: yerində «?» və ya boş qutu çıxırdı. Yazılış
 * Muheymin cildlərindəki kimidir.
 *
 * `ﷺ` burada yoxdur: köhnə simvoldur, sistem şriftləri onu tanıyır.
 */
private val HONORIFICS: Map<Char, String> = mapOf(
    '\uFD40' to "رَحِمَهُ اللَّهُ",
    '\uFD41' to "رَضِيَ اللَّهُ عَنْهُ",
    '\uFD42' to "رَضِيَ اللَّهُ عَنْهَا",
    '\uFD43' to "رَضِيَ اللَّهُ عَنْهُمْ",
    '\uFD44' to "رَضِيَ اللَّهُ عَنْهُمَا",
    '\uFD45' to "رَضِيَ اللَّهُ عَنْهُنَّ",
    '\uFD47' to "عَلَيْهِ السَّلَامُ",
    '\uFD48' to "عَلَيْهِمُ السَّلَامُ",
    '\uFD49' to "عَلَيْهِمَا السَّلَامُ",
    '\uFD4A' to "عَلَيْهِ الصَّلَاةُ وَالسَّلَامُ",
    '\uFD4D' to "عَلَيْهَا السَّلَامُ",
    '\uFD4E' to "تَبَارَكَ وَتَعَالَى",
    '\uFD4F' to "رَحِمَهُمُ اللَّهُ",
    '\uFDFB' to "جَلَّ جَلَالُهُ",
    '\uFDFE' to "سُبْحَانَهُ وَتَعَالَى",
    '\uFDFF' to "عَزَّ وَجَلَّ",
)

/** [text]-də belə işarə varmı. Adi ərəb hərfləri `\uFD40`-dan əvvəldir, xəritəyə yalnız qalanlar üçün baxılır. */
fun hasHonorificSigns(text: String): Boolean = text.any { it >= '\uFD40' && it in HONORIFICS }

/** [text]-dəki bitişik ifadələri sözlə yazır; belə işarə yoxdursa mətnin özünü qaytarır. */
fun spellOutHonorifics(text: String): String {
    if (!hasHonorificSigns(text)) return text
    return buildString(text.length + 64) {
        text.forEach { char ->
            val words = HONORIFICS[char]
            if (words == null) append(char) else append(words)
        }
    }
}

/**
 * Hədisin ərəbcəsi göstəriləndə, axtarılanda və paylaşılanda işlənən yazılış.
 *
 * ⚠️ Bazaya yazılan yol (redaktor, moderasiya, günün hədisi, duaya əlavə) `text_ar`-ın **özünü** işlədir: açılmış yazılış
 * ora düşsəydi, başqa bir düzəlişi saxlayanda kitabın mətni səssizcə dəyişərdi. Həmin ekranlarda işarəni
 * `honorificSignFontFamily` göstərir.
 */
val Hadith.displayArabic: String get() = spellOutHonorifics(text_ar)

/** Dua, Əsma və bələdçi dəlillərində eyni şey: çıxarış hədisin öz mətnindən kəsilib. */
val DuaSourceRef.displayArabic: String get() = spellOutHonorifics(text_ar)
