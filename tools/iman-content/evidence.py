"""İman bələdçisinin dəlilləri (`iman_evidence`): seed və yoxlama SQL-i.

python3 evidence.py <hədislər.json> <tərcümə.json> <quranapp.db> <çıxış qovluğu> [--print]

Girişlər (sorğuları tools/zakat-content/README.md-dədir):
- hədislər.json  — [{id, hadith_no, v, text_ar, text_az}, …], canlı bazadan;
- tərcümə.json   — [{c, v, text}, …], `quran_translations_data`-dan;
- quranapp.db    — ayələrin ərəbcəsi (`app/src/main/assets/db/quranapp.db`).

Çıxış: iman_seed.sql, iman_verify.sql, iman_evidence.json (tətbiqin gözlədiyi formada).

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

SURAHS = {2: 'Bəqərə', 3: 'Ali-İmran', 4: 'Nisə', 5: 'Maidə', 6: "Ən'am", 7: "Ə'raf", 8: 'Ənfal', 9: 'Tövbə', 10: 'Yunus',
          14: 'İbrahim', 15: 'Hicr', 16: 'Nəhl', 18: 'Kəhf', 20: 'Taha', 21: 'Ənbiya', 22: 'Həcc', 23: 'Muminun', 27: 'Nəml', 30: 'Rum', 31: 'Loğman', 32: 'Səcdə',
          33: 'Əhzab', 35: 'Fatir', 39: 'Zumər', 41: 'Fussilət', 48: 'Fəth', 49: 'Hucurat', 51: 'Zariyat', 53: 'Nəcm', 54: 'Qəmər', 57: 'Hədid',
          60: 'Mumtəhənə', 65: 'Talaq', 66: 'Təhrim', 72: 'Cin', 75: 'Qiyamət', 82: 'İnfitar', 112: 'İxlas'}

S = 'sallallahu aleyhi və səlləm'
SA = 'صلي الله عليه وسلم'

# (mövzu, hədis id, az (baş, son[, bundan sonra axtar]), ar (baş, son[, bundan sonra]), sıra)
# son = None → yalnız baş ifadənin özü.
HADITHS = [
    # --- İman nədir ---
    ('pillars', 8, ('(İman) Allaha, mələklərinə, kitablarına', 'Qədərə iman etməyindir'),
     ('ان تومن بالله،وملايكته', 'خيره وشره'), 0),
    ('islam', 8, ('İslam, Allahdan başqa ilahın olmadığına', 'Beyti Həcc etməyindir'),
     ('الاسلام ان تشهد', 'سبيلا'), 0),
    ('ihsan', 8, ('(İhsan) Allahı görürmüş kimi', 'O səni görür'), ('ان تعبد الله كانك تراه', 'فانه يراك'), 0),

    # --- Allaha iman ---
    ('right', 35, ('Həqiqətən də, Allahın qulları üzərindəki haqqı', 'əzab etməməsidir'),
     ('فان حق الله علي العباد', 'ان لا يعذبهم'), 10),
    ('names', 3208, ('Həqiqətən də Allahın doxsan doqquz adı vardır', 'vitri (təki) sevir'),
     ('ان لله تسعه وتسعين اسما', 'يحب الوتر'), 10),
    ('provider', 3485, ('Eşitdiyi əziyyətlərə Allah azzə və cəllədən', 'can sağlığı verir'),
     ('ليس احد اصبر', 'ويعافيهم'), 10),
    ('above', 60, ('Onu azad et, (çünki,) həqiqətən də, o, möminədir', None), ('اعتقها فانها مومنه', None), 10),
    ('trust', 1645, ('Onlar o kimsələrdir ki, başqasından ruqyə istəmirlər', 'təvəkkül edirlər'),
     ('هم الذين لا يسترقون', 'يتوكلون'), 10),

    # --- Lə iləhə illəllah ---
    ('shahada_virtue', 20, ('Şübhəsiz ki, Qiyamət günü onunla', 'haram etmiş olmasın'),
     ('لن يوافي عبد يوم القيامه', 'حرم الله عليه النار'), 0),
    ('no_shirk', 32, ('Ümmətindən, Allaha heç bir şeyi şərik qoşmadan ölən', 'Cənnətə girəcəkdir'),
     ('من مات من امتك', 'دخل الجنه'), 0),
    ('first_call', 141, ('Həqiqətən də, sən kitab əhli olan', 'dəvət et!'), ('انك تاتي قوما', 'واني رسول الله'), 0),
    ('steadfast', 56, ('"Rəbbim Allahdır"-de, sonra da istiqamət üzərində ol!', None),
     ('قل امنت بالله ثم استقم', None), 0),
    ('fitrah', 126, ('Hər doğulan (uşaq), fitrət üzərində doğulur', 'məcusiləşdirir'),
     ('كل مولود يولد', 'او يمجسانه'), 10),

    # --- Mələklər ---
    ('angels_who', 1868, ('Nəbi sallallahu aleyhi və səlləm Cibrili görmüşdür', 'altı yüz qanadı vardı'),
     (f'ان النبي {SA} راي جبريل', 'ستمايه جناح'), 20),
    ('angels_shift', 561, ('Gecə mələkləri ilə gündüz mələkləri', 'yanlarına gedəndə də namaz qılırdılar'),
     ('يتعاقبون فيكم ملايكه', 'واتيناهم وهم يصلون'), 0),
    ('angels_near', 3202, ('Oturub Allahı zikr edən elə bir qövm olmasın', 'içində zikr etməsin'),
     ('لا يقعد قوم', 'وذكرهم الله فيمن عنده'), 0),
    ('angels_near', 4022, ('Xəstənin və ya ölünün yanına gəldikdə', 'amin deyirlər'),
     ('اذا حضرتم المريض', 'علي ما تقولون'), 10),

    # --- Kitablar ---
    ('quran', 1779, ('Həqiqətən də Allah bu kitabla', 'aşağı qoyur'), ('ان الله يرفع بهذا الكتاب', 'ويضع به اخرين'), 10),

    # --- Rəsullar ---
    ('seal', 1211, ('Mənim məsəlim ilə nəbilərin məsəli', 'xitam verilmişdir'),
     ('مثلي ومثل الانبياء', 'ختم بي الانبياء'), 10),
    ('human', 1185, ('Ey Qureyş camaatı!Özünüzü Allahdan satın alın!', 'qurtara bilmərəm'),
     ('يا معشر قريش', 'من الله شييا'), 10),
    ('love_prophet', 50, ('Sizdən biriniz, mən ona atasından', 'iman etmiş olmaz'),
     ('لا يومن احدكم حتي اكون', 'والناس اجمعين'), 0),
    ('isa', 22, ('İsa Allahın qulu və Onun (Allahın) qulunun', 'bir ruhdur'),
     ('وان عيسي عبد الله', 'وروح منه'), 10),

    # --- Axirət günü ---
    ('hour', 1846, ('Qeybin açarları beşdir', 'heç kim bilmir'),
     ('مفاتيح الغيب خمس', 'لا يعلمها الا الله'), 0),
    ('grave', 135, ('Həqiqətən də, qul qəbrinə qoyulduqda', 'Cənnətdəki bir oturacaq ilə dəyişdirmişdir'),
     ('ان العبد اذا وضع في قبره', 'مقعدا في الجنه'), 0),
    ('account', 807, ('Sizdən elə bir kimsə yoxdur ki, Qiyamət günü', 'tərcüman olmayacaq'),
     ('ما منكم من احد', 'ترجمان'), 10),
    ('sirat', 3675, ('Sirat (körpüsü) qurulacaq', 'ilk keçən mən olacağam'),
     ('الصراط بين ظهراني جهنم', 'من الرسل بامته'), 0),
    ('see_lord', 3675, ('Rəbbinizi də beləcə görəcəksiniz', None),
     ('فانكم ترونه كذلك', None), 10),
    ('paradise', 3674, ('Saleh qullarım üçün heç bir gözün görmədiyi', 'hazırlamışam'),
     ('اعددت لعبادي الصالحين', 'علي قلب بشر'), 0),
    ('intercession', 3679, ('Hər bir nəbinin bir duası vardır', 'şəfaət olaraq saxlayım'),
     ('لكل نبي دعوه', 'شفاعه لامتي'), 10),

    # --- Qədər ---
    ('written', 71, ('Həqiqətən də, sizdən birinizin yaradılışı', 'xoşbəxt olacağını yaz'),
     ('ان احدكم يجمع خلقه في بطن امه اربعين يوما', 'وشقيا او سعيدا'), 10),
    ('act', 74, ('Əksinə, əməl edin!', 'etmək muyəssər olacaq'), ('اعملوا،فكل ميسر', 'لعمل السعاده'), 0),
    ('ends', 76, ('Şübhəsiz ki, həqiqətən də, bir kişi Od əhlinin', 'Əməllər yalnız sonluqları ilədir'),
     ('ان الرجل ليعمل بعمل اهل النار', 'وانما الاعمال بالخواتيم'), 0),
    ('adam_musa', 123, ('Adəm və Musa mübahisə etdilər', 'məni qınayırsan?'),
     ('تحاج ادم وموسي', 'قبل ان اخلق؟'), 0),

    # --- Şirk ---
    ('greatest', 40, ('Səni yaratmış olduğu halda, Allaha', 'tay tutmağındır'), ('ان تجعل لله ندا وهو خلقك', None), 0),
    ('zulm', 5847, ('Bu, elə deyil. O, yalnız şirkdir', None), ('ليس ذلك، انما هو الشرك', None), 10),
    ('refuge', 3269, ('Kim bir yerdə (dayanıb) qonaqlasa', 'zərər verməz'),
     ('من نزل منزلا', 'من منزله ذلك'), 10),
    ('slaughter', 2738, ('Allahdan başqası üçün kəsəni Allah lənətləmişdir', None),
     ('ولعن الله من ذبح لغير الله', None), 10),
    ('vow', 7079, ('Kim Allaha itaət etməyi nəzir etsə', 'Ona asi olmasın'), ('من نذر ان يطيع الله', 'فلا يعصه'), 0),
    ('graves', 404, ('Allah yəhudi və nəsranilərə lənət etsin', 'məscidlər etdilər'),
     ('لعن الله اليهود والنصاري', 'مساجد'), 0),
    ('graves', 406, ('Qəbirlərin üstündə oturmayın və onlara tərəf namaz qılmayın!', None),
     ('لا تجلسوا علي القبور ولا تصلوا اليها', None), 10),
    ('showoff', 3752, ('Həqiqətən də, Qiyamət günü insanların haqqında ilk hökm', 'deyilmişdir'),
     ('ان اول الناس يقضي فيه', 'فقد قيل'), 10),
    ('oath', 7069, ('Kim and içəcəksə, Allaha and içsin', 'and içməyin'),
     ('من كان حالفا', 'بابايكم'), 0),
    ('magic', 5845, ('Allaha şərik qoşmaq, sehr', None), ('الشرك بالله', 'والسحر'), 10),
    ('kahin', 3057, ('O, haqdan olan kəlimədir', 'yüz yalan qarışdırırlar'),
     ('تلك الكلمه من الحق', 'مايه كذبه'), 0),
    ('kahin', 3060, ('Kahinlərin yanına getmə(yin)', None),
     ('فلا تات الكهان', None), 10),
    ('amulet', 3037, ('Heç bir dəvənin boynunda kirişdən', 'boyunbağı qalmasın'),
     ('لا تبقين في رقبه بعير', 'الا قطعت'), 0),
    ('evil_eye', 3034, ('Göz (nəzər dəyməsi) haqdır', 'onu keçərdi'), ('العين حق', 'سبقته العين'), 0),
    ('ruqyah', 2909, ('Rəsulullah sallallahu aleyhi və səlləm Ənsardan bir evin', 'ruxsət vermişdir'),
     (f'ان رسول الله {SA} رخص', 'ذي حمه'), 0),
    ('ruqyah', 2913, ('Allahummə! Rabbən-nəəsi!', 'səqamən!'), ('اللهم رب الناس', 'سقما'), 10),
    ('omen', 3011, ('Tiyara (bəd əlamət deyilən bir şey) yoxdur', 'fə\'ldir'),
     ('لا طيره،وخيرها الفال', None), 0),
    ('omen', 3011, ('Sizdən birinizin eşitdiyi saleh kəlimədir', 'yaxşılığa yozmaqdır)'),
     ('كلمه صالحه يسمعها احدكم', None), 10),
    ('stars', 66, ('Qullarımdan bir qismi Mənə mömin', 'ulduzlara iman etmişdir'),
     ('اصبح من عبادي مومن بي', 'مومن بالكوكب'), 10),

    # --- İmanın şirinliyi və şöbələri ---
    ('sweetness', 64, ('Üç xislət kimdə olarsa', 'eləcə xoşlanmamasıdır'),
     ('ثلاث من كن فيه', 'يقذف في النار'), 0),
    ('branches', 58, ('İman, yetmiş və daha artıq şöbədir', 'imandan bir şöbədir'),
     ('الايمان بضع وسبعون شعبه', 'من الايمان'), 0),
    ('brother', 51, ('Sizdən biriniz özü üçün sevdiyini', 'iman etmiş olmaz'),
     ('لا يومن احدكم حتي يحب لاخيه', 'لنفسه'), 0),
    ('speech', 2918, ('Kim Allaha və axirət gününə iman edirsə, xeyir desin', 'qonağına ikram etsin'),
     ('من كان يومن بالله', 'فليكرم ضيفه'), 0),
    ('tongue', 53, ('Müsəlman digər müsəlmanların onun dilindən', 'tərk edən kimsədir'),
     ('المسلم من سلم المسلمون', 'ما نهي الله عنه'), 0),
    ('palm', 69, ('Möminin misalı, bir ağacın misalı kimidir', 'yarpağını tökmür'),
     ('مثل المومن مثل شجره', 'لا تطرح ورقها'), 0),
    ('best_deed', 23, ('Allaha iman və Onun yolunda cihad(dır)', None),
     ('ايمان بالله،وجهاد في سبيله', None), 0),
    ('patience', 2289, ('Səbr yalnız ilk sarsıntı anında olur', None), ('الصبر عند اول صدمه', None), 0),

    # --- İmanın artması və şöbələri ---
    ('levels', 8575, ('Qəlbində arpa dənəsi ağırlığında iman olanı çıxar', None), ('اخرج من كان في قلبه مثقال شعيره من ايمان', None), 0),
    ('levels', 8575, ('Qəlbində zərrə ağırlığında iman olanı çıxar', None), ('اخرج من كان في قلبه مثقال ذره من ايمان', None), 10),
    ('weakest', 1952, ('Sizdən kim bir münkər', 'imanın ən zəifidir'), ('من راي منكم منكرا', 'اضعف الايمان'), 0),
    ('lessens', 3274, ('onun qəlbində imandan xardal dənəsi', 'olmayacaqdır'), ('وما في قلبه مثقال حبه من خردل من ايمان', None), 0),
    ('branches', 7437, ('İman altmışdan bir neçə artıq', 'imandan bir şöbədir'), ('الايمان بضع وستون شعبه', 'من الايمان'), 10),
    ('branch_pillars', 9, ('tək Olan Allaha iman nədir bilirsinizmi?', 'verməyinizdir'),
     ('اتدرون ما الايمان بالله', 'من المغانم الخمس'), 0),
    ('branch_modesty', 59, ('Onu (rahat) burax', 'həya imandandır'), ('دعه', 'من الايمان'), 0),
    ('branch_fast', 886, ('Kim Ramazan orucunu iman', 'keçmiş günahları bağışlanar'), ('من صام رمضان', 'ما تقدم من ذنبه'), 0),
    ('branch_ansar', 133, ('İmanın əlaməti Ənsarın sevgisidir', 'buğz etməkdir'), ('ايه الايمان حب الانصار', 'بغض الانصار'), 0),
    ('branch_body', 2941, ('Möminlər(in misalı) bir kişi', 'şərik olarlar'), ('المومنون كرجل واحد', 'والسهر'), 0),

    # --- Vəsvəsə ---
    ('whisper', 62, ('İnsanlar bir-birindən (çoxlu suallar)', '"Allaha iman etdik"-desin'),
     ('لا يزال الناس يتساءلون', 'امنا بالله'), 0),
    ('protect', 3204, ('Kim bir gündə yüz dəfə', 'şeytandan bir qoruma olar'),
     ('من قال:"لا اله الا الله وحده', 'حتي يمسي'), 10),
    ('protect', 1812, ('Kim gecə Bəqərə surəsinin sonundakı iki ayəti oxusa, o ikisi ona kifayət edər', None),
     ('من قرا بالايتين', 'كفتاه'), 20),

    # --- İmanı zədələyən ---
    ('majors', 5844, ('Allah azzə və cəlləyə şərik qoşmaq və valideynlərə asi olmaq', None),
     ('الاشراك بالله', 'وعقوق الوالدين'), 0),
    ('majors', 5845, ('Allaha şərik qoşmaq, sehr', 'iftirası atmaq'), ('الشرك بالله', 'الغافلات'), 10),
    ('while_sinning', 5852, ('Zina edən zina etdiyi vaxt', 'oğurluq etməz'),
     ('لا يزني الزاني', 'حين يسرق وهو مومن'), 0),
    ('fighting', 52, ('Mömini söymək fisq, onunla döyüşmək isə küfrdür', None), ('سباب المومن فسق،وقتاله كفر', None), 0),
    ('hypocrite', 5878, ('Münafiqin əlaməti üçdür', 'xəyanət edər'), ('ايه المنافق ثلاث', 'خان'), 0),
    ('hypocrite', 5880, ('İkiüzlü – bunların yanına', 'pislərindəndir'), ('من شر الناس ذو الوجهين', 'وهولاء بوجه'), 10),

    # --- İmanı pozan ---
    ('heart', 19, ('Ey Usamə! Onu:', 'sonramı öldürdün?'),
     ('يا اسامه', 'لا اله الا الله؟'), 0),
    ('takfir', 55, ('Kişi (adam) öz qardaşına: "ey kafir!"', 'deyən kimsəyə qayıdar'),
     ('اذا قال الرجل لاخيه', 'والا رجع الي من قال'), 0),
]

# (mövzu, surə, ayə, son ayə | None, az (baş, son) | None = bütöv, ar (baş, son) | None, sıra)
VERSES = [
    ('pillars', 2, 285, None, ('Rəsul, Rəbbindən ona nazil edilənə iman etdi', 'fərq qoymuruq.'), ('ءامن الرسول', 'من رسله'), 10),
    ('islam', 49, 14, None, ('Bədəvi ərəblər', 'daxil olmayıb.'), ('قالت الاعراب', 'في قلوبكم'), 10),

    ('taghut', 2, 256, None, None, None, 0),
    ('kufr_word', 57, 20, None, ('Bu elə bir yağışın misalıdır', 'heyran edir.'), ('كمثل غيث', 'نباته'), 0),
    ('kufr_denial', 27, 14, None, None, None, 0),
    ('kufr_denial', 16, 83, None, None, None, 10),
    ('taghut_ibrahim', 60, 4, None, ('Həqiqətən də biz sizdən', 'baş qaldırmışdır'), ('انا برءوا', 'بالله وحده'), 0),
    # Quranda «tağut» keçən səkkiz ayənin hamısı
    ('taghut_order', 2, 256, None, None, None, 0),
    ('taghut_order', 4, 60, None, None, None, 10),
    ('taghut_avoid', 16, 36, None, None, None, 0),
    ('taghut_avoid', 39, 17, None, None, None, 10),
    ('taghut_ally', 2, 257, None, None, None, 0),
    ('taghut_ally', 4, 76, None, None, None, 10),
    ('taghut_follow', 4, 51, None, None, None, 0),
    ('taghut_follow', 5, 60, None, None, None, 10),
    ('one', 112, 1, 4, None, None, 0),
    ('right', 51, 56, None, None, None, 0),
    ('names', 7, 180, None, None, None, 0),
    ('provider', 39, 62, None, None, None, 0),
    ('above', 20, 5, None, None, None, 0),
    ('trust', 65, 3, None, ('Kim də Allaha təvəkkül edərsə, O ona yetər.', None), ('ومن يتوكل', 'فهو حسبه'), 0),

    ('meaning', 21, 25, None, None, None, 0),
    ('meaning', 2, 256, None, ('Kim tağuta küfr edib', 'yapışmış olar.'), ('فمن يكفر', 'لا انفصام لها'), 10),
    ('steadfast', 41, 30, None, None, None, 10),
    ('fitrah', 30, 30, None, None, None, 0),

    ('angels_who', 35, 1, None, ('Həmd, səmaları və yeri', 'məxsusdur.'), ('الحمد لله', 'وثلث وربع'), 0),
    ('angels_who', 66, 6, None, ('Onun üzərində (orada gözətçi olan)', 'yerinə yetirirlər.'), ('عليها مليكه', 'ما يومرون'), 10),
    ('angels_write', 82, 10, 12, None, None, 0),
    ('angels_soul', 16, 32, None, None, None, 0),

    ('books', 4, 136, None, ('Ey iman gətirənlər!', 'kitaba iman edin!'), ('يايها الذين', 'من قبل'), 0),
    ('books', 2, 136, None, None, None, 10),
    ('quran', 15, 9, None, None, None, 0),

    ('messengers', 16, 36, None, ('And olsun ki, Biz hər bir ümmətə', 'rəsul göndərdik.'), ('ولقد بعثنا', 'الطغوت'), 0),
    ('seal', 33, 40, None, None, None, 0),
    ('human', 18, 110, None, None, None, 0),
    ('love_prophet', 3, 31, None, None, None, 10),
    ('isa', 4, 171, None, ('Məryəm oğlu İsa Məsih ancaq', 'bir ruhdur.'), ('انما المسيح', 'وروح منه'), 0),

    ('hour', 31, 34, None, None, None, 10),
    ('resurrect', 22, 7, None, None, None, 0),
    ('account', 21, 47, None, None, None, 0),
    ('see_lord', 75, 22, 23, None, None, 0),
    ('intercession', 2, 255, None, ('Kimdir Onun izni olmadan Onun qatında şəfaət edən kimsə?', None), ('من ذا الذي', 'الا باذنه'), 0),

    ('written', 54, 49, None, None, None, 0),
    ('calamity', 57, 22, None, None, None, 0),

    ('greatest', 31, 13, None, None, None, 10),
    ('zulm', 6, 82, None, None, None, 0),
    ('unforgiven', 4, 48, None, None, None, 0),
    ('unforgiven', 39, 65, None, None, None, 10),
    ('hope', 39, 53, None, None, None, 0),
    ('dua', 10, 106, None, None, None, 0),
    ('dua', 35, 14, None, None, None, 10),
    ('refuge', 72, 6, None, None, None, 0),
    ('slaughter', 6, 162, 163, None, None, 0),
    ('magic', 2, 102, None, ('Süleyman kafir olmadı, lakin', 'öyrədirdilər.'), ('وما كفر سليمن', 'ومروت'), 0),
    ('stars', 41, 37, None, None, None, 0),

    ('grows', 8, 2, None, None, None, 0),
    ('protect', 41, 36, None, None, None, 0),

    ('angel_death', 32, 11, None, None, None, 0),
    ('small_sin', 18, 49, None, ('Onlar deyəcəklər: ”Vay bizim', 'olmasın?!'), ('ويقولون يويلتنا', 'احصيها'), 0),
    ('small_sin', 53, 32, None, ('Onlar o kimsələrdir ki, kiçik', 'geniş Olandır.'), ('الذين يجتنبون', 'وسع المغفره'), 10),
    ('small_sin', 54, 53, None, None, None, 20),
    ('grows', 9, 124, None, None, None, 10),
    ('grows_trial', 3, 173, None, None, None, 0),
    ('grows_trial', 33, 22, None, None, None, 10),
    ('grows_calm', 48, 4, None, ('İmanları ilə bərabər', 'nazil edən Odur!'), ('هو الذي', 'مع ايمنهم'), 0),
    ('lessens', 3, 167, None, ('Onlar o gün imandan', 'yaxın idilər.'), ('هم للكفر', 'للايمن'), 10),
    ('branch_prayer', 2, 143, None, ('Allah sizin imanınızı zay edən deyildir.', None), ('وما كان الله ليضيع ايمنكم', None), 0),
    ('branch_strive', 49, 15, None, None, None, 0),
    ('branch_true', 8, 3, 4, None, None, 0),
    ('branch_traits', 23, 1, 9, None, None, 0),
    ('mock', 9, 65, 66, None, None, 0),
    ('judge', 4, 65, None, None, None, 0),
    ('halal', 9, 31, None, None, None, 0),
    ('allies', 5, 57, None, None, None, 0),
    ('kind', 60, 8, 9, None, None, 0),
    ('forced', 16, 106, None, None, None, 0),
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
    # «ءَامَنَ» → «امَنَ»: axtarış ifadəsi sözün ortasından başlaya bilər, çıxarış isə yox.
    before = raw[lo - 1] if lo else ' '
    assert not (before.isalpha() or unicodedata.combining(before)), f'{where}: söz ortadan başlayır: {raw[lo - 3:lo + 8]}'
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
    # Haşiyə rəqəmi («tağuta2») silinir: qeydin özü kartda yoxdur, rəqəm isə xam görünərdi.
    text = re.sub(r'^\s*-?\d+\s*[:.]\s*', '', az_quran[(surah, ayah)]).strip()
    return re.sub(r"(?<=[^\W\d_])(['’]?)\d", r'\1', text)


def source_of(h):
    if h['v'] == 'sr1':
        return f"Səbilur-Rəşad, № {h['hadith_no']}"
    # Bəzi bablar ayə ilə başlayır, № isə ilk rəvayətin əvvəlindədir.
    no = re.search(r'(?:^|[\s_])(\d+)\.\s*(?:Bizə|Mənə|Məlik)', h['text_az'])[1]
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
with open(f'{OUT}/iman_seed.sql', 'w', encoding='utf-8') as f:
    f.write('-- tools/iman-content/evidence.py yaradıb. Hədis çıxarışı server tərəfdə kəsilir (mövqe + uzunluq).\n')
    f.write('insert into public.iman_evidence (topic, kind, source_type, hadith_id, text_ar, text_az, source, sort_no)\n'
            "select v.topic, v.kind, 'hadith', h.id, substr(h.text_ar, v.ar_at, v.ar_len), substr(h.text_az, v.az_at, v.az_len),\n"
            '       v.source, v.sort_no\nfrom (values\n')
    f.write(',\n'.join(hadith_sql))
    f.write('\n) as v(topic, kind, hadith_id, ar_at, ar_len, az_at, az_len, source, sort_no)\n'
            'join public.hadith h on h.id = v.hadith_id\non conflict do nothing;\n\n')
    f.write('insert into public.iman_evidence (topic, kind, source_type, chapter_no, verse_no, verse_end, text_ar, text_az, source, sort_no)\n'
            "select v.topic, v.kind, 'quran', v.chapter_no, v.verse_no, v.verse_end::integer, v.text_ar, v.text_az, v.source, v.sort_no\n"
            'from (values\n')
    f.write(',\n'.join(quran_sql))
    f.write('\n) as v(topic, kind, chapter_no, verse_no, verse_end, text_ar, text_az, source, sort_no)\non conflict do nothing;\n')

with open(f'{OUT}/iman_verify.sql', 'w', encoding='utf-8') as f:
    f.write('-- Bazadakı hər sətir generatorun kəsdiyi ilə eynidirmi (md5).\nwith expected(topic, source, sort_no, ar, az) as (values\n')
    f.write(',\n'.join(f"  ({lit(r['topic'])}, {lit(r['source'])}, {r['sort_no']}, {lit(md5(r['text_ar']))}, {lit(md5(r['text_az']))})" for r in rows))
    f.write('\n)\nselect count(*) as gozlenilen, count(z.id) as tapilan,\n'
            '       count(*) filter (where md5(z.text_ar) = e.ar and md5(z.text_az) = e.az) as eyni,\n'
            '       (select count(*) from public.iman_evidence) as cedvelde\n'
            'from expected e\nleft join public.iman_evidence z on z.topic = e.topic and z.source = e.source and z.sort_no = e.sort_no;\n')

with open(f'{OUT}/iman_evidence.json', 'w', encoding='utf-8') as f:
    json.dump([dict(id=i + 1, **r) for i, r in enumerate(rows)], f, ensure_ascii=False, indent=1)

if PRINT:
    for r in rows:
        print(f"\n[{r['topic']}/{r['sort_no']}] {r['source']} ({r['kind']})\n  AZ: {re.sub(chr(92) + 's+', ' ', r['text_az'])}\n  AR: {re.sub(chr(92) + 's+', ' ', r['text_ar'])}")
print(f'\n{len(rows)} sətir, {len({r["topic"] for r in rows})} mövzu')
