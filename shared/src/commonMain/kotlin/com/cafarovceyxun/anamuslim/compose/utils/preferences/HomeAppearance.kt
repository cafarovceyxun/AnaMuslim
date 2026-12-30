package com.cafarovceyxun.anamuslim.compose.utils.preferences

/**
 * Ana ekranın görünüş seçimləri.
 *
 * Hər seçimin [key]-i **saxlanılan** addır və dəyişmir ([HomeSection.key] ilə eyni qayda): enum
 * sabitini adlandırmaq istifadəçinin seçimini sıfırlamamalıdır.
 */
sealed interface HomeStyle {
    val key: String
}

/** Səhifənin rəng dəsti. [NEUTRAL] və [WHITE] tətbiqin öz mövzu rəngini işlədir. */
enum class HomeColors(override val key: String) : HomeStyle {
    NEUTRAL("neutral"),
    WHITE("white"),
    SKY("sky"),
    PAPER("paper"),
    EMERALD("emerald"),
    TILE("tile"),
}

/** Bölmələr kartda durur, yoxsa birbaşa səhifənin üstündə, nazik xətlərlə. */
enum class HomeSurface(override val key: String) : HomeStyle {
    CARDS("cards"),
    FLAT("flat"),
}

enum class HomeCorners(override val key: String) : HomeStyle {
    SHARP("sharp"),
    SOFT("soft"),
    ROUND("round"),
}

enum class HomeStoriesStyle(override val key: String) : HomeStyle {
    CIRCLE("circle"),
    SQUARE("square"),
    /** Dairənin üstündə qrupun adı da yazılır. */
    TITLED("titled"),
}

enum class HomePrayerStyle(override val key: String) : HomeStyle {
    // Həcmli səhnələr seçim siyahısında standartdan dərhal sonra gəlir.
    SUNDIAL("sundial"),
    MOSQUE("mosque"),
    GLOBE("globe"),
    COLUMNS("columns"),
    BANDS("bands"),
    TIMELINE("timeline"),
    SENTENCE("sentence"),
    TILES("tiles"),
    CARD("card"),
    RING("ring"),
    BAR("bar");

    /** Hündürlüyü [HomeAppearance.prayerSize] ilə dəyişir; qalanlarının ölçüsü mətnindən gəlir. */
    val resizable: Boolean
        get() = when (this) {
            SUNDIAL, MOSQUE, GLOBE, COLUMNS, CARD, RING -> true
            BANDS, TIMELINE, SENTENCE, TILES, BAR -> false
        }
}

enum class HomeVerseStyle(override val key: String) : HomeStyle {
    OPEN("open"),
    FRAME("frame"),
    SENTENCE("sentence"),
    ARABIC("arabic"),
    BRAND("brand"),
    CARD("card"),
    BAR("bar"),
}

enum class HomeGuidesStyle(override val key: String) : HomeStyle {
    STRIP("strip"),
    MEDALLIONS("medallions"),
    LIST("list"),
    TILES("tiles"),
    SHORTCUTS("shortcuts"),
    GRID("grid"),
    CARDS("cards"),
}

/** Qəməri təqvim: bu günün həftəsi, yoxsa bütün ay. */
enum class HomeLunarStyle(override val key: String) : HomeStyle {
    WEEK("week"),
    MONTH("month"),
}

enum class HomeReadingStyle(override val key: String) : HomeStyle {
    LEDGER("ledger"),
    SPLIT("split"),
    SENTENCE("sentence"),
    TILES("tiles"),
    LIST("list"),
    CAROUSEL("carousel"),
    HERO("hero"),
}

/** «Yadda saxlananlar» və «Təkliflər»: tək sətir, yoxsa içindəkilərdən bir neçəsi. */
enum class HomeListStyle(override val key: String) : HomeStyle {
    LINK("link"),
    PREVIEW("preview"),
}

/** Ana ekranın tam görünüşü. Default dəyərlər standart görünüşdür ([HomePreset.PANEL]). */
data class HomeAppearance(
    val colors: HomeColors = HomeColors.NEUTRAL,
    val surface: HomeSurface = HomeSurface.CARDS,
    val corners: HomeCorners = HomeCorners.SOFT,
    val stories: HomeStoriesStyle = HomeStoriesStyle.CIRCLE,
    val prayer: HomePrayerStyle = HomePrayerStyle.CARD,
    val lunar: HomeLunarStyle = HomeLunarStyle.WEEK,
    val verse: HomeVerseStyle = HomeVerseStyle.CARD,
    val guides: HomeGuidesStyle = HomeGuidesStyle.SHORTCUTS,
    val reading: HomeReadingStyle = HomeReadingStyle.LIST,
    val bookmarks: HomeListStyle = HomeListStyle.LINK,
    val suggestions: HomeListStyle = HomeListStyle.LINK,
    /** Namaz kartının hündürlüyü: 0 — ən alçaq, 100 — ən uca (geri sayım dairəsinin tam ölçüsü). */
    val prayerSize: Int = PRAYER_SIZE_MAX,
) {
    /**
     * Bir sətirdə `ad=dəyər;…`. Hər seçim üçün ayrıca açar saxlamırıq: hazır görünüş seçiləndə
     * onlarla açar ardıcıl yazılardı və ekran aradakı yarımçıq vəziyyətləri göstərərdi.
     */
    internal fun serialize(): String = listOf(
        "colors" to colors,
        "surface" to surface,
        "corners" to corners,
        "stories" to stories,
        "prayer" to prayer,
        "lunar" to lunar,
        "verse" to verse,
        "guides" to guides,
        "reading" to reading,
        "bookmarks" to bookmarks,
        "suggestions" to suggestions,
    ).joinToString(";") { (name, style) -> "$name=${style.key}" } + ";$PRAYER_SIZE_KEY=$prayerSize"

    companion object {
        const val PRAYER_SIZE_MAX = 100
        private const val PRAYER_SIZE_KEY = "prayer_size"

        /** Tanınmayan və ya çatışmayan dəyər default-a düşür — zədəli sətir ekranı boş qoymur. */
        internal fun parse(raw: String): HomeAppearance {
            val values = raw.split(";").mapNotNull { token ->
                val name = token.substringBefore('=', missingDelimiterValue = "").trim()
                if (name.isEmpty()) null else name to token.substringAfter('=').trim()
            }.toMap()

            val default = HomeAppearance()

            return HomeAppearance(
                colors = values.style("colors", HomeColors.entries, default.colors),
                surface = values.style("surface", HomeSurface.entries, default.surface),
                corners = values.style("corners", HomeCorners.entries, default.corners),
                stories = values.style("stories", HomeStoriesStyle.entries, default.stories),
                prayer = values.style("prayer", HomePrayerStyle.entries, default.prayer),
                lunar = values.style("lunar", HomeLunarStyle.entries, default.lunar),
                verse = values.style("verse", HomeVerseStyle.entries, default.verse),
                guides = values.style("guides", HomeGuidesStyle.entries, default.guides),
                reading = values.style("reading", HomeReadingStyle.entries, default.reading),
                bookmarks = values.style("bookmarks", HomeListStyle.entries, default.bookmarks),
                suggestions = values.style("suggestions", HomeListStyle.entries, default.suggestions),
                prayerSize = values[PRAYER_SIZE_KEY]?.toIntOrNull()?.coerceIn(0, PRAYER_SIZE_MAX)
                    ?: default.prayerSize,
            )
        }

        private fun <T : HomeStyle> Map<String, String>.style(
            name: String,
            options: List<T>,
            default: T,
        ): T = options.firstOrNull { it.key == this[name] } ?: default
    }
}

internal fun HomeAppearance.styleOf(section: HomeSection): HomeStyle = when (section) {
    HomeSection.STORIES -> stories
    HomeSection.PRAYER -> prayer
    HomeSection.LUNAR -> lunar
    HomeSection.DUA -> guides
    HomeSection.VERSE -> verse
    HomeSection.READ_HISTORY, HomeSection.HADITH_READ_HISTORY -> reading
    HomeSection.BOOKMARKS -> bookmarks
    HomeSection.SUGGESTIONS -> suggestions
}

/**
 * Bölmənin seçilə bilən görünüşləri — hər biri [HomeAppearance]-in tam nüsxəsi kimi. Standart
 * görünüş birincidir, qalanların sırası enum-dakı kimidir.
 */
internal fun HomeAppearance.optionsFor(section: HomeSection): List<HomeAppearance> {
    val standard = HomePreset.DEFAULT.appearance.styleOf(section)
    val options = when (section) {
        HomeSection.STORIES -> HomeStoriesStyle.entries.map { copy(stories = it) }
        HomeSection.PRAYER -> HomePrayerStyle.entries.map { copy(prayer = it) }
        HomeSection.LUNAR -> HomeLunarStyle.entries.map { copy(lunar = it) }
        HomeSection.DUA -> HomeGuidesStyle.entries.map { copy(guides = it) }
        HomeSection.VERSE -> HomeVerseStyle.entries.map { copy(verse = it) }
        HomeSection.READ_HISTORY, HomeSection.HADITH_READ_HISTORY ->
            HomeReadingStyle.entries.map { copy(reading = it) }

        HomeSection.BOOKMARKS -> HomeListStyle.entries.map { copy(bookmarks = it) }
        HomeSection.SUGGESTIONS -> HomeListStyle.entries.map { copy(suggestions = it) }
    }
    return options.sortedByDescending { it.styleOf(section) == standard }
}

/**
 * Yeddi hazır görünüş — bütün bölmələrin görünüşü və sırası birlikdə. Standart birincidir,
 * [PANEL]. Rənglər hamısında tətbiqin mövzusundandır; başqa rəng dəsti ayrıca seçilir. Hazır görünüşdən sonra istənilən bölmə ayrıca dəyişilə bilər.
 */
enum class HomePreset(
    val appearance: HomeAppearance,
    /** [HomeSection.STORIES]-dən sonrakı sıra; hekayə zolağı həmişə birincidir. */
    private val order: List<HomeSection>,
    private val showsVerse: Boolean,
) {
    PANEL(
        HomeAppearance(),
        order = listOf(HomeSection.PRAYER, HomeSection.DUA),
        showsVerse = false,
    ),
    SKY(
        HomeAppearance(
            surface = HomeSurface.FLAT,
            prayer = HomePrayerStyle.BANDS,
            verse = HomeVerseStyle.OPEN,
            guides = HomeGuidesStyle.STRIP,
            reading = HomeReadingStyle.LEDGER,
        ),
        order = listOf(HomeSection.PRAYER, HomeSection.VERSE, HomeSection.DUA),
        showsVerse = true,
    ),
    MUSHAF(
        HomeAppearance(
            surface = HomeSurface.FLAT,
            prayer = HomePrayerStyle.TIMELINE,
            verse = HomeVerseStyle.FRAME,
            guides = HomeGuidesStyle.MEDALLIONS,
            reading = HomeReadingStyle.LIST,
        ),
        order = listOf(
            HomeSection.VERSE,
            HomeSection.PRAYER,
            HomeSection.READ_HISTORY,
            HomeSection.HADITH_READ_HISTORY,
            HomeSection.DUA,
        ),
        showsVerse = true,
    ),
    SENTENCE(
        HomeAppearance(
            surface = HomeSurface.FLAT,
            prayer = HomePrayerStyle.SENTENCE,
            verse = HomeVerseStyle.SENTENCE,
            guides = HomeGuidesStyle.STRIP,
            reading = HomeReadingStyle.SENTENCE,
        ),
        order = listOf(
            HomeSection.PRAYER,
            HomeSection.READ_HISTORY,
            HomeSection.HADITH_READ_HISTORY,
            HomeSection.VERSE,
            HomeSection.DUA,
        ),
        showsVerse = true,
    ),
    TILE(
        HomeAppearance(
            surface = HomeSurface.FLAT,
            corners = HomeCorners.SHARP,
            stories = HomeStoriesStyle.SQUARE,
            prayer = HomePrayerStyle.TILES,
            verse = HomeVerseStyle.OPEN,
            guides = HomeGuidesStyle.TILES,
            reading = HomeReadingStyle.TILES,
        ),
        order = listOf(HomeSection.PRAYER, HomeSection.DUA, HomeSection.VERSE),
        showsVerse = true,
    ),
    PLAIN(
        HomeAppearance(
            surface = HomeSurface.FLAT,
            prayer = HomePrayerStyle.RING,
            verse = HomeVerseStyle.OPEN,
            guides = HomeGuidesStyle.GRID,
        ),
        order = listOf(HomeSection.PRAYER, HomeSection.DUA),
        showsVerse = false,
    ),
    READING(
        HomeAppearance(
            prayer = HomePrayerStyle.BAR,
            verse = HomeVerseStyle.BRAND,
            guides = HomeGuidesStyle.CARDS,
            reading = HomeReadingStyle.HERO,
        ),
        order = listOf(
            HomeSection.PRAYER,
            HomeSection.READ_HISTORY,
            HomeSection.HADITH_READ_HISTORY,
            HomeSection.DUA,
        ),
        showsVerse = false,
    );

    /**
     * Bu görünüşün düzəni. İstifadəçinin əvvəl gizlətdiyi bölmə gizli qalır — görünüş dəyişmək
     * «bunu görmək istəmirəm» seçimini geri qaytarmamalıdır. Günün ayəsi istisnadır: onun
     * səhifədə olub-olmaması görünüşün özünə aiddir.
     */
    internal fun layoutFrom(current: List<HomeSectionState>): List<HomeSectionState> {
        val hidden = current.filterNot { it.visible }.map { it.section }.toSet()
        // Qəməri təqvim hər görünüşdə namazın dərhal altındadır.
        val withLunar = order.flatMap {
            if (it == HomeSection.PRAYER) listOf(it, HomeSection.LUNAR) else listOf(it)
        }
        val sections = (listOf(HomeSection.STORIES) + withLunar + HomeSection.entries).distinct()

        return sections.map { section ->
            HomeSectionState(
                section = section,
                visible = if (section == HomeSection.VERSE) showsVerse else section !in hidden,
            )
        }
    }

    companion object {
        val DEFAULT = PANEL

        /**
         * [appearance]-ə uyğun gələn hazır görünüş; istifadəçi nəsə dəyişibsə null. Kartın ölçüsü
         * görünüşün hissəsi sayılmır.
         */
        fun matching(appearance: HomeAppearance): HomePreset? =
            entries.firstOrNull { it.appearance == appearance.copy(prayerSize = it.appearance.prayerSize) }
    }
}
