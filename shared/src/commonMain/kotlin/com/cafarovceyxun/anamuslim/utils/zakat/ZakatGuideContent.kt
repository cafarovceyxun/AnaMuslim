package com.cafarovceyxun.anamuslim.utils.zakat

/** Qısa izah və onun söykəndiyi mövzular. İzah mənim sözümdür, dəlil hədisin özüdür. */
data class ZakatRule(val title: String, val text: String, val topics: List<ZakatTopic> = emptyList())

/** Ayədəki səkkiz yerdən biri (Bəraə 60) — sıra ayənin sırasıdır. */
data class ZakatRecipient(val title: String, val titleAr: String, val text: String, val topic: ZakatTopic? = null)

/** Sürü cədvəlinin sətri: [from]–[to] başdan nə verilir. [to] boşdursa yuxarı hədd yoxdur. */
data class HerdBracket(val from: Int, val to: Int?, val due: String) {
    operator fun contains(count: Int): Boolean = count >= from && (to == null || count <= to)
}

/**
 * Zəkat bələdçisinin mətnləri.
 *
 * Mənbə: Muheymin 2-ci cild → «Zəkat kitabı» (`c2ze1`, № 596–674), Səbilur-Rəşad → «Zəkat kitabı» (`sr1b06`,
 * № 642–708) və Quran. Mötərizədəki № Muheymin nömrəsidir, Səbilur-Rəşad ayrıca yazılır.
 *
 * Kitabda olmayan hökm yazılmır: belə mövzular [gaps]-dadır və hesablayıcının orada nə etdiyi açıq deyilir.
 * Üç yerdə seçim istifadəçinindir (2026-12-30): qızıl gümüşün həddinə qatılır, dirhəm 2,975 q götürülür,
 * ticarət malı qeydlə hesaba düşür.
 *
 * Məzmun hədis kimi **həmişə azərbaycancadır** (bax `HajjGuideContent`).
 */
object ZakatGuideContent {

    const val SOURCE_NOTE = "Nömrələr Muheymin kitabınındır. Qısa izahlar qaralamadır, əsas hədisin özüdür."

    // --- Kök səhifə -----------------------------------------------------------------------------

    const val MONEY_LINE = "Həddə çatan malın qırxda biri"
    const val CROPS_LINE = "Beş vəsqdən onda bir, suvarılandan iyirmidə bir"
    const val SHEEP_LINE = "Qırx başdan bir qoyun"
    const val CAMELS_LINE = "Beş başdan bir qoyun, iyirmi beşdən dəvə"
    const val TREASURE_LINE = "Yerdən tapılanın beşdə biri"
    const val FITR_LINE = "Hər müsəlman üçün bir saa, bayram namazından əvvəl"

    const val DUTY_LINE = "Kimə fərzdir, verməyəni nə gözləyir"
    const val RECIPIENTS_LINE = "Ayədəki səkkiz yer və qohumlar"
    const val GIVING_LINE = "Halaldan, yaxşısından, gecikdirmədən"
    const val GAPS_LINE = "Qızılın həddi, bir il şərti, inək"

    // --- Pul, gümüş, qızıl ----------------------------------------------------------------------

    const val GOODS_NOTE = "Ayrıca hədis yoxdur, dəlil Bəqərə 267"

    val moneyRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Hədd 200 dirhəm gümüşdür",
            "Beş uqiyyədən az gümüşdə zəkat yoxdur (№ 640). Bir uqiyyə qırx dirhəmdir (№ 642), beşi 200 dirhəm " +
                "edir. Bir dirhəm 2,975 q götürülüb, hədd 595 q xalis gümüşdür. Kitabın qeydində dirhəm təxminən " +
                "2 q yazılıb, bu ölçü ilə hədd 400 q olardı.",
            listOf(ZakatTopic.SILVER_NISAB, ZakatTopic.UQIYYAH),
        ),
        ZakatRule(
            "Qırxda biri verilir",
            "Cəm həddə çatanda onun qırxda biri zəkatdır (№ 644). Kitab bunu gümüşdən kəsilən pula da aid edir, " +
                "bugünkü pul ona görə gümüşün qiyməti ilə ölçülür.",
            listOf(ZakatTopic.SILVER_RATE),
        ),
        ZakatRule(
            "Qızıl",
            "Qızılın ayrıca həddi bu kitablarda yoxdur. Ona görə qızıl dəyəri ilə pula və gümüşə qatılır, cəm " +
                "gümüşün həddi ilə tutuşdurulur. Yalnız xalis metal sayılır: 585 əyarlı 10 q zinətdə 5,85 q qızıl var.",
            listOf(ZakatTopic.GOLD),
        ),
        ZakatRule(
            "Ticarət malı",
            "Satış üçün alınan mal haqqında ayrıca hədis yoxdur, dəlil «qazandığınız şeylərdən» ayəsidir. " +
                "Hesaba qatmaq istəmirsinizsə, sətri boş saxlayın.",
            listOf(ZakatTopic.TRADE),
        ),
    )

    // --- Əkin və meyvə --------------------------------------------------------------------------

    val cropsRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Hədd beş vəsqdir",
            "Bundan az məhsulda zəkat yoxdur (№ 640). Bir vəsq 60 saadır. Kitab bir saanı təxminən 2,4 kq buğda " +
                "sayır, beş vəsqi 720 kq yazır (№ 2221-in qeydi). Saa həcm ölçüsüdür, başqa məhsulun çəkisi bir az " +
                "fərqli ola bilər.",
            listOf(ZakatTopic.CROPS_NISAB),
        ),
        ZakatRule(
            "Onda bir və ya iyirmidə bir",
            "Yağış, çay, bulaq suyu ilə və ya öz kökü ilə sulanandan onda bir, suvarılandan iyirmidə bir verilir " +
                "(№ 643).",
            listOf(ZakatTopic.CROPS_RATE),
        ),
        ZakatRule(
            "Yığım günü verilir",
            "Məhsulun haqqı yığıldığı gün çıxarılır (Ən'am 141).",
            listOf(ZakatTopic.CROPS_HARVEST),
        ),
    )

    // --- Qoyun və keçi, dəvə --------------------------------------------------------------------

    val sheepTable: List<HerdBracket> = listOf(
        HerdBracket(1, 39, "zəkat yoxdur"),
        HerdBracket(40, 120, "1 qoyun"),
        HerdBracket(121, 200, "2 qoyun"),
        HerdBracket(201, 300, "3 qoyun"),
        HerdBracket(301, null, "hər yüz başa 1 qoyun"),
    )

    val camelTable: List<HerdBracket> = listOf(
        HerdBracket(1, 4, "zəkat yoxdur"),
        HerdBracket(5, 9, "1 qoyun"),
        HerdBracket(10, 14, "2 qoyun"),
        HerdBracket(15, 19, "3 qoyun"),
        HerdBracket(20, 24, "4 qoyun"),
        HerdBracket(25, 35, "1 bint məxad"),
        HerdBracket(36, 45, "1 bint ləbun"),
        HerdBracket(46, 60, "1 hiqqə"),
        HerdBracket(61, 75, "1 cəzəə"),
        HerdBracket(76, 90, "2 bint ləbun"),
        HerdBracket(91, 120, "2 hiqqə"),
        HerdBracket(121, null, "hər 40 başa 1 bint ləbun, hər 50 başa 1 hiqqə"),
    )

    fun camelName(age: CamelAge): String = when (age) {
        CamelAge.BINT_MAKHAD -> "bint məxad"
        CamelAge.BINT_LABUN -> "bint ləbun"
        CamelAge.HIQQAH -> "hiqqə"
        CamelAge.JADHAAH -> "cəzəə"
    }

    /** «2 bint ləbun və 1 hiqqə»; bir neçə yol varsa aralarında «və ya». */
    fun camelDue(zakat: CamelZakat): String =
        if (zakat.sheep > 0) {
            "${zakat.sheep} qoyun"
        } else {
            zakat.options.joinToString(" və ya ") { option ->
                option.entries.joinToString(" və ") { (age, count) -> "$count ${camelName(age)}" }
            }
        }

    private val animalQuality = ZakatRule(
        "Hansı heyvan verilir",
        "Qoca, qüsurlu heyvan və təkə verilmir, sahibi özü istəsə olar (№ 647). Zəkat yığan da malın ən yaxşısını " +
            "seçib götürmür (№ 649).",
        listOf(ZakatTopic.ANIMAL_QUALITY),
    )

    private val herd = ZakatRule(
        "Sürünü bölmək və birləşdirmək",
        "Zəkat qorxusu ilə ayrı sürülər birləşdirilmir, bir sürü də bölünmür (№ 645). Ortaq sürüdə şəriklər öz " +
            "aralarında bərabər hesablaşır (№ 646).",
        listOf(ZakatTopic.HERD),
    )

    val sheepRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Otlaqda otarılan sürü",
            "Hədis otlaqda otarılan sürüdən danışır (№ 644). Ərəbcə «ğanəm» sözü qoyunu da, keçini də bildirir: " +
                "№ 647-də təkənin, № 648-də çəpişin adı çəkilir.",
            listOf(ZakatTopic.SHEEP),
        ),
        animalQuality,
        herd,
        ZakatRule(
            "At üçün zəkat yoxdur",
            "Müsəlmana atına və köləsinə görə zəkat yoxdur (№ 638).",
            listOf(ZakatTopic.EXEMPT),
        ),
    )

    val camelRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Yaşlarına görə adları",
            "Bint məxad iki yaşına, bint ləbun üç yaşına girmiş dişi dəvədir. Hiqqə üç yaşındadır və cütləşmə vaxtı " +
                "çatıb, cəzəə dörd yaşındadır. Bint məxad yoxdursa, üç yaşına girmiş erkək dəvə verilir (№ 644).",
            listOf(ZakatTopic.CAMELS),
        ),
        ZakatRule(
            "Lazım olan yaşda dəvə yoxdursa",
            "Bir yaş kiçiyini verən üstünə iki qoyun və ya 20 dirhəm qoyur. Bir yaş böyüyünü verənə isə zəkat yığan " +
                "eyni fərqi qaytarır (№ 644).",
            listOf(ZakatTopic.CAMEL_AGES),
        ),
        animalQuality,
        herd,
    )

    // --- Tapılan xəzinə, fitrə ------------------------------------------------------------------

    val treasureRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Beşdə biri verilir",
            "Rikaz yerdən tapılan xəzinə və dəfinədir (№ 650). Hədisdə hədd göstərilmir.",
            listOf(ZakatTopic.RIKAZ),
        ),
    )

    val fitrRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Kimə fərzdir",
            "Hər müsəlmana: böyüyə və kiçiyə, kişiyə və qadına, azada və qula (№ 673).",
            listOf(ZakatTopic.FITR_FARD),
        ),
        ZakatRule(
            "Nə verilir",
            "Adam başına bir saa yemək, arpa, xurma, quru pendir və ya kişmiş (№ 672). Kitab bir saanı təxminən " +
                "2,4 kq buğda sayır.",
            listOf(ZakatTopic.FITR_AMOUNT),
        ),
        ZakatRule(
            "Yarım saa buğda",
            "Muaviyə iki mudd buğdanı bir saa xurmaya bərabər saydı, insanlar da bunu götürdü. Əbu Səid isə " +
                "Rəsulullahın vaxtında verdiyi kimi verməyə davam etdi.",
            listOf(ZakatTopic.FITR_WHEAT),
        ),
        ZakatRule(
            "Nə vaxt verilir",
            "İnsanlar bayram namazına çıxmazdan əvvəl (№ 674). Bir-iki gün qabaq verənlər olurdu (Səbilur-Rəşad " +
                "№ 707), İbn Ömər iki-üç gün qabaq göndərərdi (№ 674).",
            listOf(ZakatTopic.FITR_TIME),
        ),
    )

    // --- Zəkat fərzdir --------------------------------------------------------------------------

    val dutyRules: List<ZakatRule> = listOf(
        ZakatRule(
            "İslamın beş əsasından biridir",
            "Zəkat malda fərz edilib: zənginlərdən alınır, fəqirlərə verilir (№ 596, 598).",
            listOf(ZakatTopic.FARD),
        ),
        ZakatRule(
            "Təmizləyir və artırır",
            "Zəkat sahibini təmizləyir (Bəraə 103). Allahın Üzünü diləyərək verilən zəkat qat-qat artır (Rum 39).",
            listOf(ZakatTopic.PURIFY),
        ),
        ZakatRule(
            "Zəkatdan boyun qaçıran",
            "Rəsulullahın vəfatından sonra zəkatı namazdan ayıranlarla Əbu Bəkr döyüşəcəyini dedi (№ 597).",
            listOf(ZakatTopic.REFUSE),
        ),
        ZakatRule(
            "Zəkatı verilməyən mal",
            "Qiyamət günü həmin mal sahibinin əzabına çevrilir.",
            listOf(ZakatTopic.WARNING),
        ),
    )

    // --- Kimə verilir ---------------------------------------------------------------------------

    val recipients: List<ZakatRecipient> = listOf(
        ZakatRecipient(
            "Fəqirlər", "الْفُقَرَاء",
            "İstəməyə utandığı üçün zəngin sanılanlar da onlardandır (Bəqərə 273).", ZakatTopic.POOR,
        ),
        ZakatRecipient(
            "Miskinlər", "الْمَسَاكِين",
            "Özünə bəs edəcək bir şey tapmayan, halı bilinməyən və insanlardan istəməyən kimsə (№ 631).",
            ZakatTopic.MISKIN,
        ),
        ZakatRecipient(
            "Zəkat məmurları", "الْعَامِلِينَ عَلَيْهَا",
            "Zəkatı yığanlar. Onları razı salmaq əmr olunub (№ 629), özləri isə bu işdə hədiyyə götürmür (№ 1646).",
            ZakatTopic.COLLECTOR,
        ),
        ZakatRecipient(
            "Qəlbi isindirilənlər", "الْمُؤَلَّفَةِ قُلُوبُهُمْ",
            "Rəsulullah İslama isinsin deyə zəkat qoyunlarından verirdi (№ 670).", ZakatTopic.HEARTS,
        ),
        ZakatRecipient("Kölə azad etmək", "الرِّقَاب", "Ayədə adı çəkilir."),
        ZakatRecipient(
            "Borclular", "الْغَارِمِين",
            "Başqasının borcunu öz üzərinə götürən Qabisaya Rəsulullah zəkat gələndə ondan veriləcəyini dedi " +
                "(Səbilur-Rəşad № 679).",
            ZakatTopic.DEBTOR,
        ),
        ZakatRecipient(
            "Allah yolunda", "فِي سَبِيلِ اللَّه",
            "Xalid zirehlərini və minik heyvanlarını Allah yoluna vəqf etmişdi (№ 616).", ZakatTopic.CAUSE,
        ),
        ZakatRecipient("Yolda qalanlar", "ابْنِ السَّبِيل", "Ayədə adı çəkilir."),
    )

    val recipientRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Yaxın qohumlar",
            "Qohuma verilən sədəqənin iki savabı var (Səbilur-Rəşad № 659). İbn Məs'udun arvadı sədəqə vermək " +
                "istəyəndə Rəsulullah dedi ki, ona ən layiq olan əri və övladıdır (Səbilur-Rəşad № 658).",
            listOf(ZakatTopic.RELATIVES),
        ),
        ZakatRule(
            "Peyğəmbər ailəsinə verilmir",
            "Sədəqə Muhəmməd sallallahu aleyhi və səlləmə və ailəsinə halal deyil (№ 1211).",
            listOf(ZakatTopic.AHL_BAYT),
        ),
        ZakatRule(
            "Bilmədən başqasına verilən",
            "Bir nəfər sədəqəsinin oğruya, zinakara və varlıya düşdüyünü sonra bildi. Ona deyildi ki, bəlkə bu, " +
                "onları düzəldər (№ 615).",
            listOf(ZakatTopic.MISTAKEN),
        ),
    )

    // --- Necə verilir ---------------------------------------------------------------------------

    val givingRules: List<ZakatRule> = listOf(
        ZakatRule(
            "Halal maldan",
            "Oğurlanmış maldan sədəqə qəbul olunmur, halaldan veriləni isə Allah böyüdür (Səbilur-Rəşad № 76, 642).",
            listOf(ZakatTopic.HALAL),
        ),
        ZakatRule(
            "Yaxşısından",
            "Özünüzə verilsəydi könülsüz götürəcəyiniz şeyi verməyin (Bəqərə 267).",
            listOf(ZakatTopic.BEST),
        ),
        ZakatRule(
            "Gizli və ya açıq",
            "Açıq vermək gözəldir, fəqirə gizli vermək daha xeyirlidir (Bəqərə 271).",
            listOf(ZakatTopic.SECRET),
        ),
        ZakatRule(
            "Başa qaxmadan",
            "Verdiyinizi üzə vurmayın, minnət qoymayın (Bəqərə 262).",
            listOf(ZakatTopic.REMINDER),
        ),
        ZakatRule(
            "Gecikdirmədən",
            "Rəsulullah evində qalan sədəqə qızılının gecələməsini istəmədi və onu payladı (Səbilur-Rəşad № 2514).",
            listOf(ZakatTopic.HURRY),
        ),
        ZakatRule(
            "Əvvəl ailə",
            "Baxmalı olduğunuz adamlardan başlayın, özünüzü möhtac qoymayın (Səbilur-Rəşad № 663).",
            listOf(ZakatTopic.FAMILY_FIRST),
        ),
        ZakatRule(
            "Geri qayıtmadan",
            "Verilən sədəqə geri götürülmür, ucuz da olsa satın alınmır (Səbilur-Rəşad № 701).",
            listOf(ZakatTopic.NO_RETURN),
        ),
        ZakatRule(
            "Zəkatı alan dua edir",
            "Zəkat gətirənlərə Rəsulullah belə dua edərdi (Səbilur-Rəşad № 676).",
            listOf(ZakatTopic.DUA),
        ),
    )

    // --- Bunlara dəlil tapmadıq -----------------------------------------------------------------

    const val GAPS_INTRO = "Muheymin və Səbilur-Rəşad cildlərində aşağıdakılar üçün hədis tapılmadı. Bələdçi bunlar " +
        "haqqında hökm yazmır, yalnız hesablayıcının nə etdiyini deyir."

    const val FITR_GAP = "Fitrənin pulla verilməsi haqqında bu kitablarda hədis tapılmadı."

    val gaps: List<ZakatRule> = listOf(
        ZakatRule(
            "Qızılın ayrıca həddi",
            "Geniş yayılmış 20 dinar (85 q) həddi bu kitablarda yoxdur. Hesablayıcı qızılı dəyəri ilə gümüşün həddinə " +
                "qatır.",
        ),
        ZakatRule(
            "Bir il şərti",
            "Malın üstündən bir il keçməsi haqqında hədis tapılmadı. Hesablayıcı bu gün əldə olan malı sayır.",
        ),
        ZakatRule(
            "İnək və camış",
            "Dəvənin və qoyunun həddi var (№ 644), inəyin həddi yoxdur. Ona görə hesablayıcıda da yoxdur.",
        ),
        ZakatRule(
            "Taxılan zinət",
            "Taxılan zinətdən zəkatın fərz olub-olmadığı ayrıca deyilmir. Rəsulullah qadınlara zinətdən də sədəqə " +
                "verməyi buyurub (Səbilur-Rəşad № 659).",
            listOf(ZakatTopic.JEWELRY),
        ),
        ZakatRule(
            "Ticarət malı",
            "Ayrıca hədis yoxdur, dəlil Bəqərə 267-dir. Hesablayıcıda sətri var, qatıb-qatmamaq sizin ixtiyarınızdadır.",
        ),
        ZakatRule(
            "Borcun çıxılması",
            "Borcun maldan çıxılması haqqında hədis tapılmadı, hesablayıcı borcu çıxmır.",
        ),
        ZakatRule(
            "Fitrənin pulla verilməsi",
            "Hədislərdə fitrə yeməkdən verilir (№ 672), pulla verilməsi haqqında hədis tapılmadı.",
        ),
    )

    /** Bütün izahlar — test hər mövzunun bir yerdə göstərildiyini yoxlayır. */
    internal val allRules: List<ZakatRule>
        get() = moneyRules + cropsRules + sheepRules + camelRules + treasureRules + fitrRules +
            dutyRules + recipientRules + givingRules + gaps
}
