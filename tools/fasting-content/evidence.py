"""Oruc bələdçisinin dəlilləri (`fasting_evidence`): seed və yoxlama SQL-i.

python3 evidence.py <hədislər.json> <tərcümə.json> <quranapp.db> <çıxış qovluğu> [--print]

Girişlər (sorğuları tools/zakat-content/README.md-dədir):
- hədislər.json  — [{id, hadith_no, v, text_ar, text_az}, …], canlı bazadan;
- tərcümə.json   — [{c, v, text}, …], `quran_translations_data`-dan;
- quranapp.db    — ayələrin ərəbcəsi (`app/src/main/assets/db/quranapp.db`).

Çıxış: fasting_seed.sql, fasting_verify.sql, fasting_evidence.json (tətbiqin gözlədiyi formada).

Heç bir hədis mətni əl ilə yazılmır: çıxarış **başlanğıc və son ifadə** ilə hədisin öz mətnindən kəsilir. SQL-də
də mətn yox, mövqe gedir — server `substr(h.text_ar, …)` ilə kəsir, sonra md5 ilə yoxlanır.

Qaydalar (tools/hajj-content/README.md ilə eyni): `{{ }}` / `{ }` işarəsi çıxarışa düşməsin (kart xam göstərir);
hər izah hədisin özünə söykənsin, bab adı dəlil deyil; ərəbcə ilə azərbaycanca eyni rəvayətdən olsun.
"""
import hashlib
import json
import os
import re
import sqlite3
import sys
import unicodedata

HADITH, AZ_QURAN, QURAN_DB, OUT = sys.argv[1:5]
PRINT = '--print' in sys.argv

SURAHS = {2: 'Bəqərə', 97: 'Qədr'}

S = 'sallallahu aleyhi və səlləm'
SA = 'صلي الله عليه وسلم'

# (mövzu, hədis id, az (baş, son[, bundan sonra axtar]), ar (baş, son[, bundan sonra]), sıra)
# son = None → yalnız baş ifadənin özü.
HADITHS = [
    # --- Fərz, niyyət ---
    ('fard', 884, ('İslam beş şey üzərində bina edilmişdir', 'Beyti Həcc etmək'),
     ('ان الاسلام بني علي خمس', 'وحج البيت'), 20),
    ('intention', 6, ('Əməllər yalnız niyyətlərə görədir', 'niyyət etdiyi (şey) vardır'),
     ('انما الاعمال بالنيات', 'ما نوي'), 0),

    # --- Ayın başı və sonu ---
    ('hilal', 895, ('Onu (hilalı) görməklə oruc tutun!', 'Şabanı(n günlərini sayaraq) otuza tamamlayın!'),
     ('صوموا لرويته', 'شعبان ثلاثين', '١٨٠٨'), 0),
    ('hilal', 6546, ('Hilalı görməyincə oruc tutmayın', 'iftar etməyin'),
     ('لا تصوموا حتي تروا الهلال', 'حتي تروه'), 10),
    ('month_days', 899, ('Ay iyirmi doqquzdur (iyirmi doqquz gündür)', None), ('الشهر تسع وعشرون', None), 0),
    ('month_days', 898, ('Biz ummi', 'yazmırıq və hesablamırıq'), ('انا امه اميه', 'ولا نحسب'), 10),
    ('sighting', 900, ('Lakin biz onu şənbə gecəsi görmüşük', f'Rəsulullah {S} bizə belə əmr etmişdir'),
     ('لكن رايناه ليله السبت', f'امرنا رسول الله {SA}'), 0),
    ('no_early', 897, ('Sizdən biriniz əsla bir gün', 'qoy o günü oruc tutsun!'),
     ('لا يتقدمن احدكم', 'فليصم ذلك اليوم'), 0),

    # --- Günün başı və sonu ---
    ('suhur', 901, ('Sahur edin! (Çünki,) həqiqətən də sahurda bərəkət vardır', None),
     ('تسحروا،فان في السحور بركه', None), 0),
    ('suhur', 902, ('Mən əhlim (ailəm) ilə sahur yeməyini', 'çatmağa tələsərdim'),
     ('كنت اتسحر في اهلي', f'مع رسول الله {SA}'), 10),
    ('dawn', 905, ('O halda şübhəsiz ki, sənin yastığın enlidir', 'gecənin qara(n)lığıdır'),
     ('ان كان وسادك', 'من سواد الليل'), 10),
    ('dawn', 903, ('Həqiqətən də Bilal gecə əzan verir', 'əzanını eşidənə kimi yeyin və için', 'Şeybə-9018'),
     ('ان بلالا يوذن بليل', 'ابن ام مكتوم', '٩٠١٨'), 20),
    ('iftar', 906, ('Gecə burdan gəldikdə', 'iftar etmişdir'), ('اذا اقبل الليل من هاهنا', 'فقد افطر الصايم'), 0),
    ('iftar_hurry', 908, ('Fitri (iftarı) tezləşdirdikləri müddətcə', 'davam edəcəklər'),
     ('لا يزال الناس بخير', 'ما عجلوا الفطر'), 0),

    # --- Nə pozur, nə pozmur ---
    ('abstain', 887, ('O, şəhvətini, yeməyini və içməyini yalnız Mənim üçün tərk edir', None),
     ('انما يذر شهوته وطعامه وشرابه من اجلي', None), 0),
    ('forgot', 909, ('Kim unudaraq yesə və ya unudaraq içsə', 'yedirmiş və içirmişdir'),
     ('من اكل ناسيا او شرب ناسيا', 'اطعمه الله وسقاه'), 0),
    ('cloudy', 910, (f'Biz Rəsulullah {S}in zamanında, Ramazanda, buludlu', 'Bu, labüddür'),
     ('افطرنا علي عهد رسول الله', 'وبد من ذاك'), 0),
    ('cloudy', 910, ('Bilmirəm onlar qəza etdilər ya yox', None), ('لا ادري اقضوا ام لا', None), 10),
    ('junub', 912, (f'Rəsulullah {S} cünub olaraq sabahlayar', 'oruc tutardı'),
     (f'ان رسول الله {SA} كان يصبح جنبا', 'ويصوم'), 0),
    ('junub', 1287, ('Mən də (bəzən) cunub olaraq sabahlayıram', 'qüsl edirəm və oruc tuturam'),
     ('وانا اصبح جنبا', 'فاغتسل،واصوم'), 10),
    ('kiss', 916, (f'Rəsulullah {S} oruclu ikən (onu) öpərdi', 'şəhvətinə ən hakim olan idi'),
     (f'كان رسول الله {SA} يقبل وهو صايم', 'املككم لاربه', '١٩٨'), 0),
    ('siwak', 968, ('Əgər ümmətimə məşəqqət vermiş olmasaydım', 'sivakı əmr edərdim'),
     ('لولا ان اشق', 'بالسواك مع الوضوء'), 0),
    ('kaffarah', 933, ('Bir kişi Ramazanda (gündüz vaxtı) qadını ilə yaxınlıq etdi', '(bu barədə) fətva istədi'),
     ('ان رجلا وقع بامراته في رمضان', f'فاستفتي رسول الله {SA}'), 0),
    ('kaffarah', 933, ('Bir kişi Ramazanda (gündüz vaxtı) iftar etdi', 'kəffarə etsin'),
     ('ان رجلا افطر في رمضان', 'ستين مسكينا'), 10),

    # --- Orucda ədəb ---
    ('shield', 888, ('Oruc qalxandır! Sizdən birinizin oruc (tutduğu) günü olsa', 'mən oruclu biriyəm'),
     ('والصيام جنه', 'اني امرو صايم', '١٠٧٠٣'), 0),
    ('lying', 923, ('Kim yalan sözü və onunla əməl etməyi tərk etməsə', 'ehtiyacı yoxdur'),
     ('من لم يدع قول الزور والعمل به،فليس', 'طعامه وشرابه'), 0),
    ('generosity', 894, (f'Rəsulullah {S} insanların ən səxavətlisi idi', 'Quranı tədris edirdi'),
     (f'كان رسول الله {SA} اجود الناس،وكان', 'فيدارسه القران'), 0),
    ('invited', 919, ('Sizdən biriniz oruclu olduğu halda yeməyə çağırılsa', 'desin'),
     ('اذا دعي احدكم الي طعام', 'اني صايم'), 0),
    ('invited', 920, ('Sizdən biriniz (bir yerə) dəvət olunsa', 'yemək yesin'),
     ('اذا دعي احدكم فليجب', 'فليطعم'), 10),
    ('wisal', 924, (f'Rəsulullah {S} visalı nəhy etdi', None), (f'ان رسول الله {SA} نهي عن الوصال', None), 0),
    ('wisal', 6584, ('Visal etməyin. Sizdən kim visal etmək istəsə', 'visal etsin'),
     ('لا تواصلوا', 'حتي السحر'), 10),

    # --- Tutmaya bilənlər ---
    ('travel', 935, ('Sən ixtiyar sahibisən', 'iftar et (oruc tutma)'), ('انت بالخيار', 'فافطر'), 0),
    ('travel', 938, (f'Rəsulullah {S}in əshabı səfərə çıxırdılar', 'ayıblamırdı'),
     (f'ان اصحاب رسول الله {SA}', 'ولا المفطر علي الصايم'), 10),
    ('travel', 937, (f'Rəsulullah {S} Fəth ilində Ramazanda Məkkəyə doğru', 'insanlar da iftar etdilər'),
     (f'ان رسول الله {SA} خرج الي مكه', 'فافطر الناس'), 20),
    ('travel_hard', 939, ('(Bu halda) səfərdə oruc tutmağınız yaxşı əməl deyildir', None),
     ('ليس من البر ان تصوموا في السفر', None), 0),
    ('menses', 930, ('Qadın heyz olanda namaz qılmağı və oruc tutmağı tərk etmirmi?', None),
     ('اليس اذا حاضت لم تصل ولم تصم؟', None), 0),
    ('fidya', 929, (f'Biz Rəsulullah {S}in zamanında Ramazanda kimimiz', 'nazil olana qədər davam etdi'),
     (f'كنا في رمضان علي عهد', 'انزلت هذه الايه'), 10),

    # --- Qəza ---
    ('qada', 928, ('Həqiqətən də mənim Ramazandan (qalan qəza) oruc(um) olurdu', 'tuta bilmirdim'),
     ('ان كان ليكون علي الصيام', 'حتي ياتي شعبان'), 10),
    ('qada', 928, (f'Bizdən birimiz Rəsulullah {S}in zamanında', 'tuta bilmirdi'),
     ('ان كانت احدانا لتفطر', 'حتي ياتي شعبان'), 20),
    ('qada_dead', 7087, ('Anasının üzərində bir ay oruc vardı', 'əvəzinə tutummu?'),
     ('انه كان علي امها', 'افاصومه عنها؟'), 0),
    ('qada_dead', 7087, ('Elə isə Allah azzə və cəllənin borcu ödənməyə daha layiqdir', None),
     ('فدين الله', 'احق ان يقضي'), 10),

    # --- Orucun fəziləti ---
    ('gates', 6536, ('Ramazan ayı daxil olanda', 'şeytanlar zəncirlənir'), ('اذا دخل شهر رمضان', 'وصفدت الشياطين'), 0),
    ('sins', 886, ('Kim Ramazan orucunu iman', 'keçmiş günahları bağışlanar'),
     ('من صام رمضان', 'ما تقدم من ذنبه'), 0),
    ('reward', 888, ('Orucdan başqa (çünki), həqiqətən də o, Mənim üçündür', 'qarşılaşdığı zaman (olan) fərəh', '(Əhməd-9712)'),
     ('الا الصوم', 'وفرحه عند لقاء ربه', '٩٧١٢'), 0),
    ('rayyan', 891, ('Cənnətdə səkkiz qapı vardır', 'heç kim girməz'),
     ('في الجنه ثمانيه ابواب', 'الا الصايمون'), 0),
    ('expiation', 892, ('Kişinin fitnəsi əhlində, malında və qonşusundadır. Ona kəffarə olan (şey isə)', 'sədəqədir'),
     ('فتنه الرجل في اهله وماله وجاره،تكفرها', 'والصدقه', '٤٥٢'), 0),
    ('desire', 893, ('Kim də (bunu) bacarmasa', 'bir sındırandır'),
     ('ومن لم يستطع فعليه بالصوم؛', 'فانه له وجاء', '٥٠٦٥'), 0),

    # --- Son on gün ---
    ('last_ten', 971, (f'Nəbi {S} (Ramazanın) axır on günü girdikdə', 'oyadardı'),
     (f'كان النبي {SA} اذا دخل العشر', 'وايقظ اهله'), 0),
    ('qadr_virtue', 982, ('Kim Qədr gecəsini iman', 'keçmiş günahları bağışlanar'),
     ('ومن قام ليله القدر', 'ما تقدم من ذنبه'), 10),
    ('qadr_when', 6634, ('Qədr gecəsini Ramazanın son on (gecəsinin) təklərində axtarın', None),
     ('تحروا ليله القدر', 'من رمضان'), 0),
    ('qadr_when', 979, ('Onu (Qədr gecəsini Ramazanın son on günündəki)', 'axtarın'),
     ('فالتمسوها في التسع', 'والخمس'), 10),
    ('qadr_when', 981, ('Kim (Qədr gecəsini) axtarırsa, qoy onu (son) on günlükdə axtarsın!', '(üstün) gəlinməsin!'),
     ('من كان ملتمسا', 'علي السبع البواقي'), 20),
    ('qadr_hidden', 979, ('Həqiqətən də mən sizə Qədr gecəsini bildirmək üçün', 'sizin üçün xeyir olsun'),
     ('اني خرجت اخبركم', 'خيرا لكم'), 0),
    ('qadr_27', 977, ('Allah Əbu Abdur-Rahmənə rəhm etsin, o, bununla yalnız', 'iyirmi yeddinci gecədir'),
     ('يرحم الله ابا عبد الرحمن', 'وانها ليله سبع وعشرين'), 0),
    ('qadr_27', 977, ('Günəş o günün sabahında şüası olmadan doğacaq', None),
     ('ان الشمس تطلع', 'ولا شعاع لها', '٢١١٩٣'), 10),
    ('night_prayer', 6635, (f'Rəsulullah {S} qəti əmr etmədən', 'ibadətlə keçirməyə həvəsləndirər'),
     (f'ان رسول الله {SA} كان يرغب', 'بعزيمه'), 0),
    ('night_prayer', 6636, ('Kim Ramazanı iman', 'keçmiş günahları bağışlanar'),
     ('من قام رمضان', 'ما تقدم من ذنبه'), 10),
    ('night_prayer', 740, (f'Rəsulullah {S} Ramazanda və başqasında', 'namaz(ı) qılmırdı'),
     (f'ما كان رسول الله {SA} يزيد', 'احدي عشره ركعه'), 20),
    ('itikaf', 969, (f'Rəsulullah {S} Allah Onu vəfat etdirənədək', 'e’tikafa girdilər'),
     (f'ان النبي {SA} كان يعتكف', 'من بعده'), 0),
    ('itikaf_enter', 972, (f'Rəsulullah {S} e’tikaf etmək istədikdə', 'yerə daxil olardı'),
     (f'كان رسول الله {SA} اذا اراد ان يعتكف', 'يعتكف فيه'), 0),
    ('itikaf_leave', 975, (f'Rəsulullah {S} e’tikafa girdiyi zaman', 'şeylər üçün girərdi'),
     (f'كان رسول الله {SA} اذا اعتكف', 'لحاجه الانسان'), 0),
    ('itikaf_leave', 7520, ('Ramazanın son on (günündə) məsciddə etikafda olan', 'onunla birgə qalxdı'),
     ('انها جاءت رسول الله', 'معها يقلبها'), 10),
    ('itikaf_missed', 972, ('Ramazanın (son) on gününü e’tikafa girmədi', 'on gün e’tikafda qaldı'),
     ('فلم يعتكف العشر من رمضان', 'من شوال'), 0),
    ('itikaf_missed', 6622, (f'Nəbi {S} Ramazanın son on (günündə) etikafa girərdi', 'iyirmi gecə etikafa girdi'),
     (f'ان النبي {SA} كان يعتكف', 'عشرين ليله'), 10),
    ('itikaf_vow', 7082, ('Ömərin üzərində cahiliyyədə (etdiyi)', 'nəzirinə vəfa etməyi əmr etdi'),
     ('كان علي عمر نذر اعتكاف', 'ويفي بنذره'), 0),

    # --- Tutulmayan günlər ---
    ('eid', 965, (f'Rəsulullah {S} iki günün orucunu nəhy etdi', 'Ədha (Qurban bayramı) günü'),
     (f'ان رسول الله {SA} نهي عن صيام يومين', 'ويوم الاضحي'), 0),
    ('eid', 966, ('Allah təala nəzirə vəfanı', 'orucunu nəhy etmişdir'),
     ('امر الله تعالي بوفاء النذر', 'صيام هذا اليوم'), 10),
    ('tashriq', 1132, (f'bu günlər Rəsulullah {S}in bizə oruc tutmağı nəhy edib', 'əmr etdiyi günlərdir'),
     ('فهذه الايام التي كان', 'عن صيامها'), 0),
    ('tashriq', 1131, ('bu günlər yemək və içmək günləridir', None), ('وان هذه الايام ايام اكل وشرب', None), 10),
    ('friday', 962, ('Sizdən biriniz Cümə günü oruc tutmasın!', 'istisnadır'),
     ('لا يصوم احدكم يوم الجمعه', 'او يصوم بعده'), 0),
    ('wife', 940, ('Əri yanında olan qadına, onun (ərinin) izni olmadan oruc tutması halal deyildir', None),
     ('لا يحل للمراه ان تصوم', 'الا باذنه'), 0),

    # --- Könüllü oruc ---
    ('three_days', 951, (f'Dostum {S} mənə üç şeyi tövsiyə etdi;Hər ayda üç gün oruc (tutmaq)', None),
     (f'اوصاني خليلي {SA} بثلاث؛صيام ثلاثه ايام من كل شهر', None, '١١٧٨'), 0),
    ('three_days', 947, ('Həqiqətən də, hər ayda üç gün oruc tutman', 'dəhr orucunun tamamıdır'),
     ('وان بحسبك ان تصوم', 'صيام الدهر كله'), 10),
    ('dawud', 945, ('Orucun Allaha ən sevimlisi Davudun orucudur', 'bir gün iftar edərdi'),
     ('احب الصيام الي الله', 'ويفطر يوما'), 0),
    ('shaban', 943, (f'Rəsulullah {S}in Ramazandan başqa hər hansı bir ayın', 'çox oruc tutduğunu da görmədim'),
     (f'وما رايت رسول الله {SA} استكمل', 'في شعبان'), 0),
    ('ashura', 957, ('Bu, Aşura günüdür', 'iftar etsin'), ('هذا يوم عاشورا', 'فليفطر'), 0),
    ('ashura', 6615, ('Bu, böyük bir gündür, Allah onda Musanı xilas etdi', 'şükr olaraq oruc tutdu'),
     ('هذا يوم عظيم', 'فصامه موسي شكرا'), 10),
    ('ashura_ninth', 956, ('Muhərrəmin (Muhərrəm ayının) hilalını gördükdə', 'oruclu (olaraq) sabahla'),
     ('اذا رايت هلال المحرم', 'التاسع صايما'), 0),
    ('arafah', 959, ('Arəfə günündə bir dəstə insan onun yanında', '(o südü) içdi'),
     ('ان ناسا تماروا عندها', 'بعرفه فشرب'), 0),
    ('arafah', 960, (f'Rəsulullah {S} bu günü oruc tutmamışdır', None),
     (f'ان رسول الله {SA} لم يصم هذا اليوم', None), 10),
    ('ten_days', 1885, ('Günlərdən elə bir gün yoxdur ki, onlarda (edilən) saleh əməl', 'daha sevimli olsun'),
     ('ما من ايام،العمل الصالح', 'من هذه الايام'), 0),
    ('moderation', 947, ('Belə etmə. (Hərdən) oruc tut', '(qonağının) sənin üzərində haqqı vardır'),
     ('فلا تفعل،صم وافطر', 'وان لزورك عليك حقا'), 0),
    ('moderation', 927, ('Əməllərdən gücünüz çatanı yüklənin', None), ('فاكلفوا من الاعمال ما تطيقون', None), 10),
    ('steady', 952, ('Xeyr, Onun əməli davamlı idi', None), ('لا،كان عمله ديمه', None), 0),
    ('guest', 922, ('Sən yeməsən, mən də yeyən deyiləm', 'birlikdə yedi'),
     ('ما انا باكل حتي تاكل', 'فاكل'), 0),
    ('guest', 922, ('Salman doğru söyləmişdir', None), ('صدق سلمان', None), 10),
]

# (mövzu, surə, ayə, son ayə | None, az (baş, son) | None = bütöv, ar (baş, son) | None, sıra)
VERSES = [
    ('fard', 2, 183, None, None, None, 0),
    ('fard', 2, 185, None, ('Odur ki, sizdən kim o aya şahid olsa', 'oruc tutsun'), ('فمن شهد منكم', 'فليصمه'), 10),
    ('dawn', 2, 187, None, ('Fəcr vaxtı ağ sap qara sapdan', 'yeyin, için'), ('وكلوا واشربوا', 'من الفجر'), 0),
    ('night', 2, 187, None, ('Oruc (Ramazan) gecələrində', 'libassınız.'), ('احل لكم ليله الصيام', 'لباس لهن'), 0),
    ('sick_travel', 2, 185, None, ('kim də xəstədirsə, yaxud səfərdədirsə', 'çətinlik istəmir.'),
     ('ومن كان مريضا', 'ولا يريد بكم العسر'), 0),
    ('fidya', 2, 184, None, ('Ona taqəti (gücü, imkanı) yetənlər isə', 'fidyə verməlidirlər.'),
     ('وعلي الذين يطيقونه', 'مسكين'), 0),
    ('qada', 2, 184, None, ('Sizdən kim xəstədirsə', 'başqa günlərdə oruc tutsun.'), ('فمن كان منكم مريضا', 'من ايام اخر'), 0),
    ('qadr_virtue', 97, 1, 5, None, None, 0),
    ('itikaf', 2, 187, None, ('Məscidlərdə etikafda olduğunuz zaman', 'mübaşərət etməyin.'),
     ('ولا تبشروهن', 'في المسجد'), 10),
]


def fold(s):
    """Ərəbcə: hərəkəsiz, hamzəsiz; hər hərfin xam mövqeyi saxlanır (çıxarış xam mətndən kəsilir)."""
    out, idx = [], []
    for i, ch in enumerate(s):
        for c in unicodedata.normalize('NFKD', ch):
            if unicodedata.combining(c) or c in 'ـ\u200f\u200e\u200d\u200c' or '\u06d6' <= c <= '\u06ed':
                continue
            c = {'إ': 'ا', 'أ': 'ا', 'آ': 'ا', 'ٱ': 'ا', 'ى': 'ي', 'ة': 'ه', 'ؤ': 'و', 'ئ': 'ي', 'ٰ': ''}.get(c, c)
            if not c:
                continue
            # Ardıcıl boşluqlar bir boşluqdur; durğudan sonrakı boşluq axtarışı pozmur.
            if c.isspace():
                c = ' '
                if out and out[-1] == ' ':
                    continue
            out.append(c)
            idx.append(i)
    return ''.join(out), idx


def cut_ar(raw, spec, where):
    folded, idx = fold(raw)
    start_key, end_key = fold(spec[0])[0], fold(spec[1])[0] if spec[1] else None
    base = 0
    if len(spec) > 2:
        base = folded.index(fold(spec[2])[0])
    a = folded.find(start_key, base)
    assert a >= 0, f'{where}: ərəbcə başlanğıc tapılmadı: {spec[0]}'
    if end_key is None:
        b = a + len(start_key)
    else:
        e = folded.find(end_key, a)
        assert e >= 0, f'{where}: ərəbcə son tapılmadı: {spec[1]}'
        b = e + len(end_key)
    lo, hi = idx[a], idx[b - 1] + 1
    # Son hərfin hərəkələri və vəqf işarələri çıxarışa daxildir.
    while hi < len(raw) and (unicodedata.combining(raw[hi]) or '\u06d6' <= raw[hi] <= '\u06ed'):
        hi += 1
    return lo, hi


def cut_az(raw, spec, where):
    """İfadələrdəki boşluq istənilən boşluğa uyğundur: tərcümədə qoşa boşluq və sətir sonu çoxdur."""
    def find(phrase, at):
        m = re.compile(r'\s+'.join(map(re.escape, phrase.split()))).search(raw, at)
        assert m, f'{where}: ifadə tapılmadı: {phrase}'
        return m

    first = find(spec[0], raw.index(spec[2]) if len(spec) > 2 else 0)
    last = first if spec[1] is None else find(spec[1], first.start())
    return first.start(), last.end()


def lit(s):
    return "'" + s.replace("'", "''") + "'"


def md5(s):
    return hashlib.md5(s.encode()).hexdigest()


hadiths = {r['id']: r for r in json.load(open(HADITH, encoding='utf-8'))}
az_quran = {(r['c'], r['v']): r['text'] for r in json.load(open(AZ_QURAN, encoding='utf-8'))}
db = sqlite3.connect(f'file:{QURAN_DB}?mode=ro', uri=True)


def verse_ar(surah, ayah):
    """Tətbiqin öz yazılışı (`uthmani`), sondakı ayə nömrəsi olmadan."""
    words = [w for (w,) in db.execute(
        'select w.text from ayah_words w join ayahs a on a.ayah_id = w.ayah_id '
        'where a.surah_no = ? and a.ayah_no = ? and w.script_id = 1 order by w.word_index', (surah, ayah))]
    assert words, (surah, ayah)
    text = ' '.join(words).replace('۞ ', '')
    return re.sub(r'\s*[٠-٩]+\s*$', '', text)


def verse_az(surah, ayah):
    return re.sub(r'^\s*-?\d+\s*[:.]\s*', '', az_quran[(surah, ayah)]).strip()


def source_of(h):
    if h['v'] == 'sr1':
        return f"Səbilur-Rəşad, № {h['hadith_no']}"
    no = re.match(r'[\s_]*(\d+)\.', h['text_az'])[1]
    vol = int(h['v'][1:])
    suffix = {1: 'ci', 2: 'ci', 3: 'cü', 4: 'cü', 5: 'ci', 6: 'cı', 7: 'ci'}[vol]
    return f'Muheymin {vol}-{suffix} cild, № {no}'


rows, hadith_sql, quran_sql = [], [], []

for topic, hid, az, ar, sort_no in HADITHS:
    kind = 'evidence'
    h, where = hadiths[hid], f'{topic}/{hid}'
    raw_az = h['text_az']
    a, b = cut_az(raw_az, az, where)
    c, d = cut_ar(h['text_ar'], ar, where)
    text_az, text_ar = raw_az[a:b], h['text_ar'][c:d]
    assert not re.search(r'[{}]', text_az + text_ar), f'{where}: mötərizə işarəsi çıxarışa düşüb'
    rows.append(dict(topic=topic, kind=kind, source_type='hadith', hadith_id=hid, text_ar=text_ar, text_az=text_az,
                     source=source_of(h), sort_no=sort_no))
    hadith_sql.append(f"  ({lit(topic)}, {lit(kind)}, {hid}, {c + 1}, {d - c}, {a + 1}, {b - a}, {lit(source_of(h))}, {sort_no})")

for topic, surah, first, last, az, ar, sort_no in VERSES:
    where = f'{topic}/{surah}:{first}'
    ayat = range(first, (last or first) + 1)
    full_ar = ' '.join(verse_ar(surah, n) for n in ayat)
    full_az = ' '.join(verse_az(surah, n) for n in ayat)
    a, b = cut_az(full_az, az, where) if az else (0, len(full_az))
    c, d = cut_ar(full_ar, ar, where) if ar else (0, len(full_ar))
    text_az, text_ar = full_az[a:b], full_ar[c:d]
    # Tərcümədəki haşiyə rəqəmi («fəqirlər1») kartda xam görünərdi — belə yerdən keçməyən parça seç.
    assert not re.search(r'[^\W\d_]\d', text_az), f'{where}: haşiyə rəqəmi: {text_az}'
    label = f"{SURAHS[surah]} {surah}:{first}" + (f'-{last}' if last else '')
    rows.append(dict(topic=topic, kind='evidence', source_type='quran', chapter_no=surah, verse_no=first, verse_end=last,
                     text_ar=text_ar, text_az=text_az, source=label, sort_no=sort_no))
    quran_sql.append(f"  ({lit(topic)}, 'evidence', {surah}, {first}, {last or 'null'}, {lit(text_ar)}, {lit(text_az)}, {lit(label)}, {sort_no})")

rows.sort(key=lambda r: (r['topic'], r['sort_no']))
keys = [(r['topic'], md5(r['text_ar']), r.get('hadith_id'), r.get('chapter_no'), r.get('verse_no')) for r in rows]
assert len(set(keys)) == len(keys), 'təkrar sətir'

os.makedirs(OUT, exist_ok=True)
with open(f'{OUT}/fasting_seed.sql', 'w', encoding='utf-8') as f:
    f.write('-- tools/fasting-content/evidence.py yaradıb. Hədis çıxarışı server tərəfdə kəsilir (mövqe + uzunluq).\n')
    f.write('insert into public.fasting_evidence (topic, kind, source_type, hadith_id, text_ar, text_az, source, sort_no)\n'
            "select v.topic, v.kind, 'hadith', h.id, substr(h.text_ar, v.ar_at, v.ar_len), substr(h.text_az, v.az_at, v.az_len),\n"
            '       v.source, v.sort_no\nfrom (values\n')
    f.write(',\n'.join(hadith_sql))
    f.write('\n) as v(topic, kind, hadith_id, ar_at, ar_len, az_at, az_len, source, sort_no)\n'
            'join public.hadith h on h.id = v.hadith_id\non conflict do nothing;\n\n')
    f.write('insert into public.fasting_evidence (topic, kind, source_type, chapter_no, verse_no, verse_end, text_ar, text_az, source, sort_no)\n'
            "select v.topic, v.kind, 'quran', v.chapter_no, v.verse_no, v.verse_end::integer, v.text_ar, v.text_az, v.source, v.sort_no\n"
            'from (values\n')
    f.write(',\n'.join(quran_sql))
    f.write('\n) as v(topic, kind, chapter_no, verse_no, verse_end, text_ar, text_az, source, sort_no)\non conflict do nothing;\n')

with open(f'{OUT}/fasting_verify.sql', 'w', encoding='utf-8') as f:
    f.write('-- Bazadakı hər sətir generatorun kəsdiyi ilə eynidirmi (md5).\nwith expected(topic, source, sort_no, ar, az) as (values\n')
    f.write(',\n'.join(f"  ({lit(r['topic'])}, {lit(r['source'])}, {r['sort_no']}, {lit(md5(r['text_ar']))}, {lit(md5(r['text_az']))})" for r in rows))
    f.write('\n)\nselect count(*) as gozlenilen, count(z.id) as tapilan,\n'
            '       count(*) filter (where md5(z.text_ar) = e.ar and md5(z.text_az) = e.az) as eyni,\n'
            '       (select count(*) from public.fasting_evidence) as cedvelde\n'
            'from expected e\nleft join public.fasting_evidence z on z.topic = e.topic and z.source = e.source and z.sort_no = e.sort_no;\n')

with open(f'{OUT}/fasting_evidence.json', 'w', encoding='utf-8') as f:
    json.dump([dict(id=i + 1, **r) for i, r in enumerate(rows)], f, ensure_ascii=False, indent=1)

if PRINT:
    for r in rows:
        print(f"\n[{r['topic']}/{r['sort_no']}] {r['source']} ({r['kind']})\n  AZ: {re.sub(chr(92) + 's+', ' ', r['text_az'])}\n  AR: {re.sub(chr(92) + 's+', ' ', r['text_ar'])}")
print(f'\n{len(rows)} sətir, {len({r["topic"] for r in rows})} mövzu')
