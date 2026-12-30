package com.cafarovceyxun.anamuslim.utils.iman

/** Qısa izah və onun söykəndiyi mövzular. İzah mənim sözümdür, dəlil ayə və hədisin özüdür. */
data class ImanRule(val title: String, val text: String, val topics: List<ImanTopic> = emptyList())

/**
 * İman bələdçisinin mətnləri.
 *
 * Mənbə: Quran, Muheymin 1-ci cild → «İman kitabı» (`c1im2`, № 1–90), Səbilur-Rəşad → «İman kitabı» (`sr1b02`,
 * № 2–56), Muheyminin ayrıca «Tövhid kitabı» və başqa bablardakı hədislər. Mötərizədəki № Muheymin nömrəsidir,
 * Səbilur-Rəşad ayrıca yazılır.
 *
 * «Tövhid kitabı» tətbiqdə yoxdur, hədislərinin çoxu isə Muheymin cildlərindədir — dəlil oradan bağlanır ki,
 * oxucuda açılsın. İmandan olduğu iddia olunan, dəlili tapılmayan şeylər [gaps]-dadır.
 *
 * Məzmun hədis kimi **həmişə azərbaycancadır** (bax `HajjGuideContent`).
 */
object ImanGuideContent {

    const val SOURCE_NOTE = "Nömrələr Muheymin kitabınındır. «Tövhid kitabı» deyilən yerlər həmin müəllifin ayrıca " +
        "kitabındandır. Qısa izahlar qaralamadır, əsas ayə və hədisin özüdür."

    // --- Kök səhifə -----------------------------------------------------------------------------

    const val ALLAH_LINE = "Əvvəlcə tağuta küfr, sonra Allaha iman"
    const val ANGELS_LINE = "Kimdirlər və nə edirlər"
    const val BOOKS_LINE = "Əvvəlki kitablar və Quran"
    const val MESSENGERS_LINE = "Hər ümmətə bir rəsul, sonuncusu Muhəmməd"
    const val LAST_DAY_LINE = "Qəbir, hesab, Sirat, şəfaət"
    const val QADAR_LINE = "Yazılan və əməl"

    const val TAGHUT_LINE = "İki sözün izahı və səkkiz ayə"
    const val SHAHADA_LINE = "Mənası və fəziləti"
    const val SHIRK_LINE = "Nədir, hansı işlərdə olur"
    const val DAILY_LINE = "And, sehr, falçı, muncuq, uğursuzluq"

    const val BASICS_LINE = "Üçünün fərqi"
    const val GROWTH_LINE = "Nə artırır, nə zəiflədir, şöbələri hansılardır"
    const val LIVING_LINE = "Şirinliyi, dil və əl, səbr"
    const val WHISPER_LINE = "Vəsvəsə və ondan qorunma"
    const val HARM_LINE = "Böyük günahlar və nifaq"
    const val BREAK_LINE = "İstehza, hökm, vəli tutmaq"
    const val GAPS_LINE = "Rəsulların sayı, mələk adları, kiçik şirk"

    // --- İman nədir -----------------------------------------------------------------------------

    /** Kök səhifənin başı: Cibrilin sualı. */
    val intro: ImanRule = ImanRule(
        "İman nədir?",
        "Cibril insan surətində gəlib Rəsulullahdan bunu soruşdu. Cavab altı əsasdır (№ 3).",
        listOf(ImanTopic.PILLARS),
    )

    val basicsRules: List<ImanRule> = listOf(
        ImanRule(
            "İslam və iman",
            "Eyni hədisdə İslam zahirdə edilən beş əməllə, iman isə qəlbin inandığı altı əsasla izah edilir (№ 3). " +
                "Bədəvilər «iman etdik» deyəndə onlara «təslim olduq» demək buyuruldu, çünki iman hələ qəlblərinə " +
                "girməmişdi (Hucurat 14).",
            listOf(ImanTopic.ISLAM),
        ),
        ImanRule(
            "İhsan",
            "Allahı görürmüş kimi ibadət etmək. Sən Onu görməsən də, O səni görür (№ 3).",
            listOf(ImanTopic.IHSAN),
        ),
    )

    // --- Allaha iman ----------------------------------------------------------------------------

    val allahRules: List<ImanRule> = listOf(
        ImanRule(
            "Əvvəlcə tağuta küfr",
            "Ayədə tağuta küfr Allaha imandan əvvəl gəlir. Qırılmayan qulpdan ikisini birlikdə edən yapışır (Bəqərə 256). " +
                "Tövhid kitabı yazır ki, tağuta küfr etmədən kəlməni demək və ibadət etmək sahibinə fayda vermir. " +
                "Sözlərin izahı və bütün ayələr «Tağuta küfr» səhifəsindədir.",
            listOf(ImanTopic.TAGHUT),
        ),
        ImanRule(
            "Allah təkdir",
            "Doğmayıb, doğulmayıb, Ona tay olan yoxdur (İxlas 1-4).",
            listOf(ImanTopic.ONE),
        ),
        ImanRule(
            "Qullar üzərindəki haqqı",
            "Cinlər və insanlar yalnız Ona ibadət üçün yaradılıb (Zariyat 56). Haqqı budur ki, Ona ibadət edilsin və " +
                "heç nə şərik qoşulmasın (№ 25). Tövhid kitabı bu bab ilə başlayır.",
            listOf(ImanTopic.RIGHT),
        ),
        ImanRule(
            "Yaradan və ruzi verən",
            "Hər şeyi O yaradıb (Zumər 62). Ona tay tutanlara da ruzi və sağlıq verir (№ 3055).",
            listOf(ImanTopic.PROVIDER),
        ),
        ImanRule(
            "Gözəl adları",
            "Dua Onun gözəl adları ilə edilir (Ə'raf 180). Doxsan doqquz adını hifz edən Cənnətə girər (№ 2815). Adlar " +
                "ana ekrandakı Əsmaül Hüsnə bölməsindədir.",
            listOf(ImanTopic.NAMES),
        ),
        ImanRule(
            "Ərşə istiva",
            "Ər-Rahmən Ərşə istiva edib (Taha 5). Rəsulullah bir cariyədən Allahın harada olduğunu soruşdu, o, " +
                "«səmadadır» dedi. Rəsulullah onun mömin olduğunu bildirdi (№ 50).",
            listOf(ImanTopic.ABOVE),
        ),
        ImanRule(
            "Təvəkkül",
            "Allaha təvəkkül edənə O yetər (Talaq 3). Hesabsız Cənnətə girəcək yetmiş min nəfər Rəbbinə təvəkkül " +
                "edənlərdir (№ 1284).",
            listOf(ImanTopic.TRUST),
        ),
    )

    // --- Tağuta küfr ----------------------------------------------------------------------------

    val taghutRules: List<ImanRule> = listOf(
        ImanRule(
            "Küfr sözü",
            "Ərəbcədə kökünün mənası örtməkdir. Hədid 20-də toxumu torpaqla örtən əkinçilər də «kuffar» adlanır. Muheymin " +
                "cildlərində, Səbilur-Rəşadda və Tövhid kitabında sözün ayrıca izahı tapılmadı, bu, lüğət mənasıdır.",
            listOf(ImanTopic.KUFR_WORD),
        ),
        ImanRule(
            "Küfr ilə inkar eyni deyil",
            "Quranda inkar üçün başqa sözlər işlənir. Nəml 14-də haqqı yəqin bildikləri halda onu inkar edənlərdən danışılır. " +
                "Nəhl 83-də nemətin inkarı ayrıca, kafirlik ayrıca deyilir.",
            listOf(ImanTopic.KUFR_DENIAL),
        ),
        ImanRule(
            "Tağut sözü",
            "Tərcümənin Bəqərə 256-dakı qeydi belə izah edir: başda şeytan olmaqla Allaha qarşı həddini aşan, " +
                "ilahlaşdırılmış, bütləşdirilmiş və ya ilahlıq etməyə çalışan, Allaha məxsus olan bir şeyi, məsələn qanun " +
                "qoymağı, özündə görən. Tövhid kitabı əlavə edir: Allahdan başqa ibadət olunan və buna razı olan, insanları " +
                "nurdan zülmətə çıxaran hər şey.",
        ),
        ImanRule(
            "İbrahimin sözü",
            "İbrahim və yanındakılar qövmünə onlardan və Allahdan başqa ibadət etdiklərindən bəri olduqlarını, onlara küfr " +
                "etdiklərini dedilər (Mumtəhənə 4). Həmin surənin 8-ci ayəsi dinə görə döyüşməyənlərə yaxşılığı qadağan " +
                "etmir.",
            listOf(ImanTopic.TAGHUT_IBRAHIM),
        ),
    )

    /** «Tağut» sözü Quranda səkkiz ayədədir; hamısı burada göstərilir (say `quranapp.db` üzrə yoxlanıb). */
    val taghutVerses: List<ImanRule> = listOf(
        ImanRule(
            "Ona küfr etmək əmr olunub",
            "Bəqərə 256 onu Allaha imanla yanaşı gətirir. Nisə 60-da tağutun hökmünə getmək istəyənlərə bu əmr xatırladılır.",
            listOf(ImanTopic.TAGHUT_ORDER),
        ),
        ImanRule(
            "Ondan uzaq durmaq",
            "Hər ümmətə göndərilən rəsulun sözüdür (Nəhl 36). Uzaq duranlara müjdə var (Zumər 17).",
            listOf(ImanTopic.TAGHUT_AVOID),
        ),
        ImanRule(
            "Kafirlərin vəlisidir",
            "Onları nurdan zülmətlərə çıxarır (Bəqərə 257). Kafirlər onun yolunda döyüşür (Nisə 76).",
            listOf(ImanTopic.TAGHUT_ALLY),
        ),
        ImanRule(
            "Ona iman və ibadət edənlər",
            "Kitabdan pay verilənlərin bir qismi ona iman edirdi (Nisə 51). Ona ibadət edənlərin yeri daha pisdir (Maidə 60).",
            listOf(ImanTopic.TAGHUT_FOLLOW),
        ),
    )

    // --- Lə iləhə illəllah ----------------------------------------------------------------------

    val shahadaRules: List<ImanRule> = listOf(
        ImanRule(
            "Mənası",
            "Allahdan başqa ibadətə layiq ilah yoxdur. Bütün rəsullara bu vəhy olunub (Ənbiya 25). Tövhid kitabı onu iki " +
                "hissəyə ayırır: «lə iləhə» Allahdan başqa bütün ilahları rədd edir, «illəllah» ibadəti yalnız Allaha " +
                "aid edir. Bəqərə 256 da bu ikisini yanaşı gətirir.",
            listOf(ImanTopic.MEANING),
        ),
        ImanRule(
            "Fəziləti",
            "Onu Allahın Üzünü istəyərək deyənə Cəhənnəm haram edilir (№ 13).",
            listOf(ImanTopic.SHAHADA_VIRTUE),
        ),
        ImanRule(
            "Şərik qoşmadan ölən",
            "Cənnətə girəcək. Əbu Zərr «zina və oğurluq etmiş olsa da?» deyə soruşdu, cavab «bəli» oldu (№ 22).",
            listOf(ImanTopic.NO_SHIRK),
        ),
        ImanRule(
            "Dəvət buradan başlayır",
            "Rəsulullah Muazı Yəmənə göndərəndə əvvəlcə şəhadətə, sonra namaza, sonra zəkata dəvət etməyi buyurdu " +
                "(№ 80).",
            listOf(ImanTopic.FIRST_CALL),
        ),
        ImanRule(
            "Sonra istiqamət",
            "Bir kişi İslam haqqında elə söz istədi ki, daha heç kimdən soruşmasın. Cavab qısa oldu: iman etdiyini de, sonra düz " +
                "yolda ol (№ 46).",
            listOf(ImanTopic.STEADFAST),
        ),
        ImanRule(
            "Fitrət",
            "Hər uşaq fitrət üzərində doğulur, onu başqa dinə valideynləri yönəldir (№ 70).",
            listOf(ImanTopic.FITRAH),
        ),
    )

    // --- Mələklər -------------------------------------------------------------------------------

    val angelsRules: List<ImanRule> = listOf(
        ImanRule(
            "Kimdirlər",
            "Allahın qanadlı elçiləridir (Fatir 1). Ona asi olmur, əmr olunduqlarını edirlər (Təhrim 6). Rəsulullah " +
                "Cibrili altı yüz qanadı ilə görüb (№ 1504).",
            listOf(ImanTopic.ANGELS_WHO),
        ),
        ImanRule(
            "Əməlləri yazanlar",
            "Hər insanın üzərində etdiklərini bilən və yazan mələklər var (İnfitar 10-12).",
            listOf(ImanTopic.ANGELS_WRITE),
        ),
        ImanRule(
            "Gecə və gündüz mələkləri",
            "Əsr və Fəcr namazında bir yerdə olurlar, sonra gecə qalanlar qalxır (№ 375).",
            listOf(ImanTopic.ANGELS_SHIFT),
        ),
        ImanRule(
            "Harada hazır olurlar",
            "Allahı zikr edən məclisi əhatə edirlər (№ 2809). Xəstənin və ölünün yanında deyilən sözə «amin» deyirlər, " +
                "ona görə orada xeyir danışılır (№ 3276).",
            listOf(ImanTopic.ANGELS_NEAR),
        ),
        ImanRule(
            "Can alanda",
            "Pak insanın canını alan mələklər ona salam verir və Cənnətlə müjdələyirlər (Nəhl 32).",
            listOf(ImanTopic.ANGELS_SOUL),
        ),
        ImanRule(
            "Ölüm mələyi",
            "Quranda bu mələk «ölüm mələyi» adı ilə keçir (Səcdə 11). «Əzrail» adı isə nə Quranda, nə də bu kitablardakı " +
                "hədislərdə var.",
            listOf(ImanTopic.ANGEL_DEATH),
        ),
    )

    // --- Kitablar -------------------------------------------------------------------------------

    val booksRules: List<ImanRule> = listOf(
        ImanRule(
            "Hamısına iman",
            "Həm Qurana, həm də ondan əvvəl nazil edilən kitablara iman edilir (Nisə 136). İbrahimə, Musaya, İsaya və " +
                "başqa nəbilərə verilənlər arasında fərq qoyulmur (Bəqərə 136).",
            listOf(ImanTopic.BOOKS),
        ),
        ImanRule(
            "Quran",
            "Onu Allah Özü qoruyur (Hicr 9). Allah bu kitabla bəzi qövmləri ucaldır, bəzilərini alçaldır (№ 1416).",
            listOf(ImanTopic.QURAN),
        ),
    )

    // --- Rəsullar -------------------------------------------------------------------------------

    val messengersRules: List<ImanRule> = listOf(
        ImanRule(
            "Hər ümmətə bir rəsul",
            "Hamısının sözü eyni olub: Allaha ibadət edin, tağutdan uzaq durun (Nəhl 36).",
            listOf(ImanTopic.MESSENGERS),
        ),
        ImanRule(
            "Sonuncusu Muhəmməd",
            "Nəbilərin sonuncusudur (Əhzab 40). O, bunu tikilib bitmiş evin yeri boş qalan son kərpicinə bənzədib (№ 982).",
            listOf(ImanTopic.SEAL),
        ),
        ImanRule(
            "O da bəşərdir",
            "Ona vəhy olunur, amma ibadət yalnız Allahadır (Kəhf 110). Öz qohumlarına belə «sizi Allahdan qurtara " +
                "bilmərəm» deyib (№ 956).",
            listOf(ImanTopic.HUMAN),
        ),
        ImanRule(
            "Onu sevmək",
            "Rəsulullah insana ata-anasından, övladından və hamıdan sevimli olmayınca iman tamam olmur (№ 40). Allahı " +
                "sevən Onun yolu ilə gedir (Ali-İmran 31).",
            listOf(ImanTopic.LOVE_PROPHET),
        ),
        ImanRule(
            "İsa aleyhissələm",
            "Allahın qulu, rəsulu və Məryəmə göndərdiyi kəlməsidir (Nisə 171). Buna şahidlik edən üçün Cənnət müjdəsi var " +
                "(№ 15).",
            listOf(ImanTopic.ISA),
        ),
    )

    // --- Axirət günü ----------------------------------------------------------------------------

    val lastDayRules: List<ImanRule> = listOf(
        ImanRule(
            "Vaxtını Allah bilir",
            "Qiyamətin vaxtı qeybin beş açarından biridir (№ 1483, Loğman 34).",
            listOf(ImanTopic.HOUR),
        ),
        ImanRule(
            "Qəbir sualı",
            "İki mələk gəlib Muhəmməd haqqında nə dediyini soruşur. Mömin Onun Allahın qulu və rəsulu olduğuna şahidlik " +
                "edir və Cənnətdəki yerini görür (№ 79).",
            listOf(ImanTopic.GRAVE),
        ),
        ImanRule(
            "Dirilmək",
            "Qiyamət gələcək və Allah qəbirdəkiləri dirildəcək (Həcc 7).",
            listOf(ImanTopic.RESURRECT),
        ),
        ImanRule(
            "Hesab və tərəzi",
            "Xardal dənəsi qədər əməl də gətirilir, heç kimə zülm edilmir (Ənbiya 47). Allah hər kəslə tərcüməçisiz " +
                "danışacaq (№ 611).",
            listOf(ImanTopic.ACCOUNT),
        ),
        ImanRule(
            "Sirat",
            "Cəhənnəmin üzərində qurulur. Ümməti ilə ondan ilk keçən Rəsulullahdır (№ 3164).",
            listOf(ImanTopic.SIRAT),
        ),
        ImanRule(
            "Şəfaət",
            "Allahın izni olmadan şəfaət yoxdur (Bəqərə 255). Rəsulullah duasını o gün ümmətinə şəfaət üçün saxlayıb " +
                "(№ 3168). Tövhid kitabında bütün şəfaətin Allaha məxsus olduğu ayrıca bablarda izah edilir.",
            listOf(ImanTopic.INTERCESSION),
        ),
        ImanRule(
            "Rəbbi görmək",
            "Möminlər o gün Rəbbinə baxacaq (Qiyamət 22-23). Rəsulullah bunu buludsuz gündə Günəşi görməyə bənzədib " +
                "(№ 3164).",
            listOf(ImanTopic.SEE_LORD),
        ),
        ImanRule(
            "Cənnət",
            "Orada gözün görmədiyi, qulağın eşitmədiyi nemətlər hazırlanıb (№ 3163).",
            listOf(ImanTopic.PARADISE),
        ),
    )

    // --- Qədər ----------------------------------------------------------------------------------

    val qadarRules: List<ImanRule> = listOf(
        ImanRule(
            "Hər şey yazılıb",
            "Allah hər şeyi qədərlə yaradıb (Qəmər 49). İnsan ana bətnində ikən əməli, əcəli və sonu yazılır (№ 61).",
            listOf(ImanTopic.WRITTEN),
        ),
        ImanRule(
            "Bəs niyə əməl edək",
            "Səhabələr də bunu soruşdu. Cavab: «Əməl edin!» Hər kəsə yaradıldığı iş asanlaşdırılır (№ 64).",
            listOf(ImanTopic.ACT),
        ),
        ImanRule(
            "Sonluq",
            "Əməllər sonluğuna görədir. İnsan Od əhlinin işini görüb Cənnət əhlindən ola bilər, tərsi də olur (№ 66).",
            listOf(ImanTopic.ENDS),
        ),
        ImanRule(
            "Müsibət gələndə",
            "Hər müsibət baş verməzdən əvvəl kitabda yazılıb (Hədid 22).",
            listOf(ImanTopic.CALAMITY),
        ),
        ImanRule(
            "Adəm və Musanın söhbəti",
            "Musa Adəmi Cənnətdən çıxmağa görə qınadı. Adəm bunun yaradılmazdan əvvəl təqdir edildiyini dedi və " +
                "mübahisədə üstün gəldi (№ 67).",
            listOf(ImanTopic.ADAM_MUSA),
        ),
    )

    // --- Şirk -----------------------------------------------------------------------------------

    val shirkRules: List<ImanRule> = listOf(
        ImanRule(
            "Ən böyük günah",
            "Səni yaratdığı halda Allaha tay tutmaq (№ 30). Loğman oğluna ilk olaraq bunu öyüd verib (Loğman 13).",
            listOf(ImanTopic.GREATEST),
        ),
        ImanRule(
            "İmana qarışan zülm",
            "«İmanına zülm qarışdırmayan» ayəsi səhabələrə ağır gəldi. Rəsulullah oradakı zülmün şirk olduğunu izah etdi " +
                "(Səbilur-Rəşad № 20).",
            listOf(ImanTopic.ZULM),
        ),
        ImanRule(
            "Nəticəsi",
            "Allah Ona şərik qoşulmasını bağışlamır (Nisə 48). Şirk bütün əməlləri puç edir (Zumər 65).",
            listOf(ImanTopic.UNFORGIVEN),
        ),
        ImanRule(
            "Ümid üzülmür",
            "Allah rəhmətindən ümid üzməməyi buyurur, O bütün günahları bağışlayır (Zumər 53).",
            listOf(ImanTopic.HOPE),
        ),
        ImanRule(
            "«Kiçik şirk» və «gizli şirk»",
            "Bunlarla bağlı dəlillər zəifdir. «Gizli şirk» rəvayətinin isnadındakı zəifliyi «Müminlerin Yolu» cildi izah edir. " +
                "Quranda kiçik günah haqqında məlumat var (Kəhf 49, Nəcm 32, Qəmər 53), kiçik şirk haqqında isə yoxdur. Ən " +
                "doğrusunu Allah bilir.",
            listOf(ImanTopic.SMALL_SIN),
        ),
    )

    val shirkDeeds: List<ImanRule> = listOf(
        ImanRule(
            "Dua",
            "Fayda və zərər verə bilməyənə dua edilmir (Yunus 106). Onlar duanı eşitmir, eşitsələr də cavab verə bilməzlər " +
                "(Fatir 14).",
            listOf(ImanTopic.DUA),
        ),
        ImanRule(
            "Sığınmaq",
            "Cinlərə sığınanların yalnız azğınlığı artıb (Cin 6). Bir yerdə qalan Allahın kəlmələrinə sığınır, ona heç nə " +
                "zərər vermir (№ 2876).",
            listOf(ImanTopic.REFUGE),
        ),
        ImanRule(
            "Qurban kəsmək",
            "Qurban da namaz kimi yalnız Allah üçündür (Ən'am 162-163). Başqası üçün kəsəni Allah lənətləyib (№ 2208).",
            listOf(ImanTopic.SLAUGHTER),
        ),
        ImanRule(
            "Nəzir",
            "Allaha itaət nəziri yerinə yetirilir, asilik nəziri yox (Səbilur-Rəşad № 1252).",
            listOf(ImanTopic.VOW),
        ),
        ImanRule(
            "Qəbirlər",
            "Rəsulullah son xəstəliyində nəbilərinin qəbirlərini məscid edənləri lənətləyib ümmətini çəkindirdi (№ 220). " +
                "Qəbrə tərəf namaz qılınmır (№ 222).",
            listOf(ImanTopic.GRAVES),
        ),
        ImanRule(
            "Riya",
            "Qiyamət günü ilk hökm verilənlər insanlar desin deyə döyüşən, elm öyrədən və mal xərcləyəndir (№ 3224). " +
                "Tövhid kitabı bu hədisdən riyanın şirk olduğunu çıxarır.",
            listOf(ImanTopic.SHOWOFF),
        ),
    )

    // --- Gündəlik həyatda -----------------------------------------------------------------------

    val dailyRules: List<ImanRule> = listOf(
        ImanRule(
            "And içmək",
            "Yalnız Allaha and içilir. Ata-babaya and içmək qadağan edilib (Səbilur-Rəşad № 1242).",
            listOf(ImanTopic.OATH),
        ),
        ImanRule(
            "Sehr",
            "Onu insanlara şeytanlar öyrədib (Bəqərə 102). Yeddi həlakedici günahın içində şirkdən sonra gəlir " +
                "(Səbilur-Rəşad № 18).",
            listOf(ImanTopic.MAGIC),
        ),
        ImanRule(
            "Kahin və falçı",
            "Yanlarına getmək qadağandır (№ 2549). Bəzən düz çıxan söz cinin oğurladığı kəlmədir, üstünə yüz yalan " +
                "qatılır (№ 2546).",
            listOf(ImanTopic.KAHIN),
        ),
        ImanRule(
            "Boyunbağı və muncuq",
            "Rəsulullah xüsusi elçi göndərib dəvələrin boynundakı kirişləri kəsdirdi (№ 2527). Tövhid kitabı bundan " +
                "boyunbağının heç bir fayda vermədiyini çıxarır.",
            listOf(ImanTopic.AMULET),
        ),
        ImanRule(
            "Göz dəyməsi",
            "Haqdır, amma qədəri keçə bilməz (№ 2524).",
            listOf(ImanTopic.EVIL_EYE),
        ),
        ImanRule(
            "Ruqyə",
            "Zəhərli sancmaya ruqyə oxumağa icazə verilib (№ 2385). Rəsulullah xəstəyə şifanı yalnız Allahdan istəyən " +
                "dua oxuyardı (№ 2389).",
            listOf(ImanTopic.RUQYAH),
        ),
        ImanRule(
            "Uğursuzluq inancı",
            "Bəd əlamət yoxdur. Rəsulullahın xoşladığı yaxşı sözdür (№ 2501).",
            listOf(ImanTopic.OMEN),
        ),
        ImanRule(
            "Ulduzlar",
            "Səcdə Günəşə və Aya deyil, onları yaradana edilir (Fussilət 37). Yağışı ulduzdan bilən ulduza iman etmiş " +
                "olur (№ 56).",
            listOf(ImanTopic.STARS),
        ),
    )

    // --- İmanı yaşamaq --------------------------------------------------------------------------

    val livingRules: List<ImanRule> = listOf(
        ImanRule(
            "İmanın şirinliyi",
            "Üç şeydən dadılır: Allahı və Rəsulunu hər şeydən çox sevmək, insanı Allah üçün sevmək, küfrə qayıtmağı oda " +
                "atılmaq kimi görmək (№ 54).",
            listOf(ImanTopic.SWEETNESS),
        ),
        ImanRule(
            "Dil və əl",
            "Müsəlman o kəsdir ki, başqa müsəlmanlar onun dilindən və əlindən zərər görmür (№ 43).",
            listOf(ImanTopic.TONGUE),
        ),
        ImanRule(
            "Xurma ağacı kimi",
            "Rəsulullah mömini yarpağını tökməyən xurmaya bənzədib (№ 59).",
            listOf(ImanTopic.PALM),
        ),
        ImanRule(
            "Ən əfzəl əməl",
            "Əbu Zərr bunu soruşanda cavab «Allaha iman və Onun yolunda cihad» oldu (№ 16).",
            listOf(ImanTopic.BEST_DEED),
        ),
        ImanRule(
            "Səbr",
            "Müsibətin ilk anında göstərilən səbrdir (№ 1796).",
            listOf(ImanTopic.PATIENCE),
        ),
    )

    // --- İmanın artması və şöbələri -------------------------------------------------------------

    val growthRules: List<ImanRule> = listOf(
        ImanRule(
            "Ayələr artırır",
            "Allahın ayələri oxunanda möminlərin imanı artır (Ənfal 2). Yeni surə nazil olanda da belə olurdu (Tövbə 124).",
            listOf(ImanTopic.GROWS),
        ),
        ImanRule(
            "Çətinlik artırır",
            "Düşmənin toplaşdığı xəbəri möminlərin imanını artırdı, «Allah bizə yetər» dedilər (Ali-İmran 173). Əhzabı görəndə " +
                "də iman və təslimiyyətləri artdı (Əhzab 22).",
            listOf(ImanTopic.GROWS_TRIAL),
        ),
        ImanRule(
            "Allahın endirdiyi sükunət",
            "Möminlərin qəlbinə sükunət endirilir ki, imanlarının üstünə iman artsın (Fəth 4).",
            listOf(ImanTopic.GROWS_CALM),
        ),
        ImanRule(
            "Qəlblərdə eyni çəkidə deyil",
            "Qiyamət günü oddan əvvəlcə qəlbində arpa dənəsi, sonra buğda dənəsi, sonra zərrə ağırlığında iman olanlar " +
                "çıxarılır (Səbilur-Rəşad № 2748).",
            listOf(ImanTopic.LEVELS),
        ),
        ImanRule(
            "Ən zəifi",
            "Pisliyi əli ilə, bacarmasa dili ilə, onu da bacarmasa qəlbi ilə inkar edir. Sonuncusu imanın ən zəifidir (№ 1585).",
            listOf(ImanTopic.WEAKEST),
        ),
        ImanRule(
            "Zəifləməsi",
            "Əmanət qəlbdən götürüləndə tərifli bir adamın qəlbində xardal dənəsi qədər də iman qalmır (№ 2878). Döyüşdən " +
                "yayınanlar o gün imandan çox küfrə yaxın idilər (Ali-İmran 167). «İman azalır» sözü ilə hədis tapılmadı.",
            listOf(ImanTopic.LESSENS),
        ),
    )

    val branchRules: List<ImanRule> = listOf(
        ImanRule(
            "Neçə şöbədir",
            "Bir rəvayətdə yetmişdən çox (№ 48), digərində altmışdan çox (Səbilur-Rəşad № 1610) deyilir. Hədis hamısını " +
                "sadalamır, aşağıda ayə və hədislərin iman adlandırdığı və ya imana bağladığı işlər verilir.",
            listOf(ImanTopic.BRANCHES),
        ),
        ImanRule(
            "Şəhadət, namaz, zəkat, oruc, xums",
            "Rəsulullah Abdulqays heyətinə Allaha imanın nə olduğunu bunlarla izah etdi (№ 4).",
            listOf(ImanTopic.BRANCH_PILLARS),
        ),
        ImanRule(
            "Namaz",
            "«Allah imanınızı zay etməz» ayəsində iman deyəndə əvvəlki qibləyə qılınan namazlar nəzərdə tutulur, tərcümənin " +
                "qeydi belə izah edir (Bəqərə 143).",
            listOf(ImanTopic.BRANCH_PRAYER),
        ),
        ImanRule(
            "Həya",
            "Qardaşını həyasına görə danlayana Rəsulullah onu rahat buraxmağı dedi, çünki həya imandandır (№ 49).",
            listOf(ImanTopic.BRANCH_MODESTY),
        ),
        ImanRule(
            "Ramazan orucu və Qədr gecəsi",
            "İmanla və əcrini Allahdan umaraq edənin keçmiş günahları bağışlanır (№ 677).",
            listOf(ImanTopic.BRANCH_FAST),
        ),
        ImanRule(
            "Şübhəsiz iman və cihad",
            "İmanında sadiq olanlar şübhəyə düşməyən, malı və canı ilə Allah yolunda cihad edənlərdir (Hucurat 15).",
            listOf(ImanTopic.BRANCH_STRIVE),
        ),
        ImanRule(
            "Qardaşı üçün sevmək",
            "Özünə istədiyini qardaşına da istəməyincə iman tamam olmur (№ 41).",
            listOf(ImanTopic.BROTHER),
        ),
        ImanRule(
            "Söz, qonşu, qonaq",
            "Allaha və axirət gününə iman edən xeyir danışır və ya susur, qonşusunu incitmir, qonağına ikram edir " +
                "(№ 2409).",
            listOf(ImanTopic.SPEECH),
        ),
        ImanRule(
            "Ənsarı sevmək",
            "İmanın əlamətidir, onlara nifrət isə nifaqın əlamətidir (№ 77).",
            listOf(ImanTopic.BRANCH_ANSAR),
        ),
        ImanRule(
            "Bir adam kimi olmaq",
            "Möminlər bir adam kimidir: başı ağrıyanda bədəninin qalanı qızdırma və yuxusuzluqla ona şərik olur (№ 2432).",
            listOf(ImanTopic.BRANCH_BODY),
        ),
        ImanRule(
            "Həqiqi möminlər",
            "Təvəkkül edən, namaz qılan və verilən ruzidən infaq edənlərdir (Ənfal 3-4).",
            listOf(ImanTopic.BRANCH_TRUE),
        ),
        ImanRule(
            "Möminlərin sifətləri",
            "Namazda xuşu, boş şeydən üz çevirmək, zəkat, iffət, əmanət, əhdə vəfa və namazı qorumaq (Muminun 1-9).",
            listOf(ImanTopic.BRANCH_TRAITS),
        ),
    )

    // --- Vəsvəsə --------------------------------------------------------------------------------

    val whisperRules: List<ImanRule> = listOf(
        ImanRule(
            "«Bəs Allahı kim yaradıb?»",
            "Rəsulullah bu sualın gələcəyini xəbər verib. Belə fikirlə qarşılaşan «Allaha iman etdik» deyir (№ 52).",
            listOf(ImanTopic.WHISPER),
        ),
        ImanRule(
            "Nə qoruyur",
            "Vəsvəsə gələndə Allaha sığınmaq (Fussilət 36). Gündə yüz dəfə deyilən təhlil axşama qədər qoruyur (№ 2811). " +
                "Gecə oxunan Bəqərənin son iki ayəsi kifayət edir (№ 1449).",
            listOf(ImanTopic.PROTECT),
        ),
    )

    // --- İmanı zədələyən ------------------------------------------------------------------------

    val harmRules: List<ImanRule> = listOf(
        ImanRule(
            "Böyük günahlar",
            "Şirk, valideynə asi olmaq və yalan şahidlik (Səbilur-Rəşad № 17). Başqa hədisdə yeddi həlakedici günah sayılır " +
                "(Səbilur-Rəşad № 18).",
            listOf(ImanTopic.MAJORS),
        ),
        ImanRule(
            "Günah edən an",
            "Zina, şərab və oğurluq mömin ikən edilmir (Səbilur-Rəşad № 25). Şərik qoşmadan ölənin Cənnətə girəcəyi " +
                "hədisi isə № 22-dədir.",
            listOf(ImanTopic.WHILE_SINNING),
        ),
        ImanRule(
            "Mömini söymək",
            "Fisqdir, onunla döyüşmək isə küfrdür (№ 42).",
            listOf(ImanTopic.FIGHTING),
        ),
        ImanRule(
            "Nifaq",
            "Əlaməti yalan danışmaq, vədə xilaf çıxmaq və əmanətə xəyanətdir (Səbilur-Rəşad № 51). İkiüzlü insanların ən " +
                "pislərindəndir (Səbilur-Rəşad № 53).",
            listOf(ImanTopic.HYPOCRITE),
        ),
    )

    // --- İmanı pozan işlər ----------------------------------------------------------------------

    const val BREAK_INTRO = "Bu səhifə insanın özünü yoxlaması üçündür, başqasına hökm vermək üçün deyil. Ona görə əvvəlcə " +
        "müsəlmana «kafir» deməyin ağırlığı gəlir."

    val breakRules: List<ImanRule> = listOf(
        ImanRule(
            "Müsəlmana «kafir» demək",
            "Bu söz ikisindən birinə qayıdır. Deyilən adam elə deyilsə, deyənin üzərinə dönür (№ 45).",
            listOf(ImanTopic.TAKFIR),
        ),
        ImanRule(
            "Qəlbi Allah bilir",
            "Usamə döyüşdə şəhadət gətirən adamı «qorxudan dedi» deyə öldürdü. Rəsulullah onu dönə-dönə qınadı (№ 12).",
            listOf(ImanTopic.HEART),
        ),
        ImanRule(
            "Məcbur edilən",
            "Qəlbi imanla rahat olduğu halda zorlanan istisnadır (Nəhl 106).",
            listOf(ImanTopic.FORCED),
        ),
        ImanRule(
            "Dinlə istehza",
            "«Zarafat edirdik» deyənlərin üzrü qəbul edilmədi. Allah, ayələri və Rəsulu ilə istehza imandan sonra küfr " +
                "adlandırılıb (Tövbə 65-66).",
            listOf(ImanTopic.MOCK),
        ),
        ImanRule(
            "Rəsulun hökmü",
            "Mübahisədə Onu hakim edib hökmünü ürəkdən qəbul etməyincə iman edilmiş olmur (Nisə 65). Tövhid kitabında Allahın " +
                "nazil etdiyi ilə mühakimə olunmağa ayrıca bab var.",
            listOf(ImanTopic.JUDGE),
        ),
        ImanRule(
            "Halalı haram etmək",
            "Əvvəlkilər alimlərini və rahiblərini özlərinə rəbb etmişdilər (Tövbə 31). Tövhid kitabı bunu halalı haram, haramı " +
                "halal edənə itaət kimi izah edir.",
            listOf(ImanTopic.HALAL),
        ),
        ImanRule(
            "Kimi vəli tutmaq",
            "Dini ələ salıb əyləncəyə çevirənlər və kafirlər vəli tutulmur (Maidə 57).",
            listOf(ImanTopic.ALLIES),
        ),
        ImanRule(
            "Yaxşılıq qadağan deyil",
            "Dinə görə döyüşməyən və yurddan çıxarmayan insanlara yaxşılıq və ədalət qadağan edilmir (Mumtəhənə 8-9).",
            listOf(ImanTopic.KIND),
        ),
    )

    // --- İmandan olduğu iddia olunan, dəlili olmayan şeylər ------------------------------------------

    const val GAPS_INTRO = "Bunların imandan olduğu deyilir, amma Quranda, Muheymin cildlərində, Səbilur-Rəşadda və Tövhid " +
        "kitabında dəlili tapılmadı və ya dəlili zəifdir."

    val gaps: List<ImanRule> = listOf(
        ImanRule(
            "Rəsulların və kitabların sayı",
            "Yüz iyirmi dörd min nəbi və ya yüz dörd kitab üçün dəlil tapılmadı. Quranda rəsulların bir qismi haqqında " +
                "danışılmadığı deyilir (Ğafir 78).",
        ),
        ImanRule(
            "«Əzrail» adı",
            "Quranda yalnız «ölüm mələyi» keçir (Səcdə 11).",
        ),
        ImanRule(
            "Münkər və Nəkir adları",
            "Qəbir sualı hədisində yalnız «iki mələk» deyilir (№ 79).",
        ),
        ImanRule(
            "«Kiçik şirk» və «gizli şirk»",
            "Dəlilləri zəifdir. Ətraflı «Şirk» səhifəsindədir.",
        ),
    )

    /** Bütün izahlar — test hər mövzunun bir yerdə göstərildiyini yoxlayır. */
    internal val allRules: List<ImanRule>
        get() = listOf(intro) + basicsRules + allahRules + taghutRules + taghutVerses + shahadaRules + angelsRules + booksRules + messengersRules +
            lastDayRules + qadarRules + shirkRules + shirkDeeds + dailyRules + livingRules + growthRules + branchRules + whisperRules + harmRules +
            breakRules + gaps
}
