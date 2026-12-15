package com.cafarovceyxun.anamuslim.utils.chapterInfo

import com.cafarovceyxun.anamuslim.utils.app.AppUtils
import com.cafarovceyxun.anamuslim.utils.univ.AppFileSystem
import com.cafarovceyxun.anamuslim.utils.univ.StringUtils
import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic

object ChapterInfoUtils {
    @JvmField
    val DIR_NAME: String = AppFileSystem.createPath(
        AppUtils.BASE_APP_DOWNLOADED_SAVED_DATA_DIR,
        "chapters_info",
    )

    private const val CHAPTER_INFO_FILE_NAME_FORMAT = "chapter_info_%d-%s.json"

    private const val FALLBACK_LANGUAGE = "en"

    /** A language tag such as `en`, `az`, `pt-br` or `zh_hans`: letters/digits only, no path parts. */
    private val LANGUAGE_PATTERN = Regex("^[a-z]{2,3}([-_][a-z0-9]{2,8})?$")

    /**
     * The `language` that opens this screen comes from outside the app (an exported activity's
     * extra, or a quran.com link's query), and it ends up in a file name and an API query. Anything
     * that is not a plain language tag — `../../x` above all — falls back to English instead of
     * reaching the file system. Bax docs/DEVELOPMENT.md («Xaricdən gələn parametr fayl yoluna»).
     */
    @JvmStatic
    fun sanitizeLanguage(lang: String?): String {
        val tag = lang?.trim()?.lowercase() ?: return FALLBACK_LANGUAGE
        return if (LANGUAGE_PATTERN.matches(tag)) tag else FALLBACK_LANGUAGE
    }

    @JvmStatic
    fun prepareChapterInfoFilePath(lang: String, chapterNo: Int): String {
        // Second gate: callers sanitize already, but this is the one place a path gets built.
        val safeLang = sanitizeLanguage(lang)
        val fileName = StringUtils.formatInvariant(CHAPTER_INFO_FILE_NAME_FORMAT, chapterNo, safeLang)
        return AppFileSystem.createPath(chapterNo.toString(), fileName)
    }
}
