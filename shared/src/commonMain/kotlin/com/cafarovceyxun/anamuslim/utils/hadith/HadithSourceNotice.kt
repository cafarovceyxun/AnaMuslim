package com.cafarovceyxun.anamuslim.utils.hadith

import com.cafarovceyxun.anamuslim.compose.utils.preferences.DataStoreManager
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HadithPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Səbilur-Rəşad cildinin bildirişi: tərcümə necə edilib, hansı mətndən, kitabın PDF-i haradadır və bunların dəlilləri.
 *
 * Faktlar 2027-01-01-də yoxlanılıb, bildirişin mətnini dəyişəndə bunlara söykən:
 * - Tətbiqdəki ərəbcə **ikinci** nəşrdir (1441/2020), [TEXT_URL]-dən götürülüb. 2790 hədisin hamısı saytla yenidən
 *   tutuşdurulub; fərq yalnız səhifə aralarına düşən naşir qeydlərindədir, onlar bizdə yoxdur.
 * - [SHAMELA_URL]-in kitab kartında yazılıb ki, kağızda yalnız birinci nəşr çap olunub, ikincisi elektrondur.
 * - [PDF_URL] **birinci** nəşrin skanıdır: Aləmul-Kutub, Beyrut, 1413/1993. Nömrələr və seçim fərqlidir (məs. çapdakı
 *   № 2655 və 2656 ikinci nəşrdə yoxdur), ona görə PDF «tərcümənin əsli» kimi təqdim olunmur.
 *
 * PDF tətbiqdə və serverdə saxlanılmır, yalnız arxivə keçid verilir: kitabda nəşr hüquqları naşirə aiddir.
 */
object HadithSourceNotice {
    const val VOLUME_SLUG = "sr1"

    const val TEXT_URL = "https://usul.ai/t/sabil-al-rashad"
    const val SHAMELA_URL = "https://shamela.ws/book/96"
    const val PDF_URL = "https://archive.org/details/13_20200122"

    /** Arxivdə skanın ayrı-ayrı səhifələri: üz qabığı və nəşr məlumatı. */
    const val PDF_COVER_URL = "$PDF_URL/page/n0/mode/1up"
    const val PDF_EDITION_URL = "$PDF_URL/page/n3/mode/1up"

    fun isFor(volumeSlug: String?): Boolean = volumeSlug == VOLUME_SLUG

    /** Proses-ömürlü: dialoq bağlanan anda ekran da dəyişə bilər, kompozisiyanın scope-u isə onunla ləğv olunar. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun markSeen() {
        scope.launch { DataStoreManager.write(HadithPreferences.SOURCE_NOTICE_SEEN, true) }
    }
}
