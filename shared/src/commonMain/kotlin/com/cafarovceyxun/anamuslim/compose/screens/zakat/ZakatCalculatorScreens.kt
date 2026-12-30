package com.cafarovceyxun.anamuslim.compose.screens.zakat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.dialogs.BottomSheet
import com.cafarovceyxun.anamuslim.compose.screens.hajj.EvidenceActions
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideCard
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideSectionTitle
import com.cafarovceyxun.anamuslim.compose.screens.hajj.SegmentedTabs
import com.cafarovceyxun.anamuslim.compose.screens.hajj.contentStyle
import com.cafarovceyxun.anamuslim.compose.screens.salah.NotInBook
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.ZakatPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_add
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_down
import com.cafarovceyxun.anamuslim.resources.dr_icon_close
import com.cafarovceyxun.anamuslim.resources.dr_icon_minus
import com.cafarovceyxun.anamuslim.resources.zakatAddLot
import com.cafarovceyxun.anamuslim.resources.zakatCamelsTitle
import com.cafarovceyxun.anamuslim.resources.zakatCash
import com.cafarovceyxun.anamuslim.resources.zakatChange
import com.cafarovceyxun.anamuslim.resources.zakatCropsTitle
import com.cafarovceyxun.anamuslim.resources.zakatDueLine
import com.cafarovceyxun.anamuslim.resources.zakatEnter
import com.cafarovceyxun.anamuslim.resources.zakatFewer
import com.cafarovceyxun.anamuslim.resources.zakatFitrTitle
import com.cafarovceyxun.anamuslim.resources.zakatFlock
import com.cafarovceyxun.anamuslim.resources.zakatFoundValue
import com.cafarovceyxun.anamuslim.resources.zakatGold
import com.cafarovceyxun.anamuslim.resources.zakatGoods
import com.cafarovceyxun.anamuslim.resources.zakatHarvest
import com.cafarovceyxun.anamuslim.resources.zakatHowTitle
import com.cafarovceyxun.anamuslim.resources.zakatLimitLine
import com.cafarovceyxun.anamuslim.resources.zakatMoneyTitle
import com.cafarovceyxun.anamuslim.resources.zakatMore
import com.cafarovceyxun.anamuslim.resources.zakatNone
import com.cafarovceyxun.anamuslim.resources.zakatPeople
import com.cafarovceyxun.anamuslim.resources.zakatPriceBank
import com.cafarovceyxun.anamuslim.resources.zakatPriceGold
import com.cafarovceyxun.anamuslim.resources.zakatPriceLine
import com.cafarovceyxun.anamuslim.resources.zakatPriceMissing
import com.cafarovceyxun.anamuslim.resources.zakatPriceOld
import com.cafarovceyxun.anamuslim.resources.zakatPriceOwn
import com.cafarovceyxun.anamuslim.resources.zakatPriceSilver
import com.cafarovceyxun.anamuslim.resources.zakatPriceTitle
import com.cafarovceyxun.anamuslim.resources.zakatPriceUseBank
import com.cafarovceyxun.anamuslim.resources.zakatPurity
import com.cafarovceyxun.anamuslim.resources.zakatRecipientsTitle
import com.cafarovceyxun.anamuslim.resources.zakatRemoveLot
import com.cafarovceyxun.anamuslim.resources.zakatSaAmount
import com.cafarovceyxun.anamuslim.resources.zakatSheepCount
import com.cafarovceyxun.anamuslim.resources.zakatSheepTitle
import com.cafarovceyxun.anamuslim.resources.zakatShortage
import com.cafarovceyxun.anamuslim.resources.zakatSilver
import com.cafarovceyxun.anamuslim.resources.zakatTotalLine
import com.cafarovceyxun.anamuslim.resources.zakatTreasureTitle
import com.cafarovceyxun.anamuslim.resources.zakatUnitGram
import com.cafarovceyxun.anamuslim.resources.zakatUnitHead
import com.cafarovceyxun.anamuslim.resources.zakatUnitKg
import com.cafarovceyxun.anamuslim.resources.zakatWaterIrrigated
import com.cafarovceyxun.anamuslim.resources.zakatWaterNatural
import com.cafarovceyxun.anamuslim.utils.currentLocalDateIsoString
import com.cafarovceyxun.anamuslim.utils.supabase.GuideEvidence
import com.cafarovceyxun.anamuslim.utils.zakat.HerdBracket
import com.cafarovceyxun.anamuslim.utils.zakat.MetalLot
import com.cafarovceyxun.anamuslim.utils.zakat.MetalPrices
import com.cafarovceyxun.anamuslim.utils.zakat.MetalRates
import com.cafarovceyxun.anamuslim.utils.zakat.Watering
import com.cafarovceyxun.anamuslim.utils.zakat.Wealth
import com.cafarovceyxun.anamuslim.utils.zakat.WealthZakat
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatCalculator
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatCurrency
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatGuideContent
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatMeasures
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatNumbers
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatRule
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Satışda olan əyarlar; mötərizədə karat ölçüsü. */
private val GOLD_PURITIES = listOf(375 to "9K", 500 to "12K", 585 to "14K", 750 to "18K", 875 to "21K", 916 to "22K", 999 to "24K")
private val SILVER_PURITIES = listOf(800 to null, 875 to null, 925 to null, 999 to null)

private const val MAX_PEOPLE = 40

// ---------------------------------------------------------------------------------------------
// Pul, gümüş, qızıl, ticarət malı
// ---------------------------------------------------------------------------------------------

@Composable
internal fun MoneyPage(
    state: ZakatGuideState,
    rates: MetalRates?,
    currency: ZakatCurrency,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    var showPrices by remember { mutableStateOf(false) }
    val prices = state.prices(rates, currency)

    CalculatorPage(
        title = stringResource(Res.string.zakatMoneyTitle),
        onBack = onBack,
        onReset = if (state.hasWealth) state::clearWealth else null,
        result = { compact -> MoneyResult(ZakatCalculator.wealth(state.wealth(), prices), currency, compact) },
    ) {
        GuideCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                AmountField(stringResource(Res.string.zakatCash), state.cash, currency.name, { state.cash = it })
                MetalFields(stringResource(Res.string.zakatSilver), state.silver, SILVER_PURITIES) { state.silver = it }
                MetalFields(stringResource(Res.string.zakatGold), state.gold, GOLD_PURITIES) { state.gold = it }
                AmountField(
                    stringResource(Res.string.zakatGoods),
                    state.goods,
                    currency.name,
                    { state.goods = it },
                    note = ZakatGuideContent.GOODS_NOTE,
                    imeAction = ImeAction.Done,
                )
            }
        }
        PriceLine(state, rates, prices, currency) { showPrices = true }
        Explanation(ZakatGuideContent.moneyRules, byTopic, actions) { state.push(ZakatPage.RECIPIENTS) }
    }

    PriceSheet(showPrices, state, rates, currency) { showPrices = false }
}

private fun ZakatGuideState.wealth() = Wealth(
    cash = ZakatNumbers.parse(cash),
    silver = silver.map { MetalLot(ZakatNumbers.parse(it.grams), it.purity) },
    gold = gold.map { MetalLot(ZakatNumbers.parse(it.grams), it.purity) },
    goods = ZakatNumbers.parse(goods),
)

@Composable
private fun MoneyResult(result: WealthZakat?, currency: ZakatCurrency, compact: Boolean) {
    fun money(minor: Long) = "${ZakatNumbers.money(minor)} ${currency.name}"

    if (result == null) {
        ZakatResultBar(ZakatCalculator.WEALTH_DIVISOR, false, stringResource(Res.string.zakatPriceMissing), emptyList(), compact)
        return
    }
    val total = stringResource(Res.string.zakatTotalLine, money(result.total), money(result.nisab))
    when {
        result.reached -> ZakatResultBar(
            ZakatCalculator.WEALTH_DIVISOR, true, stringResource(Res.string.zakatDueLine, money(result.due)), listOf(total), compact,
        )

        result.total == 0L -> ZakatResultBar(
            ZakatCalculator.WEALTH_DIVISOR, false, stringResource(Res.string.zakatEnter),
            listOf(stringResource(Res.string.zakatLimitLine, money(result.nisab))), compact,
        )

        else -> ZakatResultBar(
            ZakatCalculator.WEALTH_DIVISOR, false, stringResource(Res.string.zakatNone),
            listOf(total, stringResource(Res.string.zakatShortage, money(result.shortage))), compact,
        )
    }
}

/** Metalın sətirləri: hər əyar ayrıca, birincidə rəqəm yazılandan sonra ikincisi təklif olunur. */
@Composable
private fun MetalFields(
    label: String,
    lots: List<LotInput>,
    purities: List<Pair<Int, String?>>,
    onChange: (List<LotInput>) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = typography.bodyMedium, color = colorScheme.onSurface)
        lots.forEachIndexed { index, lot ->
            fun replace(changed: LotInput) = onChange(lots.toMutableList().also { it[index] = changed })

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AmountInput(
                    label = "$label ${lot.purity}",
                    value = lot.grams,
                    unit = stringResource(Res.string.zakatUnitGram),
                    onChange = { replace(lot.copy(grams = it)) },
                    modifier = Modifier.weight(1f),
                )
                PurityMenu(lot.purity, purities) { replace(lot.copy(purity = it)) }
                if (lots.size > 1) {
                    IconButton(onClick = { onChange(lots.filterIndexed { i, _ -> i != index }) }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painterResource(Res.drawable.dr_icon_close),
                            contentDescription = stringResource(Res.string.zakatRemoveLot),
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        val next = purities.map { it.first }.firstOrNull { purity -> lots.none { it.purity == purity } }
        if (next != null && lots.last().grams.isNotEmpty()) {
            TextButton(onClick = { onChange(lots + LotInput(next)) }) {
                Icon(painterResource(Res.drawable.dr_icon_add), contentDescription = null, modifier = Modifier.size(18.dp))
                Text(stringResource(Res.string.zakatAddLot), modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun PurityMenu(selected: Int, purities: List<Pair<Int, String?>>, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }

    Box {
        Surface(onClick = { open = true }, shape = RoundedCornerShape(12.dp), color = colorScheme.surfaceVariant.alpha(0.5f)) {
            Row(
                modifier = Modifier.heightIn(min = 52.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column {
                    Text(stringResource(Res.string.zakatPurity), style = typography.labelSmall, color = colorScheme.onSurfaceVariant)
                    Text("$selected", style = typography.titleSmall, color = colorScheme.onSurface)
                }
                Icon(
                    painterResource(Res.drawable.dr_icon_chevron_down),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            purities.forEach { (purity, karat) ->
                DropdownMenuItem(
                    text = { Text(if (karat == null) "$purity" else "$purity ($karat)") },
                    onClick = {
                        open = false
                        onSelect(purity)
                    },
                )
            }
        }
    }
}

/** Hesabın söykəndiyi qiymət və haradan gəldiyi — nəticə ondan asılıdır, ona görə gizlədilmir. */
@Composable
private fun PriceLine(
    state: ZakatGuideState,
    rates: MetalRates?,
    prices: MetalPrices,
    currency: ZakatCurrency,
    onChange: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (prices.silver > 0) {
                // Gümüşün qiymətini istifadəçi yazıb, qızılınkı isə hələ bilinmir.
                fun price(value: Double) = if (value > 0) "${ZakatNumbers.decimal(value)} ${currency.name}" else "?"
                Text(
                    stringResource(Res.string.zakatPriceLine, price(prices.silver), price(prices.gold)),
                    style = typography.bodyMedium,
                    color = colorScheme.onSurface,
                )
                Text(
                    if (state.hasOwnPrice) stringResource(Res.string.zakatPriceOwn)
                    else stringResource(Res.string.zakatPriceBank, rates?.date.orEmpty()),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
                if (!state.hasOwnPrice && rates?.isOld(currentLocalDateIsoString()) == true) {
                    Text(stringResource(Res.string.zakatPriceOld), style = typography.bodySmall, color = colorScheme.error)
                }
            } else {
                Text(stringResource(Res.string.zakatPriceMissing), style = typography.bodyMedium, color = colorScheme.error)
            }
        }
        TextButton(onClick = onChange) { Text(stringResource(Res.string.zakatChange)) }
    }
}

/** Valyuta və əl ilə qiymət. Boş sahədə Mərkəzi Bankın qiyməti sönük görünür və o işləyir. */
@Composable
private fun PriceSheet(
    isOpen: Boolean,
    state: ZakatGuideState,
    rates: MetalRates?,
    currency: ZakatCurrency,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val bank = rates?.pricesIn(currency)

    BottomSheet(isOpen = isOpen, onDismiss = onClose, title = stringResource(Res.string.zakatPriceTitle)) {
        Column(
            modifier = Modifier.fillMaxWidth().imePadding().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SegmentedTabs(
                labels = ZakatCurrency.entries.map { it.name },
                selectedIndex = currency.ordinal,
                onSelect = { index ->
                    val picked = ZakatCurrency.entries[index]
                    // Əl ilə yazılmış qiymət köhnə valyutadadır.
                    if (picked != currency) state.clearOwnPrice()
                    scope.launch { ZakatPreferences.setCurrency(picked) }
                },
            )
            AmountField(
                stringResource(Res.string.zakatPriceSilver),
                state.ownSilverPrice,
                currency.name,
                { state.ownSilverPrice = it },
                placeholder = bank?.let { ZakatNumbers.decimal(it.silver) } ?: "0",
            )
            AmountField(
                stringResource(Res.string.zakatPriceGold),
                state.ownGoldPrice,
                currency.name,
                { state.ownGoldPrice = it },
                placeholder = bank?.let { ZakatNumbers.decimal(it.gold) } ?: "0",
                imeAction = ImeAction.Done,
            )
            if (state.hasOwnPrice && bank != null) {
                TextButton(onClick = state::clearOwnPrice) { Text(stringResource(Res.string.zakatPriceUseBank)) }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Əkin və meyvə
// ---------------------------------------------------------------------------------------------

@Composable
internal fun CropsPage(
    state: ZakatGuideState,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    val kg = stringResource(Res.string.zakatUnitKg)
    val harvest = ZakatNumbers.parse(state.harvest)

    CalculatorPage(
        title = stringResource(Res.string.zakatCropsTitle),
        onBack = onBack,
        onReset = if (state.harvest.isNotEmpty()) ({ state.harvest = "" }) else null,
        result = { compact ->
            val zakat = ZakatCalculator.crops(harvest, state.watering)
            val limit = "${ZakatNumbers.decimal(ZakatMeasures.CROPS_NISAB_KG)} $kg"
            val total = stringResource(Res.string.zakatTotalLine, "${ZakatNumbers.decimal(harvest)} $kg", limit)
            when {
                zakat.reached -> ZakatResultBar(
                    state.watering.divisor, true,
                    stringResource(Res.string.zakatDueLine, "${ZakatNumbers.decimal(zakat.dueKg)} $kg"), listOf(total), compact,
                )

                harvest == 0.0 -> ZakatResultBar(
                    state.watering.divisor, false, stringResource(Res.string.zakatEnter),
                    listOf(stringResource(Res.string.zakatLimitLine, limit)), compact,
                )

                else -> ZakatResultBar(
                    state.watering.divisor, false, stringResource(Res.string.zakatNone), listOf(total), compact,
                )
            }
        },
    ) {
        GuideCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                AmountField(
                    stringResource(Res.string.zakatHarvest), state.harvest, kg, { state.harvest = it }, imeAction = ImeAction.Done,
                )
                SegmentedTabs(
                    labels = listOf(stringResource(Res.string.zakatWaterNatural), stringResource(Res.string.zakatWaterIrrigated)),
                    selectedIndex = state.watering.ordinal,
                    onSelect = { state.watering = Watering.entries[it] },
                )
            }
        }
        Explanation(ZakatGuideContent.cropsRules, byTopic, actions) { state.push(ZakatPage.RECIPIENTS) }
    }
}

// ---------------------------------------------------------------------------------------------
// Qoyun və keçi, dəvə
// ---------------------------------------------------------------------------------------------

@Composable
internal fun SheepPage(
    state: ZakatGuideState,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    val count = ZakatNumbers.parseCount(state.sheep)
    val due = ZakatCalculator.sheep(count)

    HerdPage(
        title = stringResource(Res.string.zakatSheepTitle),
        input = state.sheep,
        onInput = { state.sheep = it },
        due = if (due > 0) stringResource(Res.string.zakatSheepCount, due) else null,
        nisab = ZakatMeasures.SHEEP_NISAB,
        table = ZakatGuideContent.sheepTable,
        rules = ZakatGuideContent.sheepRules,
        state = state,
        byTopic = byTopic,
        actions = actions,
        onBack = onBack,
    )
}

@Composable
internal fun CamelsPage(
    state: ZakatGuideState,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    val zakat = ZakatCalculator.camels(ZakatNumbers.parseCount(state.camels))

    HerdPage(
        title = stringResource(Res.string.zakatCamelsTitle),
        input = state.camels,
        onInput = { state.camels = it },
        due = if (zakat.isDue) ZakatGuideContent.camelDue(zakat) else null,
        nisab = ZakatMeasures.CAMEL_NISAB,
        table = ZakatGuideContent.camelTable,
        rules = ZakatGuideContent.camelRules,
        state = state,
        byTopic = byTopic,
        actions = actions,
        onBack = onBack,
    )
}

@Composable
private fun HerdPage(
    title: String,
    input: String,
    onInput: (String) -> Unit,
    due: String?,
    nisab: Int,
    table: List<HerdBracket>,
    rules: List<ZakatRule>,
    state: ZakatGuideState,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    val head = stringResource(Res.string.zakatUnitHead)
    val count = ZakatNumbers.parseCount(input)

    CalculatorPage(
        title = title,
        onBack = onBack,
        onReset = if (input.isNotEmpty()) ({ onInput("") }) else null,
        result = { compact ->
            val limit = "$nisab $head"
            when {
                due != null -> ZakatResultBar(null, true, stringResource(Res.string.zakatDueLine, due), emptyList(), compact)
                count == 0 -> ZakatResultBar(
                    null, false, stringResource(Res.string.zakatEnter),
                    listOf(stringResource(Res.string.zakatLimitLine, limit)), compact,
                )

                else -> ZakatResultBar(
                    null, false, stringResource(Res.string.zakatNone),
                    listOf(stringResource(Res.string.zakatTotalLine, "$count $head", limit)), compact,
                )
            }
        },
    ) {
        GuideCard {
            AmountField(
                stringResource(Res.string.zakatFlock), input, head, onInput,
                modifier = Modifier.padding(16.dp), decimals = 0, imeAction = ImeAction.Done,
            )
        }
        HerdTable(table, count)
        Explanation(rules, byTopic, actions) { state.push(ZakatPage.RECIPIENTS) }
    }
}

/** Hədisin cədvəli; yazılan sayın sətri rənglənir. */
@Composable
private fun HerdTable(table: List<HerdBracket>, count: Int) {
    GuideCard {
        Column(modifier = Modifier.padding(8.dp)) {
            table.forEach { bracket ->
                val current = count in bracket
                val color = if (current) colorScheme.onPrimaryContainer else colorScheme.onSurface
                val weight = if (current) FontWeight.Bold else FontWeight.Normal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (current) colorScheme.primaryContainer else colorScheme.surface, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val range = bracket.to?.let { "${bracket.from}–$it" } ?: "${bracket.from - 1}-dən çox"
                    Text(range, style = contentStyle(typography.bodyMedium.copy(fontWeight = weight)), color = color, modifier = Modifier.weight(2f))
                    Text(bracket.due, style = contentStyle(typography.bodyMedium.copy(fontWeight = weight)), color = color, modifier = Modifier.weight(3f))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Tapılan xəzinə, fitrə
// ---------------------------------------------------------------------------------------------

@Composable
internal fun TreasurePage(
    state: ZakatGuideState,
    currency: ZakatCurrency,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    val due = ZakatCalculator.treasure(ZakatNumbers.parse(state.treasure))

    CalculatorPage(
        title = stringResource(Res.string.zakatTreasureTitle),
        onBack = onBack,
        onReset = if (state.treasure.isNotEmpty()) ({ state.treasure = "" }) else null,
        result = { compact ->
            val headline = if (due > 0) {
                stringResource(Res.string.zakatDueLine, "${ZakatNumbers.money(due)} ${currency.name}")
            } else {
                stringResource(Res.string.zakatEnter)
            }
            ZakatResultBar(ZakatCalculator.TREASURE_DIVISOR, due > 0, headline, emptyList(), compact)
        },
    ) {
        GuideCard {
            AmountField(
                stringResource(Res.string.zakatFoundValue), state.treasure, currency.name, { state.treasure = it },
                modifier = Modifier.padding(16.dp), imeAction = ImeAction.Done,
            )
        }
        Explanation(ZakatGuideContent.treasureRules, byTopic, actions)
    }
}

@Composable
internal fun FitrPage(
    state: ZakatGuideState,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    CalculatorPage(
        title = stringResource(Res.string.zakatFitrTitle),
        onBack = onBack,
        onReset = null,
        result = { compact ->
            val kg = ZakatNumbers.decimal(ZakatCalculator.fitrKg(state.people))
            ZakatResultBar(
                state.people, true, stringResource(Res.string.zakatSaAmount, state.people, kg), emptyList(), compact, ShareKind.EVERY,
            )
        },
    ) {
        // Defolt rəng `secondary`-dir (firuzəyi), bələdçidə vurğu isə yaşıldır.
        val stepper = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = colorScheme.primary.alpha(0.16f),
            contentColor = colorScheme.primary,
        )
        GuideCard {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(Res.string.zakatPeople),
                    style = typography.bodyLarge,
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalIconButton(onClick = { state.people-- }, enabled = state.people > 1, colors = stepper) {
                    Icon(painterResource(Res.drawable.dr_icon_minus), stringResource(Res.string.zakatFewer), Modifier.size(20.dp))
                }
                Text(
                    "${state.people}",
                    style = typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 40.dp),
                )
                FilledTonalIconButton(onClick = { state.people++ }, enabled = state.people < MAX_PEOPLE, colors = stepper) {
                    Icon(painterResource(Res.drawable.dr_icon_add), stringResource(Res.string.zakatMore), Modifier.size(20.dp))
                }
            }
        }
        Explanation(ZakatGuideContent.fitrRules, byTopic, actions)
        NotInBook(ZakatGuideContent.FITR_GAP)
    }
}

// ---------------------------------------------------------------------------------------------

/** Hesabın izahı və dəlilləri; sonda «Kimə verilir» — cavabı alandan sonrakı sual odur. */
@Composable
private fun Explanation(
    rules: List<ZakatRule>,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onRecipients: (() -> Unit)? = null,
) {
    GuideSectionTitle(stringResource(Res.string.zakatHowTitle))
    rules.forEach { RuleCard(it, byTopic, actions) }
    if (onRecipients != null) {
        GuideCard {
            GuideRow(stringResource(Res.string.zakatRecipientsTitle), ZakatGuideContent.RECIPIENTS_LINE, onRecipients)
        }
    }
    SourceNote()
}
