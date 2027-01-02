package com.cafarovceyxun.anamuslim.compose.screens.zakat

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.common.AppBar
import com.cafarovceyxun.anamuslim.compose.components.common.ReadableWidthColumn
import com.cafarovceyxun.anamuslim.compose.components.common.dialogKeyboardPadding
import com.cafarovceyxun.anamuslim.compose.screens.hajj.EvidenceActions
import com.cafarovceyxun.anamuslim.compose.screens.hajj.GuideCard
import com.cafarovceyxun.anamuslim.compose.screens.hajj.HajjEvidenceSection
import com.cafarovceyxun.anamuslim.compose.screens.hajj.contentStyle
import com.cafarovceyxun.anamuslim.compose.screens.hajj.rememberGuideScroll
import com.cafarovceyxun.anamuslim.compose.screens.salah.TopicQuotes
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_right
import com.cafarovceyxun.anamuslim.resources.dr_icon_refresh
import com.cafarovceyxun.anamuslim.resources.reset
import com.cafarovceyxun.anamuslim.utils.supabase.GuideEvidence
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatGuideContent
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatNumbers
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatRule
import com.cafarovceyxun.anamuslim.utils.zakat.ZakatTopic
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Nöqtələrin sırası: onluq — «qırxda bir» dörd sıradır, «onda bir» bir sıra. */
private const val DOTS_PER_ROW = 10

/** Bundan alçaq yerdə (yatıq telefonda klaviatura açıq) nəticə paneli bir sətrə yığılır. */
private val COMPACT_HEIGHT = 380.dp

/** Mövzunun dəlilləri, sırası ilə. */
internal fun Map<String, List<GuideEvidence>>.of(topic: ZakatTopic): List<GuideEvidence> = this[topic.key].orEmpty()

/** Zəkatın mala nisbəti; [reach] — payın axırıncı nöqtədən məsafəsi, addımla. */
internal enum class ShareKind(val reach: Float) {
    /** Malın bir hissəsi: son nöqtə sıradan çıxır, yerində boş halqa qalır. */
    PART(1.1f),

    /** Malın içindən deyil (beş dəvəyə bir qoyun): nöqtələr yerində qalır, kənara biri qoyulur. */
    ADDED(1.6f),

    /** Hər nöqtə paydır: fitrədə bir nöqtə bir adamın bir saasıdır. */
    EVERY(0f),
}

/** Onluq sıranın payı ilə birlikdə eni — nöqtənin ölçüsü ilə. */
private const val ROW_WIDTH_IN_DOTS = 17.4f

/** [width]-ə sığan ən böyük nöqtə. */
internal fun dotFitting(width: Dp): Dp = width / ROW_WIDTH_IN_DOTS

/**
 * Zəkat payının şəkli: mal [parts] nöqtədir, biri zəkatdır. «Qırxda bir», «onda bir» və «beşdə bir» yan-yana
 * eyni ölçü ilə çəkilir, ona görə fərqi oxumadan görünür. [taken] — pay ayrılıb.
 */
@Composable
internal fun ShareDots(
    parts: Int,
    taken: Boolean,
    dot: Dp,
    color: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    share: ShareKind = ShareKind.PART,
) {
    val columns = minOf(parts, DOTS_PER_ROW)
    val rows = (parts + DOTS_PER_ROW - 1) / DOTS_PER_ROW
    val step = dot * 1.6f
    val out by animateFloatAsState(if (taken) 1f else 0f, tween(450, easing = FastOutSlowInEasing))
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl

    // Payın yeri həmişə ayrılır — o görünəndə panel sürüşməsin.
    Canvas(modifier.size(width = step * (columns - 1 + share.reach) + dot * 1.2f, height = step * (rows - 1) + dot * 1.3f)) {
        val r = dot.toPx() / 2
        val stepPx = step.toPx()

        fun center(index: Int): Offset {
            val x = r + index % DOTS_PER_ROW * stepPx
            val y = r * 1.3f + index / DOTS_PER_ROW * stepPx
            return Offset(if (mirrored) size.width - x else x, y)
        }

        val last = center(parts - 1)
        val aside = stepPx * share.reach * if (mirrored) -1 else 1
        when (share) {
            ShareKind.EVERY -> repeat(parts) { drawCircle(accent, r, center(it)) }

            ShareKind.ADDED -> {
                repeat(parts) { drawCircle(color, r, center(it)) }
                drawCircle(accent, r * 1.3f * out, last.copy(x = last.x + aside))
            }

            ShareKind.PART -> {
                repeat(parts - 1) { drawCircle(color, r, center(it)) }
                if (out > 0f) drawCircle(color.copy(alpha = color.alpha * out), r * 0.8f, last, style = Stroke(r * 0.4f))
                drawCircle(lerp(color, accent, out), r * (1 + 0.3f * out), last.copy(x = last.x + aside * out))
            }
        }
    }
}

/**
 * Hesabın cavabı — səhifənin altında sabit durur. Mal həddə çatanda panel rənglənir və bir nöqtə sıradan çıxır;
 * çatmayanda sakit qalır.
 *
 * [parts] boşdursa nöqtə çəkilmir: sürüdə pay sabit kəsr deyil, cavabı cədvəlin rənglənən sətri göstərir.
 */
@Composable
internal fun ZakatResultBar(
    parts: Int?,
    due: Boolean,
    headline: String,
    lines: List<String>,
    compact: Boolean,
    share: ShareKind = ShareKind.PART,
) {
    val container by animateColorAsState(if (due) colorScheme.primary else colorScheme.surfaceContainer, tween(300))
    val content by animateColorAsState(if (due) colorScheme.onPrimary else colorScheme.onSurface, tween(300))

    Surface(color = container, contentColor = content, shadowElevation = 8.dp) {
        ReadableWidthColumn {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = if (compact) 8.dp else 16.dp)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!compact && parts != null) {
                    ShareDots(parts, taken = due, dot = 7.dp, color = content.alpha(0.4f), accent = content, share = share)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        ZakatNumbers.keepTogether(headline),
                        style = if (due) typography.titleLarge.copy(fontWeight = FontWeight.Bold) else typography.titleMedium,
                    )
                    if (!compact) {
                        lines.forEach { Text(ZakatNumbers.keepTogether(it), style = typography.bodySmall, color = content.alpha(0.85f)) }
                    }
                }
            }
        }
    }
}

/**
 * Hesablayıcı səhifəsi: bar, sürüşən məzmun və altda sabit nəticə. Klaviatura açılanda nəticə onun üstünə qalxır
 * ([dialogKeyboardPadding]) — rəqəm yazıldıqca cavab görünür.
 */
@Composable
internal fun CalculatorPage(
    title: String,
    onBack: () -> Unit,
    onReset: (() -> Unit)?,
    result: @Composable (compact: Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().dialogKeyboardPadding()) {
        val compact = maxHeight < COMPACT_HEIGHT
        Scaffold(
            topBar = {
                AppBar(title = title, onBack = onBack) {
                    if (onReset != null) {
                        IconButton(onClick = onReset) {
                            Icon(painterResource(Res.drawable.dr_icon_refresh), stringResource(Res.string.reset))
                        }
                    }
                }
            },
            bottomBar = { result(compact) },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberGuideScroll())) {
                ReadableWidthColumn {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) { content() }
                }
            }
        }
    }
}

/** Kartın içində bir sual: ad, altında rəqəm sahəsi, lazımdırsa qeyd. */
@Composable
internal fun AmountField(
    label: String,
    value: String,
    unit: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    decimals: Int = 2,
    note: String? = null,
    placeholder: String = "0",
    imeAction: ImeAction = ImeAction.Next,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = typography.bodyMedium, color = colorScheme.onSurface)
        AmountInput(label, value, unit, onChange, decimals = decimals, placeholder = placeholder, imeAction = imeAction)
        note?.let { Text(it, style = contentStyle(typography.bodySmall), color = colorScheme.onSurfaceVariant) }
    }
}

/**
 * Rəqəm sahəsi: minliklər yazıldıqca ayrılır, vahid sağda durur.
 *
 * Çərçivə `decorationBox`-dadır: onda bütün qutu sahənin özüdür — harasına toxunulsa yazı başlayır, klaviatura
 * açılanda isə yalnız kursor yox, bütöv çərçivə görünən yerə sürüşür.
 */
@Composable
internal fun AmountInput(
    label: String,
    value: String,
    unit: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    decimals: Int = 2,
    placeholder: String = "0",
    imeAction: ImeAction = ImeAction.Next,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val shape = RoundedCornerShape(12.dp)
    val number = typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)

    BasicTextField(
        value = value,
        onValueChange = { onChange(ZakatNumbers.sanitize(it, decimals)) },
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        singleLine = true,
        textStyle = number.copy(color = colorScheme.onSurface),
        cursorBrush = SolidColor(colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimals > 0) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = imeAction,
        ),
        visualTransformation = ThousandsTransformation,
        interactionSource = interactions,
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .background(colorScheme.surfaceVariant.alpha(0.5f), shape)
                    .border(1.5.dp, if (focused) colorScheme.primary else Color.Transparent, shape)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(placeholder, style = number, color = colorScheme.onSurfaceVariant.alpha(0.45f))
                    inner()
                }
                Text(unit, style = typography.bodyLarge, color = colorScheme.onSurfaceVariant)
            }
        },
    )
}

/** «16750» → «16 750»: yalnız görünüş, saxlanan mətn dəyişmir. */
private object ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        return TransformedText(
            AnnotatedString(ZakatNumbers.group(raw)),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = offset + ZakatNumbers.groupsBefore(raw, offset)

                override fun transformedToOriginal(offset: Int): Int =
                    (raw.length downTo 0).first { originalToTransformed(it) <= offset }
            },
        )
    }
}

/** İzah və altında dəlilləri. Zikr Dua ekranının bloku kimi göstərilir. */
@Composable
internal fun RuleCard(rule: ZakatRule, byTopic: Map<String, List<GuideEvidence>>, actions: EvidenceActions) {
    val items = rule.topics.flatMap { byTopic.of(it) }
    GuideCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RuleText(rule.title, rule.text)
            val (dhikr, evidence) = items.partition { it.isDhikr }
            if (dhikr.isNotEmpty()) HajjEvidenceSection(dhikr, actions, showTitles = false)
            if (evidence.isNotEmpty()) TopicQuotes(evidence, actions, compact = true)
        }
    }
}

@Composable
internal fun RuleText(title: String, text: String) {
    Text(
        title,
        style = contentStyle(typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)),
        color = colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
    )
    ExplanationText(text)
}

@Composable
internal fun ExplanationText(text: String) {
    Text(
        ZakatNumbers.keepTogether(text),
        style = contentStyle(typography.bodyMedium),
        color = colorScheme.onSurfaceVariant,
        // Mətn soldan sağadır: ərəbcə interfeysdə qısa sətir sağa, uzunu sola dayanmasın.
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Siyahı sətri: solda işarə (nöqtələr), ad və qısa izah, sağda ox. */
@Composable
internal fun GuideRow(title: String, line: String, onClick: () -> Unit, leading: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading?.invoke()
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colorScheme.onSurface)
            Text(line, style = contentStyle(typography.bodySmall), color = colorScheme.onSurfaceVariant)
        }
        Icon(
            painterResource(Res.drawable.dr_icon_chevron_right),
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant.alpha(0.6f),
            modifier = Modifier.size(16.dp),
        )
    }
}

/** Səhifənin sonu: nömrələrin kitabı və izahların qaralama olduğu. */
@Composable
internal fun SourceNote(text: String = ZakatGuideContent.SOURCE_NOTE) {
    Text(
        text,
        style = contentStyle(typography.bodySmall),
        color = colorScheme.onSurfaceVariant.alpha(0.8f),
        modifier = Modifier.padding(horizontal = 2.dp),
    )
}
