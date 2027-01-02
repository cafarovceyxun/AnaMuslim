package com.cafarovceyxun.anamuslim.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.cafarovceyxun.anamuslim.compose.screens.dua.AsmaScreenState
import com.cafarovceyxun.anamuslim.compose.screens.dua.DuaScreenState
import com.cafarovceyxun.anamuslim.compose.screens.fasting.FastingGuideState
import com.cafarovceyxun.anamuslim.compose.screens.hajj.HajjGuideState
import com.cafarovceyxun.anamuslim.compose.screens.iman.ImanGuideState
import com.cafarovceyxun.anamuslim.compose.screens.salah.SalahGuideState
import com.cafarovceyxun.anamuslim.compose.screens.zakat.ZakatGuideState

enum class HomeGuideScreen { IMAN, DUA, ASMA, HAJJ, SALAH, ZAKAT, FASTING }

/**
 * Ana ekrandan açılan bələdçilər: hansı açıqdır və istifadəçi onun harasındadır.
 *
 * ViewModel-dədir, `remember`-də yox: mənbəni oxucuda açanda ana ekran kompozisiyadan çıxır (oxucu eyni `NavHost`-un
 * route-udur) və `remember` silinir — istifadəçi oxucudan qayıdanda bələdçinin əvəzinə ana ekranı görürdü.
 */
class HomeGuidesViewModel : ViewModel() {
    val iman = ImanGuideState()
    val hajj = HajjGuideState()
    val salah = SalahGuideState()
    val zakat = ZakatGuideState()
    val fasting = FastingGuideState()

    var dua by mutableStateOf(DuaScreenState())
        private set
    var asma by mutableStateOf(AsmaScreenState())
        private set

    var opened by mutableStateOf<HomeGuideScreen?>(null)
        private set

    /** Açıq bələdçini açan bələdçi (Oruc → Fitrə): bağlananda ora qayıdılır. */
    private var openedFrom: HomeGuideScreen? = null

    /** Başqa ekrana keçmək üçün müvəqqəti bağlanan bələdçi — ana ekrana qayıdanda yenidən açılır. */
    private var left: HomeGuideScreen? = null

    fun open(screen: HomeGuideScreen) {
        if (screen == HomeGuideScreen.ZAKAT) zakat.openRoot()
        left = null
        openedFrom = null
        opened = screen
    }

    fun openFitrFromFasting() {
        zakat.openFitr()
        openedFrom = HomeGuideScreen.FASTING
        opened = HomeGuideScreen.ZAKAT
    }

    /** İstifadəçi bələdçini özü bağlayır: növbəti dəfə başdan açılır (yazdıqları və işarələdikləri qalır). */
    fun close() {
        when (opened) {
            HomeGuideScreen.IMAN -> iman.places.clear()
            HomeGuideScreen.HAJJ -> hajj.places.clear()
            HomeGuideScreen.SALAH -> salah.places.clear()
            HomeGuideScreen.ZAKAT -> zakat.places.clear()
            HomeGuideScreen.FASTING -> fasting.places.clear()
            HomeGuideScreen.DUA -> dua = DuaScreenState()
            HomeGuideScreen.ASMA -> asma = AsmaScreenState()
            null -> Unit
        }
        opened = openedFrom
        openedFrom = null
    }

    /** Bələdçidən başqa ekran açılır: pəncərə onun qarşısını kəsməsin. Qayıdanda [returnToLeft] yerini açır. */
    fun leave() {
        left = opened
        opened = null
    }

    fun returnToLeft() {
        opened = left ?: return
        left = null
    }
}
