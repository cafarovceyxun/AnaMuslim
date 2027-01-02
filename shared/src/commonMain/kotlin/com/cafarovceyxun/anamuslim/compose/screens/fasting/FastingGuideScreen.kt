package com.cafarovceyxun.anamuslim.compose.screens.fasting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.screens.hajj.EvidenceActions
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideCard
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideEvidenceHost
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuidePage
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuidePlaces
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideSectionTitle
import com.cafarovceyxun.anamuslim.compose.screens.salah.NotInBook
import com.cafarovceyxun.anamuslim.compose.screens.salah.TopicQuotes
import com.cafarovceyxun.anamuslim.compose.screens.zakat.AmountField
import com.cafarovceyxun.anamuslim.compose.screens.zakat.GuideRow
import com.cafarovceyxun.anamuslim.compose.screens.zakat.RuleText
import com.cafarovceyxun.anamuslim.compose.screens.zakat.ShareDots
import com.cafarovceyxun.anamuslim.compose.screens.zakat.ShareKind
import com.cafarovceyxun.anamuslim.compose.screens.zakat.SourceNote
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.FastingPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.fastingClosedDays
import com.cafarovceyxun.anamuslim.resources.fastingDayTitle
import com.cafarovceyxun.anamuslim.resources.fastingDaysTitle
import com.cafarovceyxun.anamuslim.resources.fastingDutyTitle
import com.cafarovceyxun.anamuslim.resources.fastingExcusedTitle
import com.cafarovceyxun.anamuslim.resources.fastingLastTenTitle
import com.cafarovceyxun.anamuslim.resources.fastingMannersTitle
import com.cafarovceyxun.anamuslim.resources.fastingMonthTitle
import com.cafarovceyxun.anamuslim.resources.fastingOpenDays
import com.cafarovceyxun.anamuslim.resources.fastingQadaDone
import com.cafarovceyxun.anamuslim.resources.fastingQadaField
import com.cafarovceyxun.anamuslim.resources.fastingQadaInvite
import com.cafarovceyxun.anamuslim.resources.fastingQadaLeft
import com.cafarovceyxun.anamuslim.resources.fastingQadaTitle
import com.cafarovceyxun.anamuslim.resources.fastingRamadanSection
import com.cafarovceyxun.anamuslim.resources.fastingSectionTitle
import com.cafarovceyxun.anamuslim.resources.fastingUnitDay
import com.cafarovceyxun.anamuslim.resources.fastingUntilRamadan
import com.cafarovceyxun.anamuslim.resources.fastingValidTitle
import com.cafarovceyxun.anamuslim.resources.fastingVirtueTitle
import com.cafarovceyxun.anamuslim.resources.zakatFitrTitle
import com.cafarovceyxun.anamuslim.resources.zakatGapsTitle
import com.cafarovceyxun.anamuslim.resources.zakatKnowTitle
import com.cafarovceyxun.anamuslim.utils.fasting.FastingGuideContent
import com.cafarovceyxun.anamuslim.utils.fasting.FastingRule
import com.cafarovceyxun.anamuslim.utils.supabase.GuideEvidence
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatGuideContent
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatNumbers
import com.cafarovceyxun.anamuslim.viewModels.FastingViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal enum class FastingPage(val title: StringResource, val line: String = "") {
    ROOT(Res.string.fastingSectionTitle),
    QADA(Res.string.fastingQadaTitle),

    DUTY(Res.string.fastingDutyTitle, FastingGuideContent.DUTY_LINE),
    MONTH(Res.string.fastingMonthTitle, FastingGuideContent.MONTH_LINE),
    DAY(Res.string.fastingDayTitle, FastingGuideContent.DAY_LINE),
    VALID(Res.string.fastingValidTitle, FastingGuideContent.VALID_LINE),
    EXCUSED(Res.string.fastingExcusedTitle, FastingGuideContent.EXCUSED_LINE),
    LAST_TEN(Res.string.fastingLastTenTitle, FastingGuideContent.LAST_TEN_LINE),

    VIRTUE(Res.string.fastingVirtueTitle, FastingGuideContent.VIRTUE_LINE),
    MANNERS(Res.string.fastingMannersTitle, FastingGuideContent.MANNERS_LINE),
    DAYS(Res.string.fastingDaysTitle, FastingGuideContent.DAYS_LINE),
    GAPS(Res.string.zakatGapsTitle, FastingGuideContent.GAPS_LINE),
}

/**
 * Bələdçinin yeri — **ekrandan kənarda**: mənbəni oxucuda açanda bələdçi (tam ekran `Dialog`) bağlanır, qayıdan
 * istifadəçi oxuduğu səhifəni itirməməlidir.
 */
@Stable
class FastingGuideState {
    internal val places = GuidePlaces()
    internal var stack by mutableStateOf(listOf(FastingPage.ROOT))

    internal val page: FastingPage get() = stack.last()

    internal fun push(page: FastingPage) {
        stack = stack + page
    }

    internal fun pop() {
        if (stack.size > 1) stack = stack.dropLast(1)
    }
}

/**
 * Oruc bələdçisi — ana ekrandakı kartdan tam ekran səthdə açılır (Zəkat bələdçisi ilə eyni qurğu, yeni
 * `AppDestination` yoxdur).
 *
 * Kökdə bu günün orucu və qəza sayğacı, altında izahlar var. Mətnlər [FastingGuideContent]-dən, hədis
 * çıxarışları `fasting_evidence`-dən gəlir. [onOpenFitr] Zəkat bələdçisinin fitrə səhifəsini açır: hesablayıcı və
 * dəlillər oradadır, ikinci nüsxə yoxdur.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun FastingGuideScreen(
    state: FastingGuideState,
    onBack: () -> Unit,
    onLeave: () -> Unit,
    onChoosePlace: () -> Unit,
    onOpenFitr: () -> Unit,
) {
    // ⚠️ `viewModel { … }` — factory-siz `viewModel<T>()` iOS-da çökür (docs/DEVELOPMENT.md).
    val fastingViewModel = viewModel { FastingViewModel() }

    BackHandler(enabled = state.stack.size > 1) { state.pop() }
    val back: () -> Unit = { if (state.stack.size > 1) state.pop() else onBack() }

    GuideEvidenceHost(fastingViewModel, state.places, state.stack, onLeave) { byTopic, actions ->
        when (val page = state.page) {
            FastingPage.ROOT -> RootPage(state, back, onChoosePlace, onOpenFitr)
            FastingPage.QADA -> QadaPage(fastingViewModel::setQadaDays, byTopic, actions, back)
            FastingPage.DAYS -> DaysPage(byTopic, actions, back)
            FastingPage.GAPS -> RulesPage(page, FastingGuideContent.gaps, byTopic, actions, back, FastingGuideContent.GAPS_INTRO)
            FastingPage.DUTY -> RulesPage(page, FastingGuideContent.dutyRules, byTopic, actions, back)
            FastingPage.MONTH -> RulesPage(page, FastingGuideContent.monthRules, byTopic, actions, back)
            FastingPage.DAY -> RulesPage(page, FastingGuideContent.dayRules, byTopic, actions, back)
            FastingPage.VALID -> RulesPage(page, FastingGuideContent.validRules, byTopic, actions, back)
            FastingPage.EXCUSED -> RulesPage(page, FastingGuideContent.excusedRules, byTopic, actions, back)
            FastingPage.LAST_TEN -> RulesPage(page, FastingGuideContent.lastTenRules, byTopic, actions, back)
            FastingPage.VIRTUE -> RulesPage(page, FastingGuideContent.virtueRules, byTopic, actions, back)
            FastingPage.MANNERS -> RulesPage(page, FastingGuideContent.mannersRules, byTopic, actions, back)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Kök: bu gün, qəza və bölmələr
// ---------------------------------------------------------------------------------------------

@Composable
private fun RootPage(state: FastingGuideState, onBack: () -> Unit, onChoosePlace: () -> Unit, onOpenFitr: () -> Unit) {
    val today = rememberFastingToday()
    val qada = FastingPreferences.observeQadaDays()

    GuidePage(title = stringResource(Res.string.fastingSectionTitle), onBack = onBack) {
        FastingHero(today, onChoosePlace)

        GuideCard {
            Column {
                today.rulings.forEach { ruling ->
                    GuideRow(
                        FastingGuideContent.rulingTitle(ruling),
                        FastingGuideContent.rulingText(ruling),
                        { state.push(FastingPage.DAYS) },
                    )
                    RowDivider()
                }
                GuideRow(
                    stringResource(Res.string.fastingQadaTitle),
                    if (qada > 0) stringResource(Res.string.fastingQadaLeft, qada) else stringResource(Res.string.fastingQadaInvite),
                    { state.push(FastingPage.QADA) },
                )
            }
        }

        GuideSectionTitle(stringResource(Res.string.fastingRamadanSection))
        GuideCard {
            Column {
                listOf(
                    FastingPage.DUTY, FastingPage.MONTH, FastingPage.DAY, FastingPage.VALID, FastingPage.EXCUSED,
                    FastingPage.LAST_TEN,
                ).forEach { page ->
                    PageRow(page, state)
                    RowDivider()
                }
                GuideRow(stringResource(Res.string.zakatFitrTitle), ZakatGuideContent.FITR_LINE, onOpenFitr)
            }
        }

        GuideSectionTitle(stringResource(Res.string.zakatKnowTitle))
        GuideCard {
            Column {
                listOf(FastingPage.VIRTUE, FastingPage.MANNERS, FastingPage.DAYS, FastingPage.GAPS)
                    .forEachIndexed { index, page ->
                        if (index > 0) RowDivider()
                        PageRow(page, state)
                    }
            }
        }
        SourceNote()
    }
}

@Composable
private fun PageRow(page: FastingPage, state: FastingGuideState) {
    GuideRow(stringResource(page.title), page.line, { state.push(page) })
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.4f), modifier = Modifier.padding(start = 14.dp))
}

// ---------------------------------------------------------------------------------------------
// Qəza sayğacı
// ---------------------------------------------------------------------------------------------

@Composable
private fun QadaPage(
    onChange: (Int) -> Unit,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    // Sahə yerli vəziyyətdən yaşayır: hər hərfin yaddaşdan qayıtmasını gözləsə kursor geri tullanardı.
    var days by remember { mutableStateOf(FastingPreferences.getQadaDays()) }
    val set: (Int) -> Unit = {
        days = it.coerceIn(0, FastingPreferences.MAX_QADA_DAYS)
        onChange(days)
    }
    val today = rememberFastingToday()

    GuidePage(title = stringResource(Res.string.fastingQadaTitle), onBack = onBack) {
        GuideCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AmountField(
                    label = stringResource(Res.string.fastingQadaField),
                    value = if (days > 0) "$days" else "",
                    unit = stringResource(Res.string.fastingUnitDay),
                    onChange = { set(ZakatNumbers.parseCount(it)) },
                    decimals = 0,
                    imeAction = ImeAction.Done,
                )
                if (days in 1..MAX_DOTS) {
                    ShareDots(
                        parts = days,
                        taken = true,
                        dot = 12.dp,
                        color = colorScheme.primary,
                        accent = colorScheme.primary,
                        share = ShareKind.EVERY,
                    )
                }
                Button(onClick = { set(days - 1) }, enabled = days > 0, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.fastingQadaDone))
                }
                today.daysUntilRamadan?.let { left ->
                    Text(
                        stringResource(Res.string.fastingUntilRamadan, left),
                        style = typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        FastingGuideContent.qadaRules.forEach { FastingRuleCard(it, byTopic, actions) }
        SourceNote()
    }
}

/** Nöqtələr bir ayın orucuna qədər çəkilir, artığı rəqəmdən oxunur. */
private const val MAX_DOTS = 30

// ---------------------------------------------------------------------------------------------
// İzah səhifələri
// ---------------------------------------------------------------------------------------------

@Composable
private fun RulesPage(
    page: FastingPage,
    rules: List<FastingRule>,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
    intro: String? = null,
) {
    GuidePage(title = stringResource(page.title), onBack = onBack) {
        intro?.let { NotInBook(it) }
        rules.forEach { FastingRuleCard(it, byTopic, actions) }
        SourceNote()
    }
}

@Composable
private fun DaysPage(byTopic: Map<String, List<GuideEvidence>>, actions: EvidenceActions, onBack: () -> Unit) {
    GuidePage(title = stringResource(Res.string.fastingDaysTitle), onBack = onBack) {
        GuideSectionTitle(stringResource(Res.string.fastingClosedDays))
        FastingGuideContent.closedDays.forEach { FastingRuleCard(it, byTopic, actions) }
        GuideSectionTitle(stringResource(Res.string.fastingOpenDays), Modifier.padding(top = 8.dp))
        FastingGuideContent.openDays.forEach { FastingRuleCard(it, byTopic, actions) }
        SourceNote()
    }
}

/** İzah və altında dəlilləri. */
@Composable
private fun FastingRuleCard(rule: FastingRule, byTopic: Map<String, List<GuideEvidence>>, actions: EvidenceActions) {
    val items = rule.topics.flatMap { byTopic[it.key].orEmpty() }
    GuideCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RuleText(rule.title, rule.text)
            if (items.isNotEmpty()) TopicQuotes(items, actions, compact = true)
        }
    }
}
