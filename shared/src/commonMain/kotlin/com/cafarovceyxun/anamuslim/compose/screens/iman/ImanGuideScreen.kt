package com.cafarovceyxun.anamuslim.compose.screens.iman

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.font.FontWeight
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
import com.cafarovceyxun.anamuslim.compose.screens.zakat.GuideRow
import com.cafarovceyxun.anamuslim.compose.screens.zakat.RuleText
import com.cafarovceyxun.anamuslim.compose.screens.zakat.SourceNote
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.imanAllahTitle
import com.cafarovceyxun.anamuslim.resources.imanAngelsTitle
import com.cafarovceyxun.anamuslim.resources.imanBasicsTitle
import com.cafarovceyxun.anamuslim.resources.imanBooksTitle
import com.cafarovceyxun.anamuslim.resources.imanBranchesTitle
import com.cafarovceyxun.anamuslim.resources.imanBreakTitle
import com.cafarovceyxun.anamuslim.resources.imanDailyTitle
import com.cafarovceyxun.anamuslim.resources.imanGapsTitle
import com.cafarovceyxun.anamuslim.resources.imanGrowthTitle
import com.cafarovceyxun.anamuslim.resources.imanHarmTitle
import com.cafarovceyxun.anamuslim.resources.imanLastDayTitle
import com.cafarovceyxun.anamuslim.resources.imanLivingTitle
import com.cafarovceyxun.anamuslim.resources.imanMessengersTitle
import com.cafarovceyxun.anamuslim.resources.imanPillarsSection
import com.cafarovceyxun.anamuslim.resources.imanQadarTitle
import com.cafarovceyxun.anamuslim.resources.imanSectionTitle
import com.cafarovceyxun.anamuslim.resources.imanShahadaTitle
import com.cafarovceyxun.anamuslim.resources.imanShirkDeeds
import com.cafarovceyxun.anamuslim.resources.imanShirkTitle
import com.cafarovceyxun.anamuslim.resources.imanTaghutTitle
import com.cafarovceyxun.anamuslim.resources.imanTaghutVerses
import com.cafarovceyxun.anamuslim.resources.imanTawhidSection
import com.cafarovceyxun.anamuslim.resources.imanWhisperTitle
import com.cafarovceyxun.anamuslim.resources.zakatKnowTitle
import com.cafarovceyxun.anamuslim.utils.iman.ImanGuideContent
import com.cafarovceyxun.anamuslim.utils.iman.ImanRule
import com.cafarovceyxun.anamuslim.utils.supabase.GuideEvidence
import com.cafarovceyxun.anamuslim.viewModels.ImanViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Bələdçinin səhifələri; [rules] səhifənin izahlarıdır (kök səhifədə boş), [more] ikinci bölməsi. */
internal enum class ImanPage(
    val title: StringResource,
    val line: String = "",
    val rules: List<ImanRule> = emptyList(),
    val intro: String? = null,
    val more: Pair<StringResource, List<ImanRule>>? = null,
) {
    ROOT(Res.string.imanSectionTitle),

    ALLAH(Res.string.imanAllahTitle, ImanGuideContent.ALLAH_LINE, ImanGuideContent.allahRules),
    ANGELS(Res.string.imanAngelsTitle, ImanGuideContent.ANGELS_LINE, ImanGuideContent.angelsRules),
    BOOKS(Res.string.imanBooksTitle, ImanGuideContent.BOOKS_LINE, ImanGuideContent.booksRules),
    MESSENGERS(Res.string.imanMessengersTitle, ImanGuideContent.MESSENGERS_LINE, ImanGuideContent.messengersRules),
    LAST_DAY(Res.string.imanLastDayTitle, ImanGuideContent.LAST_DAY_LINE, ImanGuideContent.lastDayRules),
    QADAR(Res.string.imanQadarTitle, ImanGuideContent.QADAR_LINE, ImanGuideContent.qadarRules),

    TAGHUT(
        Res.string.imanTaghutTitle, ImanGuideContent.TAGHUT_LINE, ImanGuideContent.taghutRules,
        more = Res.string.imanTaghutVerses to ImanGuideContent.taghutVerses,
    ),
    SHAHADA(Res.string.imanShahadaTitle, ImanGuideContent.SHAHADA_LINE, ImanGuideContent.shahadaRules),
    SHIRK(
        Res.string.imanShirkTitle, ImanGuideContent.SHIRK_LINE, ImanGuideContent.shirkRules,
        more = Res.string.imanShirkDeeds to ImanGuideContent.shirkDeeds,
    ),
    DAILY(Res.string.imanDailyTitle, ImanGuideContent.DAILY_LINE, ImanGuideContent.dailyRules),

    BASICS(Res.string.imanBasicsTitle, ImanGuideContent.BASICS_LINE, ImanGuideContent.basicsRules),
    GROWTH(
        Res.string.imanGrowthTitle, ImanGuideContent.GROWTH_LINE, ImanGuideContent.growthRules,
        more = Res.string.imanBranchesTitle to ImanGuideContent.branchRules,
    ),
    LIVING(Res.string.imanLivingTitle, ImanGuideContent.LIVING_LINE, ImanGuideContent.livingRules),
    WHISPER(Res.string.imanWhisperTitle, ImanGuideContent.WHISPER_LINE, ImanGuideContent.whisperRules),
    HARM(Res.string.imanHarmTitle, ImanGuideContent.HARM_LINE, ImanGuideContent.harmRules),
    BREAK(
        Res.string.imanBreakTitle, ImanGuideContent.BREAK_LINE, ImanGuideContent.breakRules, ImanGuideContent.BREAK_INTRO,
    ),
    GAPS(Res.string.imanGapsTitle, ImanGuideContent.GAPS_LINE, ImanGuideContent.gaps, ImanGuideContent.GAPS_INTRO),
}

private val pillarPages =
    listOf(ImanPage.ALLAH, ImanPage.ANGELS, ImanPage.BOOKS, ImanPage.MESSENGERS, ImanPage.LAST_DAY, ImanPage.QADAR)
private val tawhidPages = listOf(ImanPage.TAGHUT, ImanPage.SHAHADA, ImanPage.SHIRK, ImanPage.DAILY)
private val knowPages =
    listOf(
        ImanPage.BASICS, ImanPage.GROWTH, ImanPage.LIVING, ImanPage.WHISPER, ImanPage.HARM, ImanPage.BREAK, ImanPage.GAPS,
    )

/**
 * Bələdçinin yeri — **ekrandan kənarda**: mənbəni oxucuda açanda bələdçi (tam ekran `Dialog`) bağlanır, qayıdan
 * istifadəçi oxuduğu səhifəni itirməməlidir.
 */
@Stable
class ImanGuideState {
    internal val places = GuidePlaces()
    internal var page by mutableStateOf(ImanPage.ROOT)

    internal val path: List<ImanPage> get() = listOf(ImanPage.ROOT, page).distinct()
}

/**
 * İman bələdçisi — ana ekrandakı kartdan tam ekran səthdə açılır (Oruc bələdçisi ilə eyni qurğu, yeni
 * `AppDestination` yoxdur).
 *
 * Kökdə imanın altı əsası, tövhid və qalan izahlar var. Mətnlər [ImanGuideContent]-dən, ayə və hədis çıxarışları
 * `iman_evidence`-dən gəlir.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ImanGuideScreen(state: ImanGuideState, onBack: () -> Unit, onLeave: () -> Unit) {
    // ⚠️ `viewModel { … }` — factory-siz `viewModel<T>()` iOS-da çökür (docs/DEVELOPMENT.md).
    val imanViewModel = viewModel { ImanViewModel() }

    val inPage = state.page != ImanPage.ROOT
    BackHandler(enabled = inPage) { state.page = ImanPage.ROOT }
    val back: () -> Unit = { if (inPage) state.page = ImanPage.ROOT else onBack() }

    GuideEvidenceHost(imanViewModel, state.places, state.path, onLeave) { byTopic, actions ->
        when (val page = state.page) {
            ImanPage.ROOT -> RootPage(state, byTopic, actions, back)
            else -> RulesPage(page, byTopic, actions, back)
        }
    }
}

@Composable
private fun RootPage(
    state: ImanGuideState,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    GuidePage(title = stringResource(Res.string.imanSectionTitle), onBack = onBack) {
        ImanRuleCard(ImanGuideContent.intro, byTopic, actions)

        GuideSectionTitle(stringResource(Res.string.imanPillarsSection))
        PageList(pillarPages, state, numbered = true)

        GuideSectionTitle(stringResource(Res.string.imanTawhidSection))
        PageList(tawhidPages, state)

        GuideSectionTitle(stringResource(Res.string.zakatKnowTitle))
        PageList(knowPages, state)

        SourceNote(ImanGuideContent.SOURCE_NOTE)
    }
}

@Composable
private fun PageList(pages: List<ImanPage>, state: ImanGuideState, numbered: Boolean = false) {
    GuideCard {
        Column {
            pages.forEachIndexed { index, page ->
                if (index > 0) {
                    HorizontalDivider(
                        color = colorScheme.outlineVariant.alpha(0.4f),
                        modifier = Modifier.padding(start = 14.dp),
                    )
                }
                GuideRow(
                    title = stringResource(page.title),
                    line = page.line,
                    onClick = { state.page = page },
                    leading = if (numbered) ({ PillarNumber(index + 1) }) else null,
                )
            }
        }
    }
}

@Composable
private fun PillarNumber(number: Int) {
    Box(
        modifier = Modifier.size(28.dp).background(colorScheme.primary.alpha(0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$number",
            style = typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colorScheme.primary,
        )
    }
}

@Composable
private fun RulesPage(
    page: ImanPage,
    byTopic: Map<String, List<GuideEvidence>>,
    actions: EvidenceActions,
    onBack: () -> Unit,
) {
    GuidePage(title = stringResource(page.title), onBack = onBack) {
        page.intro?.let { NotInBook(it) }
        page.rules.forEach { ImanRuleCard(it, byTopic, actions) }
        page.more?.let { (title, rules) ->
            GuideSectionTitle(stringResource(title), Modifier.padding(top = 8.dp))
            rules.forEach { ImanRuleCard(it, byTopic, actions) }
        }
        SourceNote(ImanGuideContent.SOURCE_NOTE)
    }
}

/** İzah və altında dəlilləri. */
@Composable
private fun ImanRuleCard(rule: ImanRule, byTopic: Map<String, List<GuideEvidence>>, actions: EvidenceActions) {
    val items = rule.topics.flatMap { byTopic[it.key].orEmpty() }
    GuideCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RuleText(rule.title, rule.text)
            if (items.isNotEmpty()) TopicQuotes(items, actions, compact = true)
        }
    }
}
