package com.cafarovceyxun.anamuslim.compose.screens.hajj

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

/**
 * Bələdçinin səhifələrində qalınan yer.
 *
 * Bölmə açılanda əvvəlki səhifə kompozisiyadan çıxır və `rememberScrollState()` onunla birlikdə silinirdi: siyahının
 * axırından bölməyə girib qayıdan istifadəçi özünü siyahının başında tapırdı. Burada hər səhifənin yeri **ona aparan
 * yolla** saxlanılır: geri qayıdanda yerindədir, yenidən açılan səhifə isə başdan başlayır.
 */
internal class GuidePlaces {
    private val places = mutableMapOf<List<Any>, MutableMap<Any, Any>>()

    /** [path] yolundakı səhifənin yerləri. Artıq geridə qalmayan (bağlanmış) səhifələrinki unudulur. */
    fun at(path: List<Any>): MutableMap<Any, Any> {
        places.keys.filterNot { path.size >= it.size && path.subList(0, it.size) == it }.forEach(places::remove)
        return places.getOrPut(path.toList()) { mutableMapOf() }
    }

    fun clear() = places.clear()
}

private val LocalGuidePlace = compositionLocalOf<MutableMap<Any, Any>> { mutableMapOf() }

@Composable
internal fun GuidePlaceHost(places: GuidePlaces, path: List<Any>, content: @Composable () -> Unit) {
    val place = remember(places, path) { places.at(path) }
    CompositionLocalProvider(LocalGuidePlace provides place, content = content)
}

/** Səhifənin sürüşməsi. Vərəqlənən addımlarda hər addım öz [key]-i ilə ayrılır. */
@Composable
internal fun rememberGuideScroll(key: Any = Unit): ScrollState {
    val place = LocalGuidePlace.current
    return remember(place, key) { place.getOrPut(key) { ScrollState(0) } as ScrollState }
}

@Composable
internal fun rememberGuideListState(): LazyListState {
    val place = LocalGuidePlace.current
    return remember(place) { place.getOrPut("list") { LazyListState() } as LazyListState }
}
