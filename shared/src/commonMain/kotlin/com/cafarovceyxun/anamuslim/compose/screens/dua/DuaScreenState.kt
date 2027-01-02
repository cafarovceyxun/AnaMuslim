package com.cafarovceyxun.anamuslim.compose.screens.dua

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Dua ekranında qalınan yer — **ekrandan kənarda**: qaynağı oxucuda açanda ana ekran (və onun üstündəki dua pəncərəsi)
 * kompozisiyadan çıxır, qayıdan istifadəçi isə eyni duanı görməlidir (`HomeGuidesViewModel`).
 */
@Stable
class DuaScreenState {
    internal var openedCategorySlug by mutableStateOf<String?>(null)
    internal var openedSubcategorySlug by mutableStateOf<String?>(null)

    /** `true` → başlığın **birbaşa** altındakı dualar açılıb (alt başlıqsızlar). */
    internal var openedDirect by mutableStateOf(false)

    /** Siyahıda açıq duran kartlar (başlıq slug-ları). */
    internal var expandedCategories by mutableStateOf(emptySet<String>())
    internal val listState = LazyListState()

    /** Vərəqləyicidə baxılan dua — siyahıda olanda `null`. State deyil: yalnız vərəqləyici yenidən qurulanda oxunur. */
    internal var pageIndex: Int? = null
}

/** Əsma ekranında qalınan yer — [DuaScreenState] ilə eyni səbəbdən kənardadır. */
@Stable
class AsmaScreenState {
    internal var openedNo by mutableStateOf<Int?>(null)
    internal val listState = LazyListState()

    /** Detalda vərəqlənib çatılan ad. State deyil: yalnız detal yenidən qurulanda oxunur. */
    internal var currentNo: Int? = null
}
