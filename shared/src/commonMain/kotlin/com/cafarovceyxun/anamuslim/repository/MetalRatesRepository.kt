package com.cafarovceyxun.anamuslim.repository

import com.cafarovceyxun.anamuslim.api.NetworkClient
import com.cafarovceyxun.anamuslim.compose.utils.preferences.ZakatPreferences
import com.cafarovceyxun.anamuslim.utils.IsoDate
import com.cafarovceyxun.anamuslim.utils.currentLocalDateIsoString
import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import com.cafarovceyxun.anamuslim.utils.zakat.MetalRates
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Gümüş və qızılın gündəlik rəsmi qiyməti — Azərbaycan Mərkəzi Bankının açıq bülleteni.
 *
 * Gündə bir dəfə çəkilir. Şəbəkə yoxdursa son bülleten işləyir və ekranda öz tarixi ilə göstərilir. Sorğuda
 * tarixdən başqa heç nə yoxdur: yazılan məbləğlər telefondan çıxmır.
 */
object MetalRatesRepository {

    private const val BULLETINS = "https://www.cbar.az/currencies"

    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class Cached(val fetchedOn: String, val rates: MetalRates)

    fun cached(): MetalRates? = read()?.rates

    /** Bu gün artıq çəkilibmi. Bülletenin öz tarixi meyar deyil: həftəsonu cümə gününün bülleteni gəlir. */
    fun isFresh(): Boolean = read()?.fetchedOn == currentLocalDateIsoString()

    suspend fun fetch(): Result<MetalRates> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            val today = currentLocalDateIsoString()
            val response = NetworkClient.client.get("$BULLETINS/${IsoDate.display(today)}.xml")
            check(response.status.isSuccess()) { "Mərkəzi Bank: ${response.status}" }

            val rates = checkNotNull(MetalRates.parse(response.bodyAsText())) { "Bülleten oxunmadı" }
            ZakatPreferences.setRatesCache(json.encodeToString(Cached.serializer(), Cached(today, rates)))
            rates
        }
    }

    private fun read(): Cached? {
        val raw = ZakatPreferences.getRatesCache()
        if (raw.isBlank()) return null
        return runCatching { json.decodeFromString(Cached.serializer(), raw) }.getOrNull()
    }
}
