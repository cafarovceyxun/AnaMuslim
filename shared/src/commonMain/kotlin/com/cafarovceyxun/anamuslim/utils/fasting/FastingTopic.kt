package com.cafarovceyxun.anamuslim.utils.fasting

/**
 * Oruc dəlilinin mövzusu — `fasting_evidence.topic`.
 *
 * ⚠️ [key] bazada saxlanır: **heç vaxt dəyişmə**, yoxsa mövzunun dəlilləri qopar. Yeni mövzu əlavə etmək
 * təhlükəsizdir — köhnə tətbiq onu sadəcə göstərmir. [title] seçim siyahısında (admin) görünür.
 */
enum class FastingTopic(val key: String, val title: String) {
    FARD("fard", "Oruc fərzdir"),
    INTENTION("intention", "Niyyət"),

    HILAL("hilal", "Hilalı görmək"),
    MONTH_DAYS("month_days", "Ayın günləri"),
    SIGHTING("sighting", "Başqa yerdə görünən hilal"),
    NO_EARLY("no_early", "Ramazanı qabaqlamamaq"),

    SUHUR("suhur", "Sahur"),
    DAWN("dawn", "Fəcr"),
    IFTAR("iftar", "İftarın vaxtı"),
    IFTAR_HURRY("iftar_hurry", "İftarı tezləşdirmək"),
    NIGHT("night", "Ramazan gecəsi"),

    ABSTAIN("abstain", "Nədən çəkinilir"),
    FORGOT("forgot", "Unudub yemək"),
    CLOUDY("cloudy", "Günəş batmamış iftar"),
    JUNUB("junub", "Cünub halda sübhə çıxmaq"),
    KISS("kiss", "Öpmək"),
    SIWAK("siwak", "Misvak"),
    KAFFARAH("kaffarah", "Kəffarə"),

    SHIELD("shield", "Oruc qalxandır"),
    LYING("lying", "Yalanı tərk etmək"),
    GENEROSITY("generosity", "Səxavət və Quran"),
    INVITED("invited", "Yeməyə çağırılan oruclu"),
    WISAL("wisal", "Visal orucu"),

    SICK_TRAVEL("sick_travel", "Xəstə və müsafir"),
    TRAVEL("travel", "Səfərdə seçim"),
    TRAVEL_HARD("travel_hard", "Səfərdə ağır gələn oruc"),
    MENSES("menses", "Heyzli qadın"),
    FIDYA("fidya", "Fidyə"),

    QADA("qada", "Qəza günləri"),
    QADA_DEAD("qada_dead", "Ölənin orucu"),

    GATES("gates", "Ramazan girəndə"),
    SINS("sins", "Günahların bağışlanması"),
    REWARD("reward", "Orucun mükafatı"),
    RAYYAN("rayyan", "Rəyyan qapısı"),
    EXPIATION("expiation", "Oruc kəffarədir"),
    DESIRE("desire", "Evlənməyə imkanı olmayan"),

    LAST_TEN("last_ten", "Son on gün"),
    NIGHT_PRAYER("night_prayer", "Ramazan gecəsinin namazı"),
    QADR_VIRTUE("qadr_virtue", "Qədr gecəsinin fəziləti"),
    QADR_WHEN("qadr_when", "Qədr gecəsinin vaxtı"),
    QADR_27("qadr_27", "İyirmi yeddinci gecə"),
    QADR_HIDDEN("qadr_hidden", "Qədr gecəsi niyə bilinmir"),
    ITIKAF("itikaf", "Etikaf"),
    ITIKAF_ENTER("itikaf_enter", "Etikafa girmək"),
    ITIKAF_LEAVE("itikaf_leave", "Etikafda olan"),
    ITIKAF_MISSED("itikaf_missed", "Buraxılan etikaf"),
    ITIKAF_VOW("itikaf_vow", "Bir gecəlik etikaf"),

    EID("eid", "Fitr və Ədha günləri"),
    TASHRIQ("tashriq", "Təşriq günləri"),
    FRIDAY("friday", "Təkcə Cümə"),
    WIFE("wife", "Qadının könüllü orucu"),

    THREE_DAYS("three_days", "Hər ayda üç gün"),
    DAWUD("dawud", "Davudun orucu"),
    SHABAN("shaban", "Şaban ayı"),
    ASHURA("ashura", "Aşura"),
    ASHURA_NINTH("ashura_ninth", "Məhərrəmin doqquzu"),
    ARAFAH("arafah", "Arəfə günü"),
    TEN_DAYS("ten_days", "Zülhiccənin ilk on günü"),
    MODERATION("moderation", "Həddi aşmamaq"),
    STEADY("steady", "Davamlı əməl"),
    GUEST("guest", "Könüllü orucu açmaq"),
}
