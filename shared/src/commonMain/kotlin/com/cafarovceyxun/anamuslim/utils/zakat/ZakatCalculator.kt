package com.cafarovceyxun.anamuslim.utils.zakat

import kotlin.math.roundToLong

/**
 * Zəkatın hədləri — hər biri hədisdən (№ Muheymin nömrəsidir). Qrama və kiloqrama çevirmə hədis deyil:
 * mənbəyi yanında yazılıb.
 *
 * ⚠️ Rəqəm dəyişəndə izahı da dəyiş ([ZakatGuideContent]) — ekranda eyni rəqəmlər sözlə yazılıb.
 */
object ZakatMeasures {
    /** On iki uqiyyə yarım = beş yüz dirhəm (№ 642). */
    const val UQIYYAH_DIRHAMS = 40

    /** «Beş uqiyyədən az gümüşdə zəkat yoxdur» (№ 639, 640). */
    const val SILVER_NISAB_DIRHAMS = 5 * UQIYYAH_DIRHAMS

    /**
     * Bir dirhəm, qram — geniş yayılmış ölçü (istifadəçinin qərarı, 2026-12-30). № 642-nin qeydində
     * təxminən 2 q yazılıb; ekranda ikisi də göstərilir.
     */
    const val DIRHAM_GRAMS = 2.975

    const val SILVER_NISAB_GRAMS = SILVER_NISAB_DIRHAMS * DIRHAM_GRAMS

    /** Bir saa təxminən 2,4 kq buğdadır (№ 639, 1361, 1834, 2221-in qeydləri). */
    const val SA_KG = 2.4

    /** Beş vəsq = 300 saa ≈ 720 kq (№ 2221-in qeydi). */
    const val CROPS_NISAB_KG = 720.0

    const val SHEEP_NISAB = 40
    const val CAMEL_NISAB = 5
}

/** Eyni əyarlı metal. [purity] min hissədə xalis metaldır: 585, 916, 925. */
data class MetalLot(val grams: Double, val purity: Int)

/** Bir qram **xalis** metalın qiyməti, hesabın valyutası ilə. */
data class MetalPrices(val silver: Double, val gold: Double)

data class Wealth(
    val cash: Double = 0.0,
    val silver: List<MetalLot> = emptyList(),
    val gold: List<MetalLot> = emptyList(),
    val goods: Double = 0.0,
)

/** Məbləğlər valyutanın yüzdə biri ilədir (qəpik) — onluq kəsrin yığılan xətası olmasın. */
data class WealthZakat(val total: Long, val nisab: Long, val due: Long) {
    val reached: Boolean get() = total >= nisab
    val shortage: Long get() = (nisab - total).coerceAtLeast(0)
}

/** Su haradandır (№ 643): öz-özünə gələndən onda bir, suvarılandan iyirmidə bir. */
enum class Watering(val divisor: Int) { NATURAL(10), IRRIGATED(20) }

data class CropsZakat(val reached: Boolean, val dueKg: Double)

/** Dəvənin yaşı — kiçikdən böyüyə (№ 644). */
enum class CamelAge { BINT_MAKHAD, BINT_LABUN, HIQQAH, JADHAAH }

/**
 * Dəvənin zəkatı. İyirmi beşə qədər **qoyun**, ondan sonra dəvə verilir. Bəzi saylarda iki hesab da düz gəlir
 * (200 = 5×40 = 4×50), ona görə [options] siyahıdır.
 */
data class CamelZakat(val sheep: Int = 0, val options: List<Map<CamelAge, Int>> = emptyList()) {
    val isDue: Boolean get() = sheep > 0 || options.isNotEmpty()
}

/**
 * Hesablamalar — yalnız hədisdəki qaydalar, UI-dən və şəbəkədən asılı deyil.
 *
 * Qızılın ayrıca həddi kitablarda yoxdur: qızıl, gümüş, pul və ticarət malı **birlikdə** gümüşün həddi ilə
 * tutuşdurulur (istifadəçinin qərarı, 2026-12-30).
 */
object ZakatCalculator {

    /** «Gümüşdə onda birin dörddə biri» (№ 644). */
    const val WEALTH_DIVISOR = 40

    /** «Rikəzdə beşdə bir» (№ 650). */
    const val TREASURE_DIVISOR = 5

    /** Hədd gümüşün qiymətindən hesablanır; qiymət yoxdursa cavab da yoxdur (null). */
    fun wealth(wealth: Wealth, prices: MetalPrices): WealthZakat? {
        val nisab = nisab(prices) ?: return null
        if (prices.gold <= 0.0 && wealth.gold.any { it.grams > 0.0 }) return null

        val total = minor(wealth.cash) + minor(wealth.goods) +
            minor(pureGrams(wealth.silver) * prices.silver) +
            minor(pureGrams(wealth.gold) * prices.gold)

        return WealthZakat(total, nisab, due = if (total >= nisab) share(total, WEALTH_DIVISOR) else 0)
    }

    fun nisab(prices: MetalPrices): Long? =
        if (prices.silver > 0.0) minor(ZakatMeasures.SILVER_NISAB_GRAMS * prices.silver) else null

    /** Tapılan xəzinənin beşdə biri; hədisdə hədd göstərilmir. */
    fun treasure(value: Double): Long = share(minor(value), TREASURE_DIVISOR)

    fun crops(kg: Double, watering: Watering): CropsZakat {
        val reached = kg >= ZakatMeasures.CROPS_NISAB_KG
        return CropsZakat(reached, if (reached) kg / watering.divisor else 0.0)
    }

    /** 40–120 bir, 121–200 iki, 201–300 üç, ondan artıqda hər yüz başa bir qoyun (№ 644). */
    fun sheep(count: Int): Int = when {
        count < ZakatMeasures.SHEEP_NISAB -> 0
        count <= 120 -> 1
        count <= 200 -> 2
        count <= 300 -> 3
        else -> count / 100
    }

    fun camels(count: Int): CamelZakat = when {
        count < ZakatMeasures.CAMEL_NISAB -> CamelZakat()
        count < 25 -> CamelZakat(sheep = count / 5)
        count <= 35 -> one(CamelAge.BINT_MAKHAD, 1)
        count <= 45 -> one(CamelAge.BINT_LABUN, 1)
        count <= 60 -> one(CamelAge.HIQQAH, 1)
        count <= 75 -> one(CamelAge.JADHAAH, 1)
        count <= 90 -> one(CamelAge.BINT_LABUN, 2)
        count <= 120 -> one(CamelAge.HIQQAH, 2)
        else -> CamelZakat(options = fortiesAndFifties(count))
    }

    /** Hər müsəlman üçün bir saa (№ 672, 673). */
    fun fitrKg(people: Int): Double = people * ZakatMeasures.SA_KG

    private fun one(age: CamelAge, count: Int) = CamelZakat(options = listOf(mapOf(age to count)))

    /**
     * «Hər qırx dəvəyə bint ləbun, hər əlli dəvəyə hiqqə»: sayın onluğunu qırxlara və əllilərə bölməyin
     * bütün yolları. 120-dən yuxarı hər onluq belə bölünür, artıq qalan 1–9 baş hesaba qatılmır.
     */
    private fun fortiesAndFifties(count: Int): List<Map<CamelAge, Int>> {
        val tens = count / 10 * 10
        return (tens / 50 downTo 0).mapNotNull { fifties ->
            val rest = tens - fifties * 50
            if (rest % 40 != 0) return@mapNotNull null
            buildMap {
                if (rest > 0) put(CamelAge.BINT_LABUN, rest / 40)
                if (fifties > 0) put(CamelAge.HIQQAH, fifties)
            }
        }
    }

    private fun pureGrams(lots: List<MetalLot>): Double = lots.sumOf { it.grams * it.purity / 1000.0 }

    private fun minor(amount: Double): Long = (amount * 100).roundToLong()

    /** Pay yuxarı yuvarlaqlaşır: qalıq qəpiyə görə az verilməsin. */
    private fun share(total: Long, divisor: Int): Long = (total + divisor - 1) / divisor
}
