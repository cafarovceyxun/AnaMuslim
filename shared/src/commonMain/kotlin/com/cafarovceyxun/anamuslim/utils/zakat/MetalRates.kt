package com.cafarovceyxun.anamuslim.utils.zakat

import com.cafarovceyxun.anamuslim.utils.IsoDate
import kotlinx.serialization.Serializable

/** Hesabın valyutası — Mərkəzi Bankın bülletenində olanlardan. Kod ekranda olduğu kimi göstərilir. */
enum class ZakatCurrency {
    AZN, TRY, RUB, GEL, EUR, USD;

    companion object {
        fun of(code: String): ZakatCurrency = entries.firstOrNull { it.name == code } ?: AZN
    }
}

/**
 * Azərbaycan Mərkəzi Bankının gündəlik bülleteni: metalın bir **troya unsiyası** və valyutanın bir vahidi
 * neçə manatdır.
 *
 * Bank istənilən tarix üçün sonuncu bülleteni qaytarır (həftəsonu — cümə gününü), ona görə [date] sorğu
 * günü yox, bülletenin öz tarixidir və ekranda o göstərilir.
 */
@Serializable
data class MetalRates(
    /** `dd.MM.yyyy`, bankın yazdığı kimi. */
    val date: String,
    val silverOunce: Double,
    val goldOunce: Double,
    /** Kod → manat. AZN burada yoxdur. */
    val currencies: Map<String, Double> = emptyMap(),
) {
    /** Bir qram xalis metal, [currency] ilə; həmin valyuta bülletendə yoxdursa null. */
    fun pricesIn(currency: ZakatCurrency): MetalPrices? {
        val rate = if (currency == ZakatCurrency.AZN) 1.0 else currencies[currency.name] ?: return null
        return MetalPrices(
            silver = silverOunce / TROY_OUNCE_GRAMS / rate,
            gold = goldOunce / TROY_OUNCE_GRAMS / rate,
        )
    }

    /** Bülleten iki həftədən köhnədirmi — uzun bayram həftələrində bank yenisini çıxarmır, hədd ondan genişdir. */
    fun isOld(todayIso: String): Boolean {
        val issued = IsoDate.toEpochDay(date.split('.').reversed().joinToString("-")) ?: return false
        val today = IsoDate.toEpochDay(todayIso) ?: return false
        return today - issued > MAX_AGE_DAYS
    }

    companion object {
        const val TROY_OUNCE_GRAMS = 31.1034768
        private const val MAX_AGE_DAYS = 14

        /** Bülletenin XML-i; metal tapılmasa null (səhifə dəyişib və ya xəta səhifəsi gəlib). */
        fun parse(xml: String): MetalRates? {
            val date = xml.substringAfter("<ValCurs Date=\"", "").substringBefore('"').ifEmpty { return null }

            return MetalRates(
                date = date,
                silverOunce = value(xml, "XAG") ?: return null,
                goldOunce = value(xml, "XAU") ?: return null,
                currencies = ZakatCurrency.entries
                    .mapNotNull { currency -> value(xml, currency.name)?.let { currency.name to it } }
                    .toMap(),
            )
        }

        /** Nominal «100» (rubl) və ya «1 t.u.» (troya unsiyası) ola bilər. */
        private fun value(xml: String, code: String): Double? {
            val at = xml.indexOf("Code=\"$code\"")
            if (at < 0) return null
            val block = xml.substring(at, xml.indexOf("</Valute>", at).takeIf { it > 0 } ?: return null)

            val nominal = tag(block, "Nominal").takeWhile { it.isDigit() }.toDoubleOrNull() ?: 1.0
            val value = tag(block, "Value").toDoubleOrNull() ?: return null
            return (value / nominal).takeIf { it > 0.0 }
        }

        private fun tag(block: String, name: String): String =
            block.substringAfter("<$name>", "").substringBefore("</$name>").trim()
    }
}
