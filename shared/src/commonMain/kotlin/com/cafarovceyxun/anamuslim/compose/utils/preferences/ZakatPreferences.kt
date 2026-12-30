package com.cafarovceyxun.anamuslim.compose.utils.preferences

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.stringPreferencesKey
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatCurrency

/**
 * Zəkat bələdçisinin saxladıqları: seçilmiş valyuta və iki oflayn keş.
 *
 * Yazılan məbləğlər **saxlanmır**: maliyyə məlumatıdır, ehtiyat nüsxə faylına da düşməməlidir. Əl ilə yazılmış
 * qiymət də saxlanmır — bir ildən sonra səssizcə köhnə qiymətlə hesab aparılardı.
 *
 * ⚠️ Keş açarları cihaza bağlıdır
 * ([com.cafarovceyxun.anamuslim.utils.univ.PreferenceBackup.DEVICE_LOCAL_KEYS]).
 */
object ZakatPreferences {

    private val KEY_CURRENCY = PrefKey(stringPreferencesKey("zakat.currency"), ZakatCurrency.AZN.name)

    /** Mərkəzi Bankın son bülleteni, JSON ([com.cafarovceyxun.anamuslim.repository.MetalRatesRepository]). */
    private val KEY_RATES_CACHE = PrefKey(stringPreferencesKey("zakat.rates_cache"), "")

    /** Bələdçinin bütün dəlilləri — Həcc və Namaz bələdçilərinin keşi ilə eyni forma. */
    private val KEY_EVIDENCE_CACHE = PrefKey(stringPreferencesKey("zakat_evidence_cache"), "")

    @Composable
    fun observeCurrency(): ZakatCurrency = ZakatCurrency.of(DataStoreManager.observe(KEY_CURRENCY))

    suspend fun setCurrency(currency: ZakatCurrency) = DataStoreManager.write(KEY_CURRENCY, currency.name)

    fun getRatesCache(): String = DataStoreManager.read(KEY_RATES_CACHE)

    suspend fun setRatesCache(json: String) = DataStoreManager.write(KEY_RATES_CACHE, json)

    fun getEvidenceCache(): String = DataStoreManager.read(KEY_EVIDENCE_CACHE)

    suspend fun setEvidenceCache(json: String) = DataStoreManager.write(KEY_EVIDENCE_CACHE, json)
}
