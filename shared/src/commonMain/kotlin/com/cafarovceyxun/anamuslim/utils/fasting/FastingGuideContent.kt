package com.cafarovceyxun.anamuslim.utils.fasting

/** Qısa izah və onun söykəndiyi mövzular. İzah mənim sözümdür, dəlil hədisin özüdür. */
data class FastingRule(val title: String, val text: String, val topics: List<FastingTopic> = emptyList())

/**
 * Oruc bələdçisinin mətnləri.
 *
 * Mənbə: Muheymin 2-ci cild → «Oruc kitabı» (`c2or2`, № 675–775), Səbilur-Rəşad → «Oruc kitabı» (`sr1b07`,
 * № 709–810), başqa bablardakı oruc hədisləri və Quran. Mötərizədəki № Muheymin nömrəsidir, Səbilur-Rəşad
 * ayrıca yazılır.
 *
 * Kitabda olmayan hökm yazılmır: belə mövzular [gaps]-dadır. № 723-ün iki rəvayəti (yaxınlıq / «iftar etdi»)
 * istifadəçinin qərarı ilə yan-yana verilir (2026-12-30).
 *
 * Məzmun hədis kimi **həmişə azərbaycancadır** (bax `HajjGuideContent`).
 */
object FastingGuideContent {

    // --- Kök səhifə -----------------------------------------------------------------------------

    const val DUTY_LINE = "Kimə fərzdir, niyyət"
    const val MONTH_LINE = "Hilal, 29 və ya 30 gün"
    const val DAY_LINE = "Sahur, Fəcr və iftar"
    const val VALID_LINE = "Unudub yemək, cünubluq, kəffarə"
    const val EXCUSED_LINE = "Xəstə, müsafir, heyzli qadın, fidyə"
    const val MANNERS_LINE = "Dil, davranış, qonaqlıq, visal"
    const val VIRTUE_LINE = "Mükafatı və Rəyyan qapısı"
    const val LAST_TEN_LINE = "Etikaf və gecə namazı"
    const val DAYS_LINE = "Tutulmayan və könüllü tutulan günlər"
    const val GAPS_LINE = "İftar duası, qusmaq, Şəvvalın altı günü"

    // --- Günün hökmü ----------------------------------------------------------------------------

    fun rulingTitle(ruling: FastingRuling): String = when (ruling) {
        FastingRuling.EID_FITR -> "Ramazan bayramıdır, oruc tutulmur"
        FastingRuling.EID_ADHA -> "Qurban bayramıdır, oruc tutulmur"
        FastingRuling.TASHRIQ -> "Təşriq günüdür, oruc tutulmur"
        FastingRuling.RAMADAN -> "Ramazan orucu fərzdir"
        FastingRuling.BEFORE_RAMADAN -> "Ramazan orucu qabaqlanmır"
        FastingRuling.ASHURA -> "Aşura günüdür, oruc könüllüdür"
        FastingRuling.ASHURA_NINTH -> "Məhərrəmin doqquzuncu günüdür"
        FastingRuling.ARAFAH -> "Arəfə günüdür"
        FastingRuling.FRIDAY -> "Təkcə Cümə tutulmur"
        FastingRuling.SHABAN -> "Şaban ayıdır, oruc könüllüdür"
        FastingRuling.OPEN -> "Könüllü oruc tutmaq olar"
    }

    fun rulingText(ruling: FastingRuling): String = when (ruling) {
        FastingRuling.EID_FITR, FastingRuling.EID_ADHA -> "Rəsulullah hər iki bayram günü orucu qadağan edib (№ 755)."
        FastingRuling.TASHRIQ -> "Bu günlər yemək və içmək günləridir (№ 914)."
        FastingRuling.RAMADAN -> "Xəstə və müsafir tutmadığı günləri sonra tutur (Bəqərə 185)."
        FastingRuling.BEFORE_RAMADAN ->
            "Ramazana bir və ya iki gün qalmış yalnız adəti üzrə oruc tutan tutur (№ 688)."
        FastingRuling.ASHURA -> "İstəyən tutur, istəməyən tutmur (№ 747)."
        FastingRuling.ASHURA_NINTH -> "İbn Abbas Aşura orucu üçün bu günü oruclu qarşılamağı deyib (№ 746)."
        FastingRuling.ARAFAH -> "Rəsulullah Ərəfatda bu günü oruc tutmayıb (№ 750)."
        FastingRuling.FRIDAY -> "Yanına bir gün əvvəli və ya bir gün sonrası da əlavə edilir (№ 752)."
        FastingRuling.SHABAN -> "Rəsulullah Ramazandan sonra ən çox bu ayda oruc tutardı (№ 733)."
        FastingRuling.OPEN -> "Hər ayda üç gün bütün ili oruc tutmaq kimidir (№ 737)."
    }

    // --- Ramazan orucu fərzdir ------------------------------------------------------------------

    val dutyRules: List<FastingRule> = listOf(
        FastingRule(
            "Kimə fərzdir",
            "Oruc əvvəlki ümmətlərə fərz edildiyi kimi, iman gətirənlərə də fərz edilib (Bəqərə 183). Ramazan ayına " +
                "yetişən onu oruc tutur (Bəqərə 185). İslamın beş əsasından biridir (№ 675).",
            listOf(FastingTopic.FARD),
        ),
        FastingRule(
            "Niyyət",
            "Əməllər niyyətə görədir (№ 1). Orucun niyyətinin nə vaxt edildiyi və hansı sözlərlə deyildiyi bu " +
                "kitablarda yoxdur.",
            listOf(FastingTopic.INTENTION),
        ),
    )

    // --- Ayın başı və sonu ----------------------------------------------------------------------

    val monthRules: List<FastingRule> = listOf(
        FastingRule(
            "Hilalı görməklə",
            "Ramazan hilal görünəndə başlayır, növbəti hilal görünəndə bitir. Hilal görünməsə, ay otuz günə " +
                "tamamlanır (№ 686, 687).",
            listOf(FastingTopic.HILAL),
        ),
        FastingRule(
            "Ay 29 və ya 30 gündür",
            "Rəsulullah barmaqları ilə göstərdi ki, ay gah iyirmi doqquz, gah da otuz gün olur (№ 689, 690).",
            listOf(FastingTopic.MONTH_DAYS),
        ),
        FastingRule(
            "Başqa yerdə görünən hilal",
            "Hilal Şamda cümə gecəsi, Mədinədə şənbə gecəsi görünmüşdü. İbn Abbas Şamdakı görünüşlə kifayətlənmədi, " +
                "Rəsulullahın belə əmr etdiyini dedi (№ 691).",
            listOf(FastingTopic.SIGHTING),
        ),
        FastingRule(
            "Ramazanı qabaqlamamaq",
            "Ramazandan bir və ya iki gün əvvəl oruca başlanmır. O günlər kiminsə həmişə tutduğu oruca düşürsə, " +
                "tutur (№ 688).",
            listOf(FastingTopic.NO_EARLY),
        ),
        FastingRule(
            "Tətbiqdəki tarix",
            "Qəməri tarix namaz vaxtları ekranındakı ilə eynidir. Yaşadığınız yerdə hilal başqa gün görünübsə, gün " +
                "düzəlişini orada edin.",
        ),
    )

    // --- Günün başı və sonu ---------------------------------------------------------------------

    val dayRules: List<FastingRule> = listOf(
        FastingRule(
            "Sahur",
            "Sahur yeməyində bərəkət var (№ 692). Səhl evdə sahurunu yeyəndən sonra Sübh namazına çatmağa tələsərdi " +
                "(№ 693).",
            listOf(FastingTopic.SUHUR),
        ),
        FastingRule(
            "Oruc Fəcrdən başlayır",
            "Fəcrə qədər yeyib-içmək olar (Bəqərə 187). Ayədəki ağ sap gündüzün ağlığı, qara sap gecənin " +
                "qaranlığıdır (№ 696). Fəcr üfüqdə eninə yayılan işıqdır (№ 695). Bilal gecə ikən əzan verirdi, " +
                "yeməyi isə ibn Ummi Məktumun əzanına qədər davam etdirirdilər (№ 694).",
            listOf(FastingTopic.DAWN),
        ),
        FastingRule(
            "İftar Günəş batandadır",
            "Günəş batıb gecə gələndə oruclu iftar etmiş olur (№ 697). Səfərdə yanındakı «hələ gündüzdür» desə də, " +
                "Rəsulullah Günəş batan kimi içdi (№ 698).",
            listOf(FastingTopic.IFTAR),
        ),
        FastingRule(
            "İftarı tezləşdirmək",
            "İnsanlar iftarı tezləşdirdikcə xeyir içində olurlar (№ 699).",
            listOf(FastingTopic.IFTAR_HURRY),
        ),
        FastingRule(
            "Ramazan gecəsi",
            "Gecə yemək, içmək və zövcə ilə yaxınlıq halaldır (Bəqərə 187).",
            listOf(FastingTopic.NIGHT),
        ),
    )

    // --- Nə pozur, nə pozmur --------------------------------------------------------------------

    val validRules: List<FastingRule> = listOf(
        FastingRule(
            "Nədən çəkinilir",
            "Oruclu yeməyini, içməyini və şəhvətini Allah üçün tərk edir (№ 678).",
            listOf(FastingTopic.ABSTAIN),
        ),
        FastingRule(
            "Unudub yeyən və içən",
            "Orucunu tamamlayır. Onu Allah yedirib və içirib (№ 700).",
            listOf(FastingTopic.FORGOT),
        ),
        FastingRule(
            "Günəş batmamış iftar edən",
            "Buludlu bir gündə iftar etdilər, sonra Günəş çıxdı. Hədisi danışan Hişam qəzanı labüd saydı, başqa " +
                "rəvayətdə isə qəza edib-etmədiklərini bilmədiyini dedi (№ 701).",
            listOf(FastingTopic.CLOUDY),
        ),
        FastingRule(
            "Cünub halda sübhə çıxan",
            "Rəsulullah yaxınlıqdan cünub halda sabahlayar, sonra qüsl edib oruc tutardı (№ 702, 703).",
            listOf(FastingTopic.JUNUB),
        ),
        FastingRule(
            "Öpmək",
            "Rəsulullah oruclu ikən zövcəsini öpərdi. Aişə əlavə edib ki, O, şəhvətinə hamıdan çox hakim idi (№ 707).",
            listOf(FastingTopic.KISS),
        ),
        FastingRule(
            "Misvak",
            "Hədis hər dəstəmazdan danışır, oruclunu ayrıca çəkmir (№ 758).",
            listOf(FastingTopic.SIWAK),
        ),
        FastingRule(
            "Ramazanda gündüz yaxınlıq",
            "Kəffarəsi var: qul azad etmək, bacarmayan üçün ard-arda iki ay oruc, onu da bacarmayan üçün altmış " +
                "miskini doyurmaq. Heç birinə imkanı olmayan kişiyə Rəsulullah sədəqə üçün xurma verdi, ailəsi hamıdan " +
                "möhtac olduğu üçün onu ailəsinə yedirməyi buyurdu. Malikin rəvayətində yaxınlıq çəkilmir, «Ramazanda " +
                "iftar etdi» deyilir (№ 723).",
            listOf(FastingTopic.KAFFARAH),
        ),
    )

    // --- Orucda ədəb ----------------------------------------------------------------------------

    val mannersRules: List<FastingRule> = listOf(
        FastingRule(
            "Oruc qalxandır",
            "Oruclu çirkin iş görmür, dava salmır. Onu söyənə «mən orucluyam» deyir (№ 679).",
            listOf(FastingTopic.SHIELD),
        ),
        FastingRule(
            "Yalanı tərk etmək",
            "Yalan sözü və onunla iş görməyi tərk etməyənin ac-susuz qalmasına Allahın ehtiyacı yoxdur (№ 714).",
            listOf(FastingTopic.LYING),
        ),
        FastingRule(
            "Səxavət və Quran",
            "Rəsulullah ən çox Ramazanda səxavətli olardı. Bu ayın hər gecəsi Cibril Onunla görüşüb Quranı keçərdi " +
                "(№ 685).",
            listOf(FastingTopic.GENEROSITY),
        ),
        FastingRule(
            "Yeməyə çağırılan oruclu",
            "Dəvətə gedir, oruclu olduğunu deyir və ev sahibinə dua edir (№ 710, 711).",
            listOf(FastingTopic.INVITED),
        ),
        FastingRule(
            "Visal",
            "Visal iftar etmədən bir neçə günü birləşdirməkdir. Rəsulullah onu qadağan edib (№ 715). Bunu istəyən yalnız " +
                "sahura qədər davam edə bilər (Səbilur-Rəşad № 757).",
            listOf(FastingTopic.WISAL),
        ),
    )

    // --- Kim tutmaya bilər ----------------------------------------------------------------------

    val excusedRules: List<FastingRule> = listOf(
        FastingRule(
            "Xəstə və müsafir",
            "Buraxdığı günlərin sayı qədər başqa günlərdə tutur. Allah asanlıq istəyir (Bəqərə 185).",
            listOf(FastingTopic.SICK_TRAVEL),
        ),
        FastingRule(
            "Səfərdə seçim",
            "Müsafir istəsə tutur, istəsə tutmur (№ 725). Səhabələr bunun üçün bir-birini qınamırdı (№ 728). Rəsulullah " +
                "Məkkəyə gedəndə Kədidə qədər oruc tutdu, sonra iftar etdi (№ 727).",
            listOf(FastingTopic.TRAVEL),
        ),
        FastingRule(
            "Səfərdə oruc ağır gələndə",
            "Səfərdə insanlar oruclu bir kişinin başına toplaşıb üstünə kölgə salmışdılar. Rəsulullah onu görüb səfərdə belə " +
                "oruc tutmağın yaxşı əməl olmadığını dedi (№ 729).",
            listOf(FastingTopic.TRAVEL_HARD),
        ),
        FastingRule(
            "Heyzli qadın",
            "Heyz günlərində oruc tutmur (№ 721).",
            listOf(FastingTopic.MENSES),
        ),
        FastingRule(
            "Fidyə",
            "Əvvəl istəyən oruc tutur, istəyən fidyə verib bir miskini doyururdu. «Sizdən kim o aya şahid olsa, oruc " +
                "tutsun» ayəsi nazil olandan sonra bu seçim qalmadı (№ 720).",
            listOf(FastingTopic.FIDYA),
        ),
    )

    // --- Qəza -----------------------------------------------------------------------------------

    val qadaRules: List<FastingRule> = listOf(
        FastingRule(
            "Sayı qədər tutulur",
            "Buraxılan günlərin sayı qədər başqa günlərdə (Bəqərə 184). Aişə Ramazandan qalan orucunu növbəti Şabana " +
                "qədər tuta bilmirdi (№ 719).",
            listOf(FastingTopic.QADA),
        ),
        FastingRule(
            "Ölənin orucu",
            "Bir qadın anasının üzərində qalmış bir aylıq orucu onun əvəzinə tutmağı soruşdu. Rəsulullah bunu borca " +
                "bənzətdi, Allahın borcunun ödənməyə daha layiq olduğunu dedi. Hədis nəzir bablarındadır " +
                "(Səbilur-Rəşad № 1260).",
            listOf(FastingTopic.QADA_DEAD),
        ),
    )

    // --- Orucun fəziləti ------------------------------------------------------------------------

    val virtueRules: List<FastingRule> = listOf(
        FastingRule(
            "Ramazan girəndə",
            "Cənnətin qapıları açılır, Cəhənnəmin qapıları bağlanır, şeytanlar zəncirlənir (Səbilur-Rəşad № 709).",
            listOf(FastingTopic.GATES),
        ),
        FastingRule(
            "Günahların bağışlanması",
            "Ramazan orucunu imanla və mükafatını Allahdan umaraq tutanın keçmiş günahları bağışlanır (№ 677).",
            listOf(FastingTopic.SINS),
        ),
        FastingRule(
            "Mükafatını Allah verir",
            "Oruc Allah üçündür və əvəzini Özü verir. Oruclunun iki sevinci var: iftar edəndə və Rəbbi ilə " +
                "qarşılaşanda (№ 679).",
            listOf(FastingTopic.REWARD),
        ),
        FastingRule(
            "Rəyyan qapısı",
            "Cənnətin səkkiz qapısından birinin adı Rəyyandır, oradan yalnız oruc tutanlar girir (№ 682).",
            listOf(FastingTopic.RAYYAN),
        ),
        FastingRule(
            "Oruc kəffarədir",
            "Namaz, oruc və sədəqə insanın ailəsi, malı və qonşusu ilə bağlı fitnəsinə kəffarədir (№ 683).",
            listOf(FastingTopic.EXPIATION),
        ),
        FastingRule(
            "Evlənməyə imkanı olmayan",
            "Rəsulullah belə gənclərə oruc tutmağı tövsiyə edib, oruc şəhvəti sındırır (№ 684).",
            listOf(FastingTopic.DESIRE),
        ),
    )

    // --- Son on gün -----------------------------------------------------------------------------

    val lastTenRules: List<FastingRule> = listOf(
        FastingRule(
            "Son on gün girəndə",
            "Rəsulullah gecələri ibadətlə keçirər, ailəsini də oyadardı (№ 761).",
            listOf(FastingTopic.LAST_TEN),
        ),
        FastingRule(
            "Ramazan gecəsinin namazı",
            "Rəsulullah buna həvəsləndirər, amma qəti əmr etməzdi (Səbilur-Rəşad № 808). Özü Ramazanda da, başqa " +
                "aylarda da on bir rükətdən artıq qılmırdı (№ 554).",
            listOf(FastingTopic.NIGHT_PRAYER),
        ),
        FastingRule(
            "Qədr gecəsi",
            "Min aydan xeyirlidir (Qədr 3). Onu imanla və mükafatını Allahdan umaraq ibadətlə keçirənin keçmiş " +
                "günahları bağışlanır (№ 772).",
            listOf(FastingTopic.QADR_VIRTUE),
        ),
        FastingRule(
            "Nə vaxt axtarılır",
            "Ramazanın son on gününün tək gecələrində (Səbilur-Rəşad № 807). Gücü çatmayan heç olmasa qalan yeddi " +
                "gecəni əldən vermir (№ 771).",
            listOf(FastingTopic.QADR_WHEN),
        ),
        FastingRule(
            "İyirmi yeddinci gecə",
            "Ubey ibn Kəb and içirdi ki, Qədr gecəsi iyirmi yeddinci gecədir və səhəri Günəş şüasız doğur (№ 767). Əbu " +
                "Səidin hədisində isə Rəsulullahın yuxuda gördüyü əlamət iyirmi birinci gecə yerini tapdı (№ 768).",
            listOf(FastingTopic.QADR_27),
        ),
        FastingRule(
            "Niyə dəqiq bilinmir",
            "Rəsulullah onu xəbər verməyə çıxdı, iki nəfər mübahisə etdi və bu bilgi qaldırıldı. O dedi ki, bəlkə də " +
                "bu sizin üçün xeyirlidir (№ 769).",
            listOf(FastingTopic.QADR_HIDDEN),
        ),
        FastingRule(
            "Etikaf",
            "Rəsulullah vəfatına qədər Ramazanın son on günündə etikafa girərdi, Ondan sonra zövcələri də girdilər " +
                "(№ 759). Məsciddə etikafda olan zövcəsi ilə yaxınlıq etmir (Bəqərə 187).",
            listOf(FastingTopic.ITIKAF),
        ),
        FastingRule(
            "Etikafa nə vaxt girilir",
            "Rəsulullah Sübh namazını qılıb etikaf yerinə girərdi (№ 762).",
            listOf(FastingTopic.ITIKAF_ENTER),
        ),
        FastingRule(
            "Etikafda olan",
            "Evə yalnız insani ehtiyac üçün girərdi, saçını Aişə darayardı (№ 765). Safiyyə Onu məsciddə ziyarət etdi, " +
                "O da qalxıb onu yola saldı (Səbilur-Rəşad № 1693).",
            listOf(FastingTopic.ITIKAF_LEAVE),
        ),
        FastingRule(
            "Buraxılan etikaf",
            "Bir dəfə Ramazanda etikafı buraxdı, Şəvvalda on gün etikafda qaldı (№ 762). Başqa hədisdə növbəti il " +
                "iyirmi gecə qaldığı deyilir (Səbilur-Rəşad № 795).",
            listOf(FastingTopic.ITIKAF_MISSED),
        ),
        FastingRule(
            "Bir gecəlik etikaf",
            "Ömər Məscidul-Haramda bir gecə etikafda qalmağı nəzir etmişdi. Rəsulullah nəzirinə vəfa etməyi buyurdu " +
                "(Səbilur-Rəşad № 1255).",
            listOf(FastingTopic.ITIKAF_VOW),
        ),
    )

    // --- Hansı günlər ---------------------------------------------------------------------------

    val closedDays: List<FastingRule> = listOf(
        FastingRule(
            "Fitr və Ədha günləri",
            "Hər iki bayram günü oruc qadağandır (№ 754, 755). Nəzir edilən gün bayrama düşəndə ibn Ömər iki şeyi " +
                "yanaşı dedi: Allah nəzirə vəfanı əmr edib, Rəsulullah bu günün orucunu qadağan edib (№ 756).",
            listOf(FastingTopic.EID),
        ),
        FastingRule(
            "Təşriq günləri",
            "Ədhadan sonrakı günlərdir, Zülhiccənin 11, 12 və 13-ü. Yemək və içmək günləridir, Rəsulullah onlarda " +
                "orucu qadağan edib (№ 914, 915).",
            listOf(FastingTopic.TASHRIQ),
        ),
        FastingRule(
            "Təkcə Cümə",
            "Cümə yalnız bir gün əvvəli və ya bir gün sonrası ilə birlikdə tutulur (№ 752). Təkcə Cüməni tutan " +
                "Cüveyriyəyə Rəsulullah orucunu açmağı buyurdu (№ 753).",
            listOf(FastingTopic.FRIDAY),
        ),
        FastingRule(
            "Ramazandan bir-iki gün əvvəl",
            "Yalnız həmin günləri həmişə tutan tutur (№ 688).",
        ),
        FastingRule(
            "Qadının könüllü orucu",
            "Əri yanındadırsa, onun izni ilə tutur (№ 730). Ramazan orucu bundan istisnadır.",
            listOf(FastingTopic.WIFE),
        ),
    )

    val openDays: List<FastingRule> = listOf(
        FastingRule(
            "Hər ayda üç gün",
            "Rəsulullah bunu Əbu Hureyrəyə tövsiyə edib (№ 741). Hər yaxşı əməl on qat yazıldığı üçün bu, bütün ili " +
                "oruc tutmaq kimidir (№ 737).",
            listOf(FastingTopic.THREE_DAYS),
        ),
        FastingRule(
            "Davudun orucu",
            "Bir gün tutmaq, bir gün tutmamaq. Allaha ən sevimli oruc budur (№ 735).",
            listOf(FastingTopic.DAWUD),
        ),
        FastingRule(
            "Şaban ayı",
            "Rəsulullah Ramazandan başqa heç bir ayı tam tutmayıb, ən çox isə Şabanda oruc tutub (№ 733).",
            listOf(FastingTopic.SHABAN),
        ),
        FastingRule(
            "Aşura",
            "Rəsulullah Mədinədə bu günü oruc tutdu və tutmağı əmr etdi. Ramazan fərz olandan sonra istəyənə qaldı " +
                "(№ 743, 747). Allahın Musanı xilas etdiyi gündür (Səbilur-Rəşad № 788).",
            listOf(FastingTopic.ASHURA),
        ),
        FastingRule(
            "Məhərrəmin doqquzu",
            "Aşura orucu soruşulanda ibn Abbas Məhərrəmin doqquzuncu gününü oruclu qarşılamağı dedi (№ 746). Tətbiqin " +
                "təqvimində Aşura Məhərrəmin onudur.",
            listOf(FastingTopic.ASHURA_NINTH),
        ),
        FastingRule(
            "Zülhiccənin ilk on günü",
            "Bu günlərdəki saleh əməl Allaha başqa günlərdəkindən sevimlidir (№ 1521). Hədisdə oruc ayrıca çəkilmir, " +
                "onuncu gün isə Ədhadır.",
            listOf(FastingTopic.TEN_DAYS),
        ),
        FastingRule(
            "Arəfə günü",
            "Rəsulullah Ərəfatda oruc tutmadı, dəvəsinin üstündə süd içdi (№ 749, 750). Ərəfatda olmayanlar haqqında " +
                "ayrıca hədis bu kitablarda yoxdur.",
            listOf(FastingTopic.ARAFAH),
        ),
        FastingRule(
            "Həddi aşmamaq",
            "Hər gün oruc tutmaq istəyən Abdullah ibn Amra Rəsulullah bədəninin, gözünün, zövcəsinin və qonağının haqqını " +
                "xatırlatdı (№ 737). Əməllərdən gücünüz çatanı götürün (№ 718).",
            listOf(FastingTopic.MODERATION),
        ),
        FastingRule(
            "Davamlı əməl",
            "Rəsulullahın xüsusi günlər seçib-seçmədiyini soruşanda Aişə «xeyr» dedi, əməli davamlı idi (№ 742).",
            listOf(FastingTopic.STEADY),
        ),
        FastingRule(
            "Könüllü orucu açmaq",
            "Əbud-Dərda oruclu idi, qonağı Salman isə onsuz yeməyəcəyini dedi. O da orucunu açıb yedi. Rəsulullah " +
                "Salmanın həmin gün dediklərini təsdiqlədi (№ 713).",
            listOf(FastingTopic.GUEST),
        ),
    )

    // --- Bunlara dəlil tapmadıq -----------------------------------------------------------------

    const val GAPS_INTRO = "Muheymin və Səbilur-Rəşad cildlərində aşağıdakılar üçün hədis tapılmadı. Bələdçi bunlar " +
        "haqqında hökm yazmır."

    val gaps: List<FastingRule> = listOf(
        FastingRule(
            "Niyyətin vaxtı",
            "Oruca Fəcrdən əvvəl niyyət etmək haqqında ayrıca hədis yoxdur, ümumi niyyət hədisi var (№ 1).",
        ),
        FastingRule(
            "İftar duası və xurma ilə iftar",
            "İftarda deyilən dua və orucu nə ilə açmaq haqqında hədis tapılmadı.",
        ),
        FastingRule(
            "Qəsdən yeyib-içmək",
            "Orucu qəsdən yeməklə pozanın qəzası və kəffarəsi haqqında ayrıca hədis yoxdur. № 723-də hadisə yaxınlıqdır, " +
                "Malikin rəvayətində isə sadəcə «iftar etdi» deyilir.",
        ),
        FastingRule(
            "Qusmaq, qan aldırmaq, dərman",
            "Oruclu ikən qusmaq, həcəmə, iynə, göz və qulaq damcısı haqqında hədis tapılmadı.",
        ),
        FastingRule(
            "Hamilə və əmizdirən qadın",
            "Onların orucu haqqında ayrıca hədis tapılmadı.",
        ),
        FastingRule(
            "Qoca və sağalmayan xəstə",
            "Fidyə ayəsi var (Bəqərə 184), № 720 isə onun əvvəlki seçimdən danışdığını və nəsx olunduğunu deyir. " +
                "Orucu heç vaxt tuta bilməyən haqqında ayrıca hədis tapılmadı.",
        ),
        FastingRule(
            "Qəzanın ardıcıllığı",
            "Qəza günlərinin ard-arda, yoxsa ayrı-ayrı tutulduğu haqqında hədis tapılmadı. Ayə yalnız sayını deyir.",
        ),
        FastingRule(
            "Şəvvalın altı günü",
            "Hədis tapılmadı.",
        ),
        FastingRule(
            "Bazar ertəsi və cümə axşamı",
            "Bu günlərin orucu haqqında hədis tapılmadı.",
        ),
        FastingRule(
            "Arəfə və Aşuranın kəffarəsi",
            "Bu günlərin orucunun bir və ya iki ilin günahını silməsi haqqında hədis tapılmadı.",
        ),
        FastingRule(
            "Uşağın orucu",
            "Uşağın neçə yaşdan oruc tutduğu haqqında hədis tapılmadı.",
        ),
    )

    /** Bütün izahlar — test hər mövzunun bir yerdə göstərildiyini yoxlayır. */
    internal val allRules: List<FastingRule>
        get() = dutyRules + monthRules + dayRules + validRules + mannersRules + excusedRules + qadaRules +
            virtueRules + lastTenRules + closedDays + openDays + gaps
}
