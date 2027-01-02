package com.cafarovceyxun.anamuslim.db.entities.hadith

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

// NOTE: the `toEntity()` / `toModel()` mappers between these entities and the Supabase
// (`utils.supabase`) models live in the app module (`HadithEntityMappers.kt`, same package),
// because those models are Android `@Parcelize`/`Parcelable` and not yet in commonMain.

@Serializable
@Entity(tableName = "hadith_volumes")
data class HadithVolumeEntity(
    @PrimaryKey val slug: String,
    val name: String,
    val name_ar: String? = null,
    val author: String? = null,
    val description: String? = null,
    val updated_at: String? = null,
    /** Türkcə ad — yalnız türkcə rejim seçiləndə endirilir, bax [com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage]. */
    val name_tr: String? = null,
)

@Serializable
@Entity(
    tableName = "hadith_books",
    indices = [Index(value = ["volume_slug", "book_no"])]
)
data class HadithBookEntity(
    @PrimaryKey val slug: String,
    val volume_slug: String,
    val book_no: Int,
    val name: String,
    val name_ar: String? = null,
    val updated_at: String? = null,
    /** Türkcə ad — yalnız türkcə rejim seçiləndə endirilir, bax [com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage]. */
    val name_tr: String? = null,
)

@Serializable
@Entity(
    tableName = "hadith_chapters",
    indices = [Index(value = ["book_slug", "chapter_no"])]
)
data class HadithChapterEntity(
    @PrimaryKey val slug: String,
    val book_slug: String,
    val chapter_no: Int,
    val name: String,
    val name_ar: String? = null,
    val updated_at: String? = null,
    /** Türkcə ad — yalnız türkcə rejim seçiləndə endirilir, bax [com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage]. */
    val name_tr: String? = null,
)

@Serializable
@Entity(
    tableName = "hadith_sub_chapters",
    indices = [Index(value = ["chapter_slug", "sub_chapter_no"])]
)
data class HadithSubChapterEntity(
    @PrimaryKey val slug: String,
    val chapter_slug: String,
    val sub_chapter_no: Int,
    val name: String,
    val name_ar: String? = null,
    val updated_at: String? = null,
    /** Türkcə ad — yalnız türkcə rejim seçiləndə endirilir, bax [com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage]. */
    val name_tr: String? = null,
)

@Serializable
@Entity(
    tableName = "hadiths",
    indices = [
        Index(value = ["chapter_slug", "hadith_no"]),
        Index(value = ["chapter_slug", "sub_chapter_slug", "hadith_no"])
    ]
)
data class HadithEntity(
    @PrimaryKey val id: Long,
    val chapter_slug: String? = null,
    val sub_chapter_slug: String? = null,
    val hadith_no: Int,
    val text_ar: String,
    val text_az: String,
    val source: String? = null,
    val note: String? = null,
    val updated_at: String? = null,
    /**
     * Türkcə tərcümə (AI) — yalnız türkcə rejim seçiləndə endirilir, qalan hallarda null.
     * Ekrana `toModel()` vasitəsilə `text_az`/`source`/`note`-un yerinə çıxır.
     */
    val text_tr: String? = null,
    val source_tr: String? = null,
    val note_tr: String? = null,
)

/**
 * Hədisin Quranla bağlantısı: hədisdə keçən ayə, müəllifin baba qoyduğu ayə və ya hədisin danışdığı surə.
 *
 * Serverdəki `hadith_verse_link` cədvəlinin güzgüsüdür, siyahını `tools/hadith-links` qurur. [verse_no] boşdursa
 * bağlantı bütöv surəyədir ([HadithVerseLinkKind.SURAH]).
 */
@Entity(
    tableName = "hadith_verse_links",
    indices = [Index(value = ["chapter_no", "verse_no"]), Index(value = ["hadith_id"])]
)
data class HadithVerseLinkEntity(
    @PrimaryKey val id: Long,
    val hadith_id: Long,
    val chapter_no: Int,
    val verse_no: Int? = null,
    val verse_end: Int? = null,
    val kind: String,
    /** Muheymin eyni hədisi bir neçə babda verir: ayənin siyahısında yalnız biri görünür, hədisdə isə hamısı bağlıdır. */
    val is_repeat: Boolean = false,
)
