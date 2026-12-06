package com.cafarovceyxun.anamuslim.db.entities.hadith

import com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage
import com.cafarovceyxun.anamuslim.utils.supabase.Hadith
import com.cafarovceyxun.anamuslim.utils.supabase.HadithBook
import com.cafarovceyxun.anamuslim.utils.supabase.HadithChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithSubChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithVolume

// Mappers between the commonMain Room entities (`HadithEntities.kt` in :shared) and the
// Supabase network models. `toModel()` applies the hadith content language: in Turkish mode the
// Turkish columns take the place of the Azerbaijani ones (see [HadithContentLanguage]), so a model
// read in Turkish mode must never be written back as Azerbaijani.

fun HadithVolume.toEntity() = HadithVolumeEntity(slug, name, name_ar, author, description, updated_at)
fun HadithVolumeEntity.toModel(turkish: Boolean = HadithContentLanguage.isTurkishNow()) =
    HadithVolume(slug, localized(name, name_tr, turkish), name_ar, author, description, updated_at)

fun HadithBook.toEntity() = HadithBookEntity(slug, volume_slug, book_no, name, name_ar, updated_at)
fun HadithBookEntity.toModel(turkish: Boolean = HadithContentLanguage.isTurkishNow()) =
    HadithBook(slug, volume_slug, book_no, localized(name, name_tr, turkish), name_ar, updated_at)

fun HadithChapter.toEntity() = HadithChapterEntity(slug, book_slug, chapter_no, name, name_ar, updated_at)
fun HadithChapterEntity.toModel(turkish: Boolean = HadithContentLanguage.isTurkishNow()) =
    HadithChapter(slug, book_slug, chapter_no, localized(name, name_tr, turkish), name_ar, updated_at)

fun HadithSubChapter.toEntity() = HadithSubChapterEntity(slug, chapter_slug, sub_chapter_no, name, name_ar, updated_at)
fun HadithSubChapterEntity.toModel(turkish: Boolean = HadithContentLanguage.isTurkishNow()) =
    HadithSubChapter(slug, chapter_slug, sub_chapter_no, localized(name, name_tr, turkish), name_ar, updated_at)

fun Hadith.toEntity() = id?.let { HadithEntity(it, chapter_slug, sub_chapter_slug, hadith_no, text_ar, text_az, source, note, updated_at) }
fun HadithEntity.toModel(turkish: Boolean = HadithContentLanguage.isTurkishNow()): Hadith {
    // Türkcə mətni olmayan hədis bütövlükdə azərbaycanca qalır — mənbə/haşiyə dili mətnlə qarışmasın.
    val tr = turkish && !text_tr.isNullOrBlank()
    return Hadith(
        id, chapter_slug, sub_chapter_slug, hadith_no, text_ar,
        text_az = if (tr) text_tr!! else text_az,
        source = if (tr) source_tr ?: source else source,
        note = if (tr) note_tr else note,
        updated_at = updated_at,
    )
}

/** Türkcə rejimdə türkcə ad (varsa), qalan hallarda azərbaycanca. */
private fun localized(name: String, nameTr: String?, turkish: Boolean): String =
    if (turkish && !nameTr.isNullOrBlank()) nameTr else name
