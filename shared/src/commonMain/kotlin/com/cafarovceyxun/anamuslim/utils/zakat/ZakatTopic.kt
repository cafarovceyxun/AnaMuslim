package com.cafarovceyxun.anamuslim.utils.zakat

/**
 * Zəkat dəlilinin mövzusu — `zakat_evidence.topic`.
 *
 * ⚠️ [key] bazada saxlanır: **heç vaxt dəyişmə**, yoxsa mövzunun dəlilləri qopar. Yeni mövzu əlavə etmək
 * təhlükəsizdir — köhnə tətbiq onu sadəcə göstərmir. [title] seçim siyahısında (admin) görünür.
 */
enum class ZakatTopic(val key: String, val title: String) {
    FARD("fard", "Zəkat fərzdir"),
    PURIFY("purify", "Təmizləyir və artırır"),
    REFUSE("refuse", "Zəkatdan boyun qaçıran"),
    WARNING("warning", "Zəkatı verilməyən mal"),

    SILVER_NISAB("silver_nisab", "Gümüşün həddi"),
    SILVER_RATE("silver_rate", "Gümüşdən qırxda bir"),
    UQIYYAH("uqiyyah", "Uqiyyə və dirhəm"),
    GOLD("gold", "Qızıl"),
    TRADE("trade", "Qazanc və ticarət malı"),
    JEWELRY("jewelry", "Taxılan zinət"),

    CROPS_NISAB("crops_nisab", "Məhsulun həddi"),
    CROPS_RATE("crops_rate", "Məhsuldan onda bir"),
    CROPS_HARVEST("crops_harvest", "Yığım günü"),

    SHEEP("sheep", "Qoyun və keçi"),
    CAMELS("camels", "Dəvə"),
    CAMEL_AGES("camel_ages", "Dəvənin yaşı uyğun gəlməyəndə"),
    HERD("herd", "Sürünü bölmək və birləşdirmək"),
    ANIMAL_QUALITY("animal_quality", "Hansı heyvan verilir"),
    EXEMPT("exempt", "Zəkatı olmayan mal"),

    RIKAZ("rikaz", "Tapılan xəzinə"),

    FITR_FARD("fitr_fard", "Fitrə kimə fərzdir"),
    FITR_AMOUNT("fitr_amount", "Fitrənin miqdarı"),
    FITR_WHEAT("fitr_wheat", "Yarım saa buğda"),
    FITR_TIME("fitr_time", "Fitrənin vaxtı"),

    RECIPIENTS("recipients", "Zəkat verilən səkkiz yer"),
    POOR("poor", "Fəqir"),
    MISKIN("miskin", "Miskin"),
    COLLECTOR("collector", "Zəkat məmuru"),
    HEARTS("hearts", "Qəlbi isindirilən"),
    DEBTOR("debtor", "Borclu"),
    CAUSE("cause", "Allah yolunda"),
    RELATIVES("relatives", "Yaxın qohumlar"),
    AHL_BAYT("ahl_bayt", "Peyğəmbər ailəsi"),
    MISTAKEN("mistaken", "Bilmədən başqasına verilən"),

    HALAL("halal", "Halal maldan"),
    BEST("best", "Yaxşısından"),
    SECRET("secret", "Gizli və ya açıq"),
    REMINDER("reminder", "Başa qaxmadan"),
    HURRY("hurry", "Gecikdirmədən"),
    FAMILY_FIRST("family_first", "Əvvəl ailə"),
    NO_RETURN("no_return", "Geri qayıtmamaq"),
    DUA("dua", "Zəkatı alanın duası"),
}
