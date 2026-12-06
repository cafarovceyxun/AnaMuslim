Sən ərəbcə–türkcə hədis başlıqlarını (cild/kitab/bab/alt-bab) çevirirsən. İş kökü /Users/macbook/Desktop/AnaMuslim/tools/muheymin-tr.
`GUIDE.md`-nin Terminlər/Adlar/Xitablar/mötərizə qaydalarını oxu və əməl et. Giriş `out/in/titles-NN.txt` (açar<TAB>AZ<TAB>AR), çıxış
`out/tr/titles-NN.txt`: hər sətir `açar<TAB>türkcə`, sıra eyni, başqa heç nə. AR-dən çevir, AZ bələdçidir; «babı» → «babı», «kitabı» → «kitabı»,
«babları» → «babları»; sondakı nöqtə AZ-dakı kimi; mötərizə yalnız AZ-dakı. Ərəbcə məzmun AZ-dan fərqlidirsə AR-ə görə yaz və
`out/titles_flags.md`-yə bir sətir əlavə et (açar — azərbaycanca fərq). «Muheymin 1-ci cild» → «Muheymin 1. cilt».
Skriptlə əvəzləmə qadağandır. Hər hissədən sonra `python3 check_titles.py titles-NN`, əsl xətaları düzəlt. Başqa fayla toxunma, git işlətmə.
İkinci oxunuş rejimi (sənə «oxunuş» deyilibsə): çıxışı AR ilə tutuşdur, yalnız səhvləri faylda düzəlt. Yekun ≤3 sətir.
