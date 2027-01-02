package com.cafarovceyxun.anamuslim.compose.screens.zakat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.screens.hajj.EvidenceActions
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideCard
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideEvidenceHost
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuidePage
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuidePlaces
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideSectionTitle
import com.cafarovceyxun.anamuslim.compose.screens.hajj.NumberBadge
import com.cafarovceyxun.anamuslim.compose.screens.hajj.arabicStyle
import com.cafarovceyxun.anamuslim.compose.screens.hajj.contentStyle
import com.cafarovceyxun.anamuslim.compose.screens.salah.EvidenceQuote
import com.cafarovceyxun.anamuslim.compose.screens.salah.NotInBook
import com.cafarovceyxun.anamuslim.compose.screens.salah.TopicQuotes
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.ZakatPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_right
import com.cafarovceyxun.anamuslim.resources.zakatCamelsTitle
import com.cafarovceyxun.anamuslim.resources.zakatCropsTitle
import com.cafarovceyxun.anamuslim.resources.zakatDutyTitle
import com.cafarovceyxun.anamuslim.resources.zakatFitrTitle
import com.cafarovceyxun.anamuslim.resources.zakatGapsTitle
import com.cafarovceyxun.anamuslim.resources.zakatGivingTitle
import com.cafarovceyxun.anamuslim.resources.zakatKnowTitle
import com.cafarovceyxun.anamuslim.resources.zakatLimitToday
import com.cafarovceyxun.anamuslim.resources.zakatMoneyTitle
import com.cafarovceyxun.anamuslim.resources.zakatRecipientsTitle
import com.cafarovceyxun.anamuslim.resources.zakatSectionTitle
import com.cafarovceyxun.anamuslim.resources.zakatSheepTitle
import com.cafarovceyxun.anamuslim.resources.zakatTreasureTitle
import com.cafarovceyxun.anamuslim.utils.supabase.GuideEvidence
import com.cafarovceyxun.anamuslim.utils.zakat.MetalPrices
import com.cafarovceyxun.anamuslim.utils.zakat.MetalRates
import com.cafarovceyxun.anamuslim.utils.zakat.Watering
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatCalculator
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatCurrency
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatGuideContent
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatNumbers
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatRecipient
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatRule
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatTopic
import com.cafarovceyxun.anamuslim.viewModels.ZakatViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal enum class ZakatPage { ROOT, MONEY, CROPS, SHEEP, CAMELS, TREASURE, FITR, DUTY, RECIPIENTS, GIVING, GAPS }

/** Bir əyarın sətri; qram yazıldığı kimi (mətn) saxlanır. */
@Immutable
internal data class LotInput(val purity: Int, val grams: String = "")

/**
 * Bələdçinin vəziyyəti — **ekrandan kənarda**: mənbəni oxucuda açanda bələdçi (tam ekran `Dialog`) bağlanır,
 * qayıdan istifadəçi yazdığı rəqəmləri itirməməlidir.
 *
 * Məbləğlər yalnız yaddaşdadır, diskə yazılmır (bax [ZakatPreferences]).
 */
@Stable
class ZakatGuideState {
    internal val places = GuidePlaces()
    internal var stack by mutableStateOf(listOf(ZakatPage.ROOT))

    internal var cash by mutableStateOf("")
    internal var goods by mutableStateOf("")
    internal var silver by mutableStateOf(listOf(LotInput(DEFAULT_SILVER_PURITY)))
    internal var gold by mutableStateOf(listOf(LotInput(DEFAULT_GOLD_PURITY)))

    /** İstifadəçinin yazdığı qiymət (1 q xalis metal); boşdursa Mərkəzi Bankınkı işləyir. */
    internal var ownSilverPrice by mutableStateOf("")
    internal var ownGoldPrice by mutableStateOf("")

    internal var harvest by mutableStateOf("")
    internal var watering by mutableStateOf(Watering.NATURAL)
    internal var sheep by mutableStateOf("")
    internal var camels by mutableStateOf("")
    internal var treasure by mutableStateOf("")
    internal var people by mutableIntStateOf(1)

    internal val page: ZakatPage get() = stack.last()
    internal val hasOwnPrice: Boolean get() = ownSilverPrice.isNotEmpty() || ownGoldPrice.isNotEmpty()

    internal val hasWealth: Boolean
        get() = cash.isNotEmpty() || goods.isNotEmpty() || (silver + gold).any { it.grams.isNotEmpty() }

    internal fun push(page: ZakatPage) {
        stack = stack + page
    }

    /** Oruc bələdçisindən birbaşa fitrəyə: altında zəkatın kökü yoxdur, geri düyməsi Oruca qaytarır. */
    fun openFitr() {
        stack = listOf(ZakatPage.FITR)
    }

    fun openRoot() {
        stack = listOf(ZakatPage.ROOT)
    }

    internal fun pop() {
        if (stack.size > 1) stack = stack.dropLast(1)
    }

    internal fun clearWealth() {
        cash = ""
        goods = ""
        silver = listOf(LotInput(DEFAULT_SILVER_PURITY))
        gold = listOf(LotInput(DEFAULT_GOLD_PURITY))
    }

    internal fun clearOwnPrice() {
        ownSilverPrice = ""
        ownGoldPrice = ""
    }

    /** Hesabda işlədilən qiymət: yazılmışdırsa istifadəçininki, yoxsa bülletendəki. Sıfır — bilinmir. */
    internal fun prices(rates: MetalRates?, currency: ZakatCurrency): MetalPrices {
        val bank = rates?.pricesIn(currency)
        return MetalPrices(
            silver = ZakatNumbers.parse(ownSilverPrice).takeIf { it > 0 } ?: bank?.silver ?: 0.0,
            gold = ZakatNumbers.parse(ownGoldPrice).takeIf { it > 0 } ?: bank?.gold ?: 0.0,
        )
    }

    internal companion object {
        const val DEFAULT_SILVER_PURITY = 925
        const val DEFAULT_GOLD_PURITY = 585
    }
}

/**
 * Zəkat bələdçisi və hesablayıcısı — ana ekrandakı kartdan tam ekran səthdə açılır (Həcc və Namaz bələdçiləri ilə
 * eyni qurğu, yeni `AppDestination` yoxdur).
 *
 * Kök səhifə hər mal növünün həddini və payını göstərir, içəridə hesablayıcısı və dəlilləri var. Mətnlər
 * [ZakatGuideContent]-dən, hədis çıxarışları `zakat_evidence`-dən gəlir.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ZakatGuideScreen(state: ZakatGuideState, onBack: () -> Unit, onLeave: () -> Unit) {
    // ⚠️ `viewModel { … }` — factory-siz `viewModel<T>()` iOS-da çökür (docs/DEVELOPMENT.md).
    val zakatViewModel = viewModel { ZakatViewModel() }
    val rates by zakatViewModel.rates.collectAsStateWithLifecycle()
    val currency = ZakatPreferences.observeCurrency()

    LaunchedEffect(Unit) { zakatViewModel.loadRates() }

    BackHandler(enabled = state.stack.size > 1) { state.pop() }
    val back: () -> Unit = { if (state.stack.size > 1) state.pop() else onBack() }

    GuideEvidenceHost(zakatViewModel, state.places, state.stack, onLeave) { byTopic, actions ->
        when (state.page) {
            ZakatPage.ROOT -> RootPage(state, rates, currency, back)
            ZakatPage.MONEY -> MoneyPage(state, rates, currency, byTopic, actions, back)
            ZakatPage.CROPS -> CropsPage(state, byTopic, actions, back)
            ZakatPage.SHEEP -> SheepPage(state, byTopic, actions, back)
            ZakatPage.CAMELS -> CamelsPage(state, byTopic, actions, back)
            ZakatPage.TREASURE -> TreasurePage(state, currency, byTopic, actions, back)
            ZakatPage.FITR -> FitrPage(state, byTopic, actions, back)
            ZakatPage.DUTY ->
                RulesPage(stringResource(Res.string.zakatDutyTitle), ZakatGuideContent.dutyRules, byTopic, actions, back)
            ZakatPage.RECIPIENTS -> RecipientsPage(byTopic, actions, back)
            ZakatPage.GIVING ->
                RulesPage(stringResource(Res.string.zakatGivingTitle), ZakatGuideContent.givingRules, byTopic, actions, back)
            ZakatPage.GAPS ->
                RulesPage(
                    stringResource(Res.string.zakatGapsTitle), ZakatGuideContent.gaps, byTopic, actions, back,
                    intro = ZakatGuideContent.GAPS_INTRO,
                )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Kök: mal növləri, hərəsi öz həddi və payı ilə
// ---------------------------------------------------------------------------------------------

@Composable
private fun RootPage(state: ZakatGuideState, rates: MetalRates?, currency: ZakatCurrency, onBack: () -> Unit) {
    GuidePage(title = stringResource(Res.string.zakatSectionTitle), onBack = onBack) {
        MoneyHero(ZakatCalculator.nisab(state.prices(rates, currency)), currency) { state.push(ZakatPage.MONEY) }

        GuideCard {
            Column {
                ShareRow(10, stringResource(Res.string.zakatCropsTitle), ZakatGuideContent.CROPS_LINE) { state.push(ZakatPage.CROPS) }
                RowDivider()
                ShareRow(40, stringResource(Res.string.zakatSheepTitle), ZakatGuideContent.SHEEP_LINE) { state.push(ZakatPage.SHEEP) }
                RowDivider()
                ShareRow(5, stringResource(Res.string.zakatCamelsTitle), ZakatGuideContent.CAMELS_LINE, ShareKind.ADDED) { state.push(ZakatPage.CAMELS) }
                RowDivider()
                ShareRow(5, stringResource(Res.string.zakatTreasureTitle), ZakatGuideContent.TREASURE_LINE) { state.push(ZakatPage.TREASURE) }
                RowDivider()
                ShareRow(4, stringResource(Res.string.zakatFitrTitle), ZakatGuideContent.FITR_LINE, ShareKind.EVERY) { state.push(ZakatPage.FITR) }
            }
        }

        GuideSectionTitle(stringResource(Res.string.zakatKnowTitle))
        GuideCard {
            Column {
                GuideRow(stringResource(Res.string.zakatDutyTitle), ZakatGuideContent.DUTY_LINE, { state.push(ZakatPage.DUTY) })
                RowDivider(inset = false)
                GuideRow(stringResource(Res.string.zakatRecipientsTitle), ZakatGuideContent.RECIPIENTS_LINE, { state.push(ZakatPage.RECIPIENTS) })
                RowDivider(inset = false)
                GuideRow(stringResource(Res.string.zakatGivingTitle), ZakatGuideContent.GIVING_LINE, { state.push(ZakatPage.GIVING) })
                RowDivider(inset = false)
                GuideRow(stringResource(Res.string.zakatGapsTitle), ZakatGuideContent.GAPS_LINE, { state.push(ZakatPage.GAPS) })
            }
        }
        SourceNote()
    }
}

/** Əsas hesablayıcı: qırx nöqtə, biri ayrılıb. Hədd bu günün qiyməti ilə göstərilir. */
@Composable
private fun MoneyHero(nisab: Long?, currency: ZakatCurrency, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.primary,
        contentColor = colorScheme.onPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            BoxWithConstraints {
                ShareDots(
                    parts = ZakatCalculator.WEALTH_DIVISOR,
                    taken = true,
                    dot = minOf(16.dp, dotFitting(maxWidth)),
                    color = colorScheme.onPrimary.alpha(0.4f),
                    accent = colorScheme.onPrimary,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        stringResource(Res.string.zakatMoneyTitle),
                        style = typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(ZakatGuideContent.MONEY_LINE, style = contentStyle(typography.bodyMedium), color = colorScheme.onPrimary.alpha(0.9f))
                    if (nisab != null) {
                        Text(
                            stringResource(Res.string.zakatLimitToday, "${ZakatNumbers.money(nisab)} ${currency.name}"),
                            style = typography.bodyMedium,
                            color = colorScheme.onPrimary.alpha(0.9f),
                        )
                    }
                }
                Icon(painterResource(Res.drawable.dr_icon_chevron_right), contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun ShareRow(parts: Int, title: String, line: String, share: ShareKind = ShareKind.PART, onClick: () -> Unit) {
    GuideRow(title, line, onClick) {
        Box(Modifier.width(SHARE_COLUMN)) {
            ShareDots(
                parts = parts,
                taken = true,
                dot = 4.dp,
                color = colorScheme.primary.alpha(0.45f),
                accent = colorScheme.primary,
                share = share,
            )
        }
    }
}

private val SHARE_COLUMN = 72.dp

@Composable
private fun RowDivider(inset: Boolean = true) {
    HorizontalDivider(
        color = colorScheme.outlineVariant.alpha(0.4f),
        modifier = Modifier.padding(start = if (inset) SHARE_COLUMN + 26.dp else 14.dp),
    )
}

// ---------------------------------------------------------------------------------------------
// İzah səhifələri
// ---------------------------------------------------------------------------------------------

@Composable
private fun RulesPage(
    title: String,
    rules: List<ZakatRule>,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
    intro: String? = null,
) {
    GuidePage(title = title, onBack = onBack) {
        intro?.let { NotInBook(it) }
        rules.forEach { RuleCard(it, byTopic, actions) }
        SourceNote()
    }
}

@Composable
private fun RecipientsPage(byTopic: Map<String, List<GuideEvidence>>, actions: EvidenceActions, onBack: () -> Unit) {
    GuidePage(title = stringResource(Res.string.zakatRecipientsTitle), onBack = onBack) {
        val verse = byTopic.of(ZakatTopic.RECIPIENTS)
        verse.forEach { EvidenceQuote(it, verse, actions) }
        ZakatGuideContent.recipients.forEachIndexed { index, recipient ->
            RecipientCard(index + 1, recipient, byTopic, actions)
        }
        ZakatGuideContent.recipientRules.forEach { RuleCard(it, byTopic, actions) }
        SourceNote()
    }
}

/** Nömrə ayədəki sıradır. */
@Composable
private fun RecipientCard(
    number: Int,
    recipient: ZakatRecipient,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
) {
    GuideCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberBadge(number)
                Text(
                    recipient.title,
                    style = contentStyle(typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)),
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(recipient.titleAr, style = arabicStyle(18), color = colorScheme.primary)
            }
            ExplanationText(recipient.text)
            val items = recipient.topic?.let { byTopic.of(it) }.orEmpty()
            if (items.isNotEmpty()) TopicQuotes(items, actions, compact = true)
        }
    }
}
