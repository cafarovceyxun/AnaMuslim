package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.runtime.staticCompositionLocalOf
import com.cafarovceyxun.anamuslim.db.entities.user.ReadHistoryEntity

/**
 * Navigation hand-offs the homepage sections need, kept as lambdas so the sections themselves stay
 * platform-neutral. Android wires these to `Intent`/`NavController` (see `rememberHomeActions`);
 * iOS will wire them to [com.cafarovceyxun.anamuslim.compose.navigation.AppNavHost] destinations.
 *
 * Same seam shape as [com.cafarovceyxun.anamuslim.compose.components.IndexMenuActions].
 */
data class HomeActions(
    val onOpenHadithReadHistory: () -> Unit = {},
    val onOpenHadithItem: (
        volumeSlug: String,
        bookSlug: String?,
        chapterSlug: String?,
        subChapterSlug: String?,
        title: String,
    ) -> Unit = { _, _, _, _, _ -> },
    /** Opens the hadith screen at a single hadith, addressed by its id (verse-of-the-day card). */
    val onOpenHadithById: (hadithId: Long?) -> Unit = {},
    val onOpenReadHistory: () -> Unit = {},
    /** Yadda saxlanılanlar siyahısını açır (ana səhifədəki zolağın "hamısı" düyməsi). */
    val onOpenBookmarks: () -> Unit = {},
    /**
     * Təkliflər ekranını açır (ana səhifədəki «Təkliflər» zolağı).
     *
     * Default `{}`-dir, çünki [LocalHomeActions] parametrsiz [HomeActions] ilə qurulur — amma
     * **hər iki host onu verməlidir**: Android `rememberHomeActions`, paylaşılan host isə
     * `rememberNavHomeActions`. Biri unudulsa zolaq həmin platformada səssizcə heç nə etmir.
     */
    val onOpenSuggestions: () -> Unit = {},
    /**
     * Namaz vaxtları ekranını açır (ana ekran kartı).
     *
     * ⚠️ Default `{}`-dir, amma **hər iki host onu doldurmalıdır** — iOS `rememberNavHomeActions`,
     * Android `rememberHomeActions`. Biri unudulsa kart həmin platformada səssizcə heç nə etmir və
     * kompilyator xəbərdarlıq vermir (docs/DEVELOPMENT.md-dəki məlum tələ).
     */
    val onOpenPrayerTimes: () -> Unit = {},
    /**
     * Qiblə ekranını açır (ana ekran namaz kartının altındakı sətir).
     *
     * ⚠️ [onOpenPrayerTimes] ilə eyni tələ: default `{}`-dir, çünki [LocalHomeActions] parametrsiz
     * qurulur — amma **hər iki host onu doldurmalıdır** (Android `rememberHomeActions`, paylaşılan
     * host `rememberNavHomeActions`). Biri unudulsa sətir həmin platformada səssizcə heç nə etmir.
     */
    val onOpenQibla: () -> Unit = {},
    /** Resumes the reader at [history]. Android rebuilds the reader intent via `ReaderFactory`. */
    val onOpenReaderFromHistory: (history: ReadHistoryEntity) -> Unit = {},
    /**
     * Oxucunu konkret ayədə açır — günün ayəsi hekayəsindəki «Oxu» düyməsi.
     *
     * ⚠️ Qəsdən **`ReaderUiHooks.openVerse` işlədilmir**: iOS-da ana ekrandan çağırılanda o seam
     * naviqasiya etmir (eyni səbəbdən əlfəcin zolağının `openVerseRange` çağırışı da açmır) —
     * düymə basılır, hekayə bağlanır, oxucu açılmır. Ana ekranın öz seam-i isə hər iki hostda
     * işləyir, ona görə keçid buradan gedir.
     */
    val onOpenVerse: (chapterNo: Int, verseNo: Int) -> Unit = { _, _ -> },
)

val LocalHomeActions = staticCompositionLocalOf { HomeActions() }
