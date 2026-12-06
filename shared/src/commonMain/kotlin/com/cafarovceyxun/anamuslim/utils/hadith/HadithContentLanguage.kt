package com.cafarovceyxun.anamuslim.utils.hadith

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.cafarovceyxun.anamuslim.compose.utils.appLocale
import com.cafarovceyxun.anamuslim.compose.utils.appLocaleFlow
import com.cafarovceyxun.anamuslim.compose.utils.preferences.DataStoreManager
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HadithPreferences
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.utils.managers.HadithSyncProvider
import com.cafarovceyxun.anamuslim.viewModels.invalidateHadithContentCaches
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Hədis məzmununun dili: azərbaycanca (həmişə) və ya türkcə (AI tərcüməsi).
 *
 * Türkcə **yalnız türkcə interfeysdə** təklif olunur — başqa dildə nə dialoq, nə rejim düymələri
 * görünür, məzmun da azərbaycanca qalır. İstifadəçi xəbərdarlığı oxuyub türkcəni seçəndə
 * [HadithPreferences.CONTENT_LANGUAGE] `tr` olur.
 *
 * Dil məlumat qatında tətbiq olunur: bazadan modelə keçəndə (`toModel()`) türkcə mətn və adlar
 * `text_az`/`source`/`note`/`name`-in yerinə qoyulur, ona görə bütün ekranlar (indeks, oxucu,
 * axtarış, paylaşma) əlavə kod olmadan türkcə göstərir. Bunun əks tərəfi: türkcə rejimdə model
 * **redaktə üçün yaramır** — ona görə redaktə düymələri bu rejimdə gizlədilir (`rememberHadithEditingAllowed`).
 *
 * Türkcə sütunlar telefona yalnız türkcə rejimdə endirilir ([com.cafarovceyxun.anamuslim.utils.managers.HadithSyncEngine]):
 * azərbaycanca oxuyan heç nə artıq yükləmir. Türkcə mətni olmayan hədis (məs. əslən türkcə olan
 * «Müminlerin Yolu» cildi, və ya sinxron bitənə qədər hamısı) azərbaycanca sahəsi ilə görünür.
 */
object HadithContentLanguage {
    const val TURKISH = "tr"
    const val AZERBAIJANI = "az"

    /** Xəbərdarlıqdakı «əlaqə» düyməsinin ünvanı. */
    const val CONTACT_EMAIL = "ceyxuncafarov@hotmail.com"

    /** Türkcə seçimi bu interfeys dilində təklif olunurmu. */
    fun isOfferedNow(): Boolean = appLocale().language == TURKISH

    /** İstifadəçinin seçimi: boş = hələ seçməyib, [TURKISH] / [AZERBAIJANI]. */
    fun choiceNow(): String = DataStoreManager.read(HadithPreferences.CONTENT_LANGUAGE)

    /** Məzmun indi türkcə göstərilməlidirmi. Ucuzdur (ayarların yaddaşdakı nüsxəsi), sətir-sətir çağırıla bilər. */
    fun isTurkishNow(): Boolean = isOfferedNow() && choiceNow() == TURKISH

    val isTurkishFlow: Flow<Boolean> by lazy {
        combine(appLocaleFlow, DataStoreManager.flow(HadithPreferences.CONTENT_LANGUAGE)) { locale, choice ->
            locale.language == TURKISH && choice == TURKISH
        }.distinctUntilChanged()
    }

    val choiceFlow: Flow<String> by lazy { DataStoreManager.flow(HadithPreferences.CONTENT_LANGUAGE) }

    /** Proses-ömürlü: seçimi dialoq bağlanan anda edirik, kompozisiyanın scope-u isə onunla ləğv olunur. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * Seçimi yazır və açıq keşləri atır ki, ekranlar yeni dildə yenidən oxusun. Türkcə seçilib,
     * telefondakı bazada isə hələ türkcə mətn yoxdursa sinxronu başladır (hədislər heç endirilməyibsə
     * yox — ilk endirmə onsuz da türkcəni gətirəcək).
     */
    fun choose(language: String) {
        scope.launch {
            DataStoreManager.write(HadithPreferences.CONTENT_LANGUAGE, language)
            invalidateHadithContentCaches()
            if (language == TURKISH) {
                val dao = RepositoryProvider.hadithDatabase.hadithDao()
                val hasHadiths = dao.getHadithsAfter(Long.MIN_VALUE, 1).isNotEmpty()
                if (hasHadiths && dao.countTurkishHadiths() == 0) {
                    HadithSyncProvider.source.startSync()
                }
            }
        }
    }
}

/** [HadithContentLanguage.isTurkishNow]-un kompozisiya versiyası — dil dəyişəndə yenidən çəkir. */
@Composable
fun rememberHadithTurkish(): Boolean =
    HadithContentLanguage.isTurkishFlow.collectAsState(HadithContentLanguage.isTurkishNow()).value

/**
 * Hədis redaktəsi (admin/redaktor düymələri) göstərilsinmi. Türkcə rejimdə model türkcə mətni
 * `text_az` sahəsində daşıyır — redaktor onu azərbaycanca kimi saxlayardı, ona görə bu rejimdə
 * redaktə bağlıdır.
 */
@Composable
fun rememberHadithEditingAllowed(signedIn: Boolean): Boolean = signedIn && !rememberHadithTurkish()
