package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSectionState
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_edit
import com.cafarovceyxun.anamuslim.resources.homePrayerSize
import com.cafarovceyxun.anamuslim.resources.homeSectionChange
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

/**
 * Ana ekranda bölmənin **üstünə basılı saxlayıb sürükləməklə** yerini dəyişmək.
 *
 * ### Niyə ayrıca rejim yoxdur
 * Uzun basma birbaşa sürükləməni başladır, buraxanda düzən yazılır — arada «düzənləmə rejimi»
 * yoxdur. Rejim olsaydı, açıq qaldığı müddətdə kartlara toxunmaq lazım gələrdi ki, kliklər udulsun;
 * kliki udan hər üsul (üst təbəqə, `detectTapGestures`) isə **eyni jest ötürücüsündən** keçir və
 * uzun basmanı da udur. Jest-yönlü variantda belə bir toqquşma ümumiyyətlə yaranmır.
 * Bölmələri gizlətmək/göstərmək Ayarlar → «Ana ekranı düzənlə»-də qalır.
 *
 * ### «Dəyişdir» düyməsi
 * Eyni uzun basma bölmənin üstündə «Dəyişdir» düyməsini çıxarır ([HomeReorderState.selected]).
 * Barmaq tərpənsə düymə yox olur və sürükləmə davam edir; tərpənmədən qaldırılsa düymə qalır.
 * ⚠️ İkinci halda barmağın qaldırılması **Initial** keçidində udulmalıdır: bölmənin öz `clickable`-ı
 * uzun basmadan xəbərsizdir və buraxılışı adi toxunuş sayıb başqa ekran açardı.
 *
 * ### Niyə `LazyColumn` deyil
 * Ana ekran adi `Column` + `verticalScroll`-dur, ona görə hazır `animateItem`/`reorderable`
 * naxışları işləmir: yerdəyişmə **ölçülmüş hündürlüklər** üzərində əl ilə hesablanır.
 *
 * ⚠️ **Hündürlüyü sıfır olan bölmə keçilir.** [FeatureStoriesRow], `HomeSectionSuggestions` və
 * başqaları boş olanda heç nə emit etmir; onları sıradan çıxarmasaq istifadəçi görmədiyi elementin
 * üstündən «keçər» və buraxılan yer səhv olardı.
 */
@Stable
class HomeReorderState internal constructor(
    private val scope: CoroutineScope,
    private val onCommit: suspend (List<HomeSectionState>) -> Unit,
) {
    /** Sürüklənən bölmə; sürükləmə getmirsə null. */
    var dragging by mutableStateOf<HomeSection?>(null)
        private set

    /** Sürüklənən kartın öz yerindən şaquli sürüşməsi (px). */
    var dragOffsetY by mutableFloatStateOf(0f)
        private set

    /**
     * Sürükləmə boyu işlənən sıra. **Yalnız [dragging] null olmayanda mənalıdır** — sürükləmə
     * bitəndən sonra ekran yenə saxlanılan düzəni oxuyur, ona görə burada köhnə nüsxə qalmır.
     */
    var order by mutableStateOf<List<HomeSectionState>>(emptyList())
        private set

    /** Üstündə «Dəyişdir» düyməsi görünən bölmə. */
    var selected by mutableStateOf<HomeSection?>(null)
        private set

    /** Uzun basmadan sonra barmaq toxunuş həddindən çox tərpənibmi. */
    private var moved = false
    private var travelled = 0f

    internal fun isHolding(section: HomeSection): Boolean = dragging == section && !moved

    internal fun deselect() {
        selected = null
    }

    /** [rootY] seçilmiş bölmədən kənardadırsa düyməni gizlədir. */
    internal fun deselectOutside(rootY: Float) {
        val section = selected ?: return
        val top = tops[section] ?: return
        if (rootY < top || rootY > top + heightOf(section)) selected = null
    }

    /** Bölmənin görünüş sahəsinin yuxarısından məsafəsi (px). */
    internal fun offsetInViewport(section: HomeSection): Float = (tops[section] ?: viewportTop) - viewportTop

    internal fun rootY(yInViewport: Float): Float = viewportTop + yInViewport

    private val heights = mutableStateMapOf<HomeSection, Int>()
    private val tops = mutableStateMapOf<HomeSection, Float>()

    /** Barmağın kök koordinat sistemindəki Y mövqeyi — avto-sürüşmə bunu oxuyur. */
    private var pointerY = 0f

    private var viewportTop = 0f
    private var viewportHeight = 0f
    private var autoScrollEdge = 0f

    /**
     * Ölçü və mövqe `graphicsLayer`-dən **kənar** qatdan gəlir: sürüşdürməni eyni düyünə qoysaydıq
     * `positionInRoot()` sürüşməni özü də sayardı və hesab öz quyruğunu qovardı.
     */
    internal fun positioned(section: HomeSection, height: Int, topInRoot: Float) {
        heights[section] = height
        tops[section] = topInRoot
    }

    internal fun setViewport(topInRoot: Float, height: Float, edge: Float) {
        viewportTop = topInRoot
        viewportHeight = height
        autoScrollEdge = edge
    }

    private fun heightOf(section: HomeSection): Int = heights[section] ?: 0

    /** Boş (hündürlüyü sıfır) bölməni sürükləmək olmaz — tutmağa bir şey yoxdur. */
    internal fun canDrag(section: HomeSection): Boolean = heightOf(section) > 0

    internal fun startDrag(
        section: HomeSection,
        layout: List<HomeSectionState>,
        pointerYInElement: Float,
    ) {
        if (!canDrag(section)) return

        order = layout
        dragging = section
        selected = section
        moved = false
        travelled = 0f
        dragOffsetY = 0f
        pointerY = (tops[section] ?: 0f) + pointerYInElement
    }

    internal fun drag(deltaY: Float, pointerYInElement: Float, slop: Float) {
        val section = dragging ?: return

        travelled += deltaY
        if (!moved && abs(travelled) > slop) {
            moved = true
            selected = null
        }

        pointerY = (tops[section] ?: 0f) + pointerYInElement
        dragOffsetY += deltaY
        settle(section)
    }

    /**
     * Avto-sürüşmə səhifəni tərpədəndə kart barmağın altında qalsın deyə eyni delta sürüşməyə
     * əlavə olunur — yəni sürüşmə kartın siyahıdakı hərəkəti kimi sayılır.
     */
    internal fun scrolled(deltaY: Float) {
        val section = dragging ?: return

        dragOffsetY += deltaY
        settle(section)
    }

    /**
     * Sürüşmə qonşunun hündürlüyünün yarısını keçəndə yer dəyişir və həmin hündürlük sürüşmədən
     * çıxılır — kart barmağın altında qalır, siyahı isə altından sürüşür. Bir jestdə bir neçə
     * addım keçmək mümkün olduğu üçün dövrədir.
     */
    private fun settle(section: HomeSection) {
        while (true) {
            val index = order.indexOfFirst { it.section == section }
            if (index < 0) return

            val direction = if (dragOffsetY > 0f) 1 else -1

            var target = index + direction
            while (target in order.indices && heightOf(order[target].section) <= 0) {
                target += direction
            }
            if (target !in order.indices) return

            val neighbour = heightOf(order[target].section)
            if (abs(dragOffsetY) < neighbour / 2f) return

            order = order.toMutableList().apply { add(target, removeAt(index)) }
            dragOffsetY -= direction * neighbour
        }
    }

    internal fun endDrag() {
        val moved = order
        dragging = null
        dragOffsetY = 0f

        // Kompozisiya ömrünə bağlı olmayan scope: yazı bir addımlıqdır, amma buraxma anında ekran
        // onsuz da yenidən qurulur.
        scope.launch { onCommit(moved) }
    }

    internal fun cancelDrag() {
        dragging = null
        dragOffsetY = 0f
    }

    /**
     * Barmaq görünüş sahəsinin kənar zolağındadırsa saniyədə neçə piksel sürüşmək lazım olduğunu
     * verir; kənardan uzaqda sıfır. Sürət zolağın içində xəttidir — kənara yaxınlaşdıqca sürətlənir.
     */
    internal fun autoScrollDelta(maxStep: Float): Float {
        if (dragging == null || viewportHeight <= 0f || autoScrollEdge <= 0f) return 0f

        val topEdge = viewportTop + autoScrollEdge
        val bottomEdge = viewportTop + viewportHeight - autoScrollEdge

        return when {
            pointerY < topEdge -> -maxStep * ((topEdge - pointerY) / autoScrollEdge).coerceIn(0f, 1f)
            pointerY > bottomEdge ->
                maxStep * ((pointerY - bottomEdge) / autoScrollEdge).coerceIn(0f, 1f)

            else -> 0f
        }
    }
}

@Composable
fun rememberHomeReorderState(
    onCommit: suspend (List<HomeSectionState>) -> Unit,
): HomeReorderState {
    val scope = rememberCoroutineScope()
    return remember(scope) { HomeReorderState(scope, onCommit) }
}

/**
 * Bir ana ekran bölməsini sürüklənə bilən edir.
 *
 * İki qat var və bu **qəsdəndir**: çöl qutu ölçünü/mövqeyi bildirir və jesti tutur, iç qutu isə
 * `graphicsLayer` ilə sürüşür. Bir qatda birləşsəydi sürüşmə `positionInRoot()`-a da düşərdi.
 */
@Composable
internal fun ReorderableHomeSection(
    state: HomeReorderState,
    section: HomeSection,
    layout: List<HomeSectionState>,
    onChange: () -> Unit,
    /** Ölçüsü dəyişə bilən bölmədə «Dəyişdir» ilə birlikdə alt kənarda tutacaq da çıxır. */
    resize: PrayerResizeState?,
    content: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val dragging = state.dragging == section

    // ⚠️ Sıra `pointerInput`-un açarı OLA BİLMƏZ: hər yerdəyişmədə açar dəyişər, jest ötürücüsü
    // yenidən qurular və sürükləmə barmaq hələ ekranda ikən kəsilərdi.
    val currentLayout by rememberUpdatedState(layout)

    // Bölmə gizlədiləndə ölçüsü ilə birlikdə sıradan da çıxmalıdır: köhnə hündürlük qalsaydı
    // sürükləmə görünməyən bölmə ilə «yer dəyişər» və ekranda heç nə baş verməzdi.
    DisposableEffect(section) {
        onDispose { state.positioned(section, height = 0, topInRoot = 0f) }
    }

    Box(
        modifier = Modifier
            .onGloballyPositioned {
                state.positioned(section, it.size.height, it.positionInRoot().y)
            }
            // Qaldırılmış kart qonşularının üstündə çəkilməlidir, yoxsa kölgəsi altda qalır.
            .zIndex(if (dragging) 1f else 0f)
            // Tərpənmədən buraxılan uzun basma bölmənin öz düymələrinə çatmasın (bax fayl başlığı).
            .pointerInput(section) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (state.isHolding(section)) {
                            event.changes.forEach { if (it.changedToUp()) it.consume() }
                        }
                    }
                }
            }
            .pointerInput(section, resize) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        if (!state.canDrag(section) || resize?.dragging == true) return@detectDragGesturesAfterLongPress

                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        state.startDrag(section, currentLayout, offset.y)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        state.drag(dragAmount.y, change.position.y, viewConfiguration.touchSlop)
                    },
                    onDragEnd = { state.endDrag() },
                    onDragCancel = { state.cancelDrag() },
                )
            },
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                translationY = if (dragging) state.dragOffsetY else 0f

                val lift = if (dragging) 1.02f else 1f
                scaleX = lift
                scaleY = lift
                shadowElevation = if (dragging) 16.dp.toPx() else 0f
            },
        ) {
            content()
        }

        if (state.selected == section) {
            SectionChangeOverlay(
                onChange = {
                    state.deselect()
                    onChange()
                },
                onDismiss = state::deselect,
                resize = resize,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

private val HANDLE_ZONE = 44.dp

/**
 * Seçilmiş bölmənin üstündə qaralma və «Dəyişdir» düyməsi; düymədən kənara toxunanda yox olur.
 * Alt kənardakı tutacaq aşağı-yuxarı çəkiləndə bölmə böyüyüb-kiçilir, bu vaxt qaralma götürülür ki,
 * nəticə görünsün.
 */
@Composable
private fun SectionChangeOverlay(
    onChange: () -> Unit,
    onDismiss: () -> Unit,
    resize: PrayerResizeState?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHomePalette.current
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, tween(160)) }
    val resizing = resize?.dragging == true
    val sizeLabel = stringResource(Res.string.homePrayerSize)

    Box(
        modifier = modifier
            .graphicsLayer { alpha = shown.value }
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(homeShape(22.dp))
            .background(Color.Black.copy(alpha = if (resizing) 0f else 0.42f))
            .border(2.dp, palette.accent, homeShape(22.dp))
            .clickable(interactionSource = null, indication = null, onClick = onDismiss)
            // Jest bütün örtüyün üstündədir, tutacağın yox: tutacaq barmaqla birlikdə hərəkət edir və
            // öz koordinatlarında barmaq yerindən tərpənmir. Örtüyün yuxarı kənarı isə sabitdir.
            .then(if (resize == null) Modifier else Modifier.resizeFromBottom(resize)),
        contentAlignment = Alignment.Center,
    ) {
        if (!resizing) Row(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = 0.86f + 0.14f * shown.value
                    scaleY = scaleX
                }
                .clip(CircleShape)
                .background(Color.White)
                .clickable(role = Role.Button, onClick = onChange)
                .heightIn(min = 48.dp)
                .padding(start = 18.dp, end = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.dr_icon_edit),
                contentDescription = null,
                tint = Color(0xFF14201B),
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(Res.string.homeSectionChange),
                style = homeText(16, 22, FontWeight.SemiBold),
                color = Color(0xFF14201B),
                maxLines = 1,
            )
        }

        if (resize != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 7.dp)
                    .size(width = 56.dp, height = 22.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
                    .border(2.dp, Color.White, CircleShape)
                    .semantics { contentDescription = sizeLabel },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(width = 18.dp, height = 12.dp)) { drawUpDown() }
            }
        }
    }
}

/** İki ox — yuxarı və aşağı: tutacağın hansı istiqamətdə çəkildiyini göstərir. */
private fun DrawScope.drawUpDown() {
    val stroke = 2.dp.toPx()
    val reach = size.width * 0.28f
    listOf(0f to 1f, size.height to -1f).forEach { (tip, way) ->
        val foot = tip + way * size.height * 0.34f
        drawLine(Color.White, Offset(center.x - reach, foot), Offset(center.x, tip), stroke, StrokeCap.Round)
        drawLine(Color.White, Offset(center.x + reach, foot), Offset(center.x, tip), stroke, StrokeCap.Round)
    }
}

private fun Modifier.resizeFromBottom(resize: PrayerResizeState): Modifier = pointerInput(resize) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.position.y < size.height - HANDLE_ZONE.toPx()) return@awaitEachGesture

        down.consume()
        resize.start()
        try {
            do {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                resize.drag(change.positionChange().y / PRAYER_RESIZE_RANGE.toPx())
                // Səhifə sürüşməsin, bölmə də sürüklənməsin.
                change.consume()
            } while (change.pressed)
        } finally {
            resize.end()
        }
    }
}
