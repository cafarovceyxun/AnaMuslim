package com.cafarovceyxun.anamuslim.compose.utils.preferences

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * Oruc bələdçisinin saxladıqları: qalan qəza günlərinin sayı və dəlillərin oflayn keşi.
 *
 * Sayğac serverə getmir; ehtiyat nüsxə faylına düşür ki, yeni telefona keçəndə itməsin. Keş isə cihaza bağlıdır
 * ([com.cafarovceyxun.anamuslim.utils.univ.PreferenceBackup.DEVICE_LOCAL_KEYS]).
 */
object FastingPreferences {

    const val MAX_QADA_DAYS = 9_999

    private val KEY_QADA_DAYS = PrefKey(intPreferencesKey("fasting.qada_days"), 0)

    private val KEY_EVIDENCE_CACHE = PrefKey(stringPreferencesKey("fasting_evidence_cache"), "")

    fun getQadaDays(): Int = DataStoreManager.read(KEY_QADA_DAYS)

    @Composable
    fun observeQadaDays(): Int = DataStoreManager.observe(KEY_QADA_DAYS)

    suspend fun setQadaDays(days: Int) = DataStoreManager.write(KEY_QADA_DAYS, days.coerceIn(0, MAX_QADA_DAYS))

    fun getEvidenceCache(): String = DataStoreManager.read(KEY_EVIDENCE_CACHE)

    suspend fun setEvidenceCache(json: String) = DataStoreManager.write(KEY_EVIDENCE_CACHE, json)
}
