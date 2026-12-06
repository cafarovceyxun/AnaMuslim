#!/usr/bin/env python3
"""Muheymin türkcə tərcüməsi: bütün problemlər bir HTML faylında.
python3 build_problems.py <muheymin-tr qovluğu> <gemini json> <çıxış html>"""
import sys, json, glob, re, html, datetime, collections
from pathlib import Path

root, gem_path, out_path = Path(sys.argv[1]), Path(sys.argv[2]), Path(sys.argv[3])
sys.path.insert(0, str(root))
from lib import load, parse, clean  # noqa: E402

src = load()
V = {x["slug"]: x for x in src["volumes"]}
B = {x["slug"]: x for x in src["books"]}
C = {x["slug"]: x for x in src["chapters"]}
H = {h["id"]: h for h in src["hadiths"]}
rev = set((root / "out" / "reviewed.txt").read_text().split())
plan = json.loads((root / "out" / "plan.json").read_text())
part_of = {i: n for n, ids in plan.items() for i in ids}


def meta(i):
    h = H[i]; c = C[h["chapter_slug"]]; b = B[c["book_slug"]]
    m = re.match(r"-?\s*(\d+)\s*[.\-]", clean(h["text_az"]))
    return {"vol": int(b["volume_slug"][1:]), "bno": b["book_no"], "book": b["slug"], "book_name": clean(b["name"]),
            "no": m.group(1) if m else "", "chapter": clean(c["name"]), "part": part_of.get(i, "")}


rows = []
ours = {}
for p in sorted((root / "out" / "tr").glob("c*.txt")):
    if p.stem not in rev: continue
    for i, r in parse(p.read_text(encoding="utf-8")).items():
        ours[i] = r
        if r.get("flag"): rows.append({"id": i, "who": "Claude", "flag": r["flag"].strip(), **meta(i)})

gem = json.loads(gem_path.read_text(encoding="utf-8"))
gem_rows = [h for h in gem["hadiths"] if h["text_tr"] and h["id"] not in ours]
for h in gem_rows:
    if h.get("flag_az"): rows.append({"id": h["id"], "who": "Gemini", "flag": h["flag_az"].strip(), **meta(h["id"])})
rows.sort(key=lambda r: (r["vol"], r["bno"], r["book"], int(r["no"] or 0), r["id"]))

# Gemini qeydlərinin nümunə yoxlaması (out/gemini_flag_check.tsv: id, hökm, TR düzəlişi, səbəb, buraxılmış fərq)
chk = []
for cp in [root / "out" / "gemini_flag_check.tsv", *sorted((root / "out" / "gemcheck").glob("out-*.tsv"))]:
    if not cp.exists(): continue
    for line in cp.read_text(encoding="utf-8").splitlines():
        f = line.split("\t")
        if len(f) >= 4 and f[0].strip().isdigit(): chk.append((int(f[0]), *[x.strip() for x in f[1:5]], *([""] * (5 - len(f)))))

WHY = [  # (etiket, açar sözlər, niyə əhəmiyyətsizdir)
    ("durğu", r"durğu|mötərizə|dırnaq|bağlanma|\\}|\\{|işarə", "Yalnız çap/durğu işarəsidir (bağlanmayan mötərizə, dırnaq); oxunan cümlə və hökm eynidir."),
    ("Nəbi/Rəsulullah", r"nəbi|rəsulullah|النبي|رسول الله|resulullah|nebi", "Eyni şəxsdir — Peyğəmbər. Ərəbcədəki sözün dəqiq verilməsi dəqiqlik məsələsidir, hadisə və hökm dəyişmir."),
    ("təxric", r"təxric|mənbə|source|sitat siyahı", "Hədisin mətninə yox, sonundakı mənbə siyahısına aiddir; oxucunun anladığı məna dəyişmir."),
    ("isnad feli", r"isnad feli|حدثنا|أخبرنا|xəbər verdi|danışdı|«bizə»|bize|«نا»|tahdis", "Ravilərin «danışdı/xəbər verdi» feli və ya «bizə» sözüdür; zəncirdəki adlar və hədisin mətni eynidir."),
    ("yazılış", r"yazılış|hərf səhv|yazı səhv|imla|ad yazıl|tələffüz|transliter", "Adın və ya sözün yazılışıdır; kimin və nəyin nəzərdə tutulduğu aydındır."),
    ("xırda söz", r"bağlayıcı|«və»|\\bو\\b|قال|«dedi|radıyallahu|əlavə söz|tərcüməsiz", "Mənaya təsir etməyən köməkçi söz (və, dedi, radıyallahu anhu) düşüb və ya artıb."),
    ("tərcümə seçimi", r"seçim|sinonim|yaxın|üslub|sərbəst|məchul", "AZ-ın tərcümə üslubudur; məna ərəbcə ilə üst-üstə düşür."),
]


def why_tag(verdict, reason):
    if verdict != "ƏHƏMİYYƏTSİZ": return ""
    m = re.match(r"\s*\[([^\]]+)\]", reason)
    if m: return m.group(1).strip()
    low = reason.lower()
    for tag, pat, _ in WHY:
        if re.search(pat, low, re.I): return tag
    return "digər"


WHY_TEXT = {t: x for t, _, x in WHY} | {"digər": "Fərq doğrudur, amma mənaya təsir etmir (səbəb sətirdə)."}

# qərar yerləri
dec_md = (root / "out" / "decisions.md").read_text(encoding="utf-8")
dec = []
cur = "Ümumi"
for line in dec_md.splitlines():
    if line.startswith("## "): cur = line[3:].strip(); continue
    if line.startswith("- "): dec.append((cur, line[2:].strip()))
    elif line.startswith("  ") and dec: dec[-1] = (dec[-1][0], dec[-1][1] + " " + line.strip())


def inline(t):
    t = html.escape(t)
    t = re.sub(r"`([^`]+)`", r"<code>\1</code>", t)
    t = re.sub(r"\*\*([^*]+)\*\*", r"<b>\1</b>", t)
    return re.sub(r"([؀-ۿ][؀-ۿً-ٰٟ\s،]*[؀-ۿً-ٰٟ])",
                  r'<span class="ar" dir="rtl">\1</span>', t)


cnt_vol = collections.Counter((r["vol"], r["who"]) for r in rows)
gem_by_vol = collections.Counter(int(h["volume_slug"][1:]) for h in gem_rows)
ours_by_vol = collections.Counter(meta(i)["vol"] for i in ours)

gemini_issues = [
    ("Mötərizələr itib", "3-cü cilddə AZ-dakı izah mötərizələrinin təxminən 40%-i TR-də yoxdur (AZ 5343, TR 3224). Qayda: AZ-dakı <code>(…)</code> TR-də də <code>(…)</code> içində qalır. Namaz kitabında fərq ~10%-dir."),
    ("Haşiyə nömrələri silinib", "3-cü cilddə AZ mətnindəki haşiyə rəqəmləri «qeydsiz» deyə çıxarılıb. Azərbaycanca tərcümədə onları saxlamaq qərarı var — burada da baxmaq lazımdır."),
    ("İkinci oxunuş yoxdur", "Gemini sətirlərinin hamısı «hazır» yazılıb, amma ərəbcə ilə ikinci oxunuşdan keçməyib. Claude tərəfində ikinci oxunuş hər hissədə 20–80 düzəliş tapır."),
    ("Sərbəst məna", "Nümunə: 1499 «لا تفضلوا» → «üstünlük yarışı yapmayın» (düzü «üstün tutmayın»). 1576-ya ərəbcədə olmayan izah artırılıb, 1536-da ərəbcədə olmayan salavat saxlanıb — ikisində də FLAG yoxdur."),
    ("Bələdçi qaydaları", "13 yerdə «Peygamber» (qayda: Nebi/Resulullah), Namaz kitabında ~38 söz-içi mötərizə («boyunları(nızı)»), 3-cü cilddə tək dırnaqlar."),
    ("Bölgü", "Gemini: 1-ci cildin Namaz 15–31 hissəsi, 3, 4 və 6-cı cildlər; 2026-12-03-də 7-ci cildin də 359 hədisi (c7zi1, c7fi2, c7zu3) Gemini-dədir, halbuki 29 noyabr qərarı 7-ni Claude-a vermişdi. Claude: 1-ci cildin qalanı, 2 və 5-ci cildlər."),
]

now = datetime.datetime.now().strftime("%Y-%m-%d %H:%M")
H_ = []
w = H_.append
w(f"""<!doctype html><html lang="az"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Muheymin — problemlər</title>
<style>
:root{{--bg:#faf9f6;--fg:#1d1d1b;--mut:#6b6a66;--line:#e4e1da;--card:#fff;--acc:#1f6f5c;--gem:#7a4fb5;--cl:#b5622f;--warn:#a33}}
@media (prefers-color-scheme:dark){{:root{{--bg:#151614;--fg:#ecebe6;--mut:#9c9b95;--line:#2c2e2a;--card:#1d1f1c;--acc:#5cc0a3;--gem:#b99be6;--cl:#e59a6a;--warn:#f08a8a}}}}
*{{box-sizing:border-box}}body{{margin:0;background:var(--bg);color:var(--fg);font:15px/1.55 -apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif}}
main{{max-width:1080px;margin:0 auto;padding:24px 16px 80px}}h1{{font-size:26px;margin:0 0 4px}}h2{{font-size:19px;margin:36px 0 10px;border-bottom:1px solid var(--line);padding-bottom:6px}}
h3{{font-size:15px;margin:20px 0 6px;color:var(--acc)}}.mut{{color:var(--mut)}}code{{font-size:13px;background:var(--line);padding:0 4px;border-radius:4px}}
.ar{{font-family:"Geeza Pro","Amiri",serif;font-size:17px}}nav a{{margin-right:14px;color:var(--acc)}}
.stats{{display:flex;flex-wrap:wrap;gap:10px;margin:14px 0}}.stat{{background:var(--card);border:1px solid var(--line);border-radius:8px;padding:8px 12px}}.stat b{{font-size:20px;display:block}}
ul.dec{{padding-left:18px}}ul.dec li{{margin:5px 0}}.issue{{background:var(--card);border:1px solid var(--line);border-left:3px solid var(--gem);border-radius:6px;padding:8px 12px;margin:8px 0}}
.bar{{position:sticky;top:0;background:var(--bg);padding:10px 0;display:flex;flex-wrap:wrap;gap:8px;z-index:2;border-bottom:1px solid var(--line)}}
.bar input,.bar select{{font:inherit;padding:6px 8px;border:1px solid var(--line);border-radius:6px;background:var(--card);color:var(--fg)}}.bar input{{flex:1;min-width:180px}}
.f{{background:var(--card);border:1px solid var(--line);border-radius:6px;padding:8px 12px;margin:6px 0}}.f .h{{font-size:13px;color:var(--mut)}}
.tag{{font-size:12px;padding:1px 6px;border-radius:9px;color:#fff}}.tag.Claude{{background:var(--cl)}}.tag.Gemini{{background:var(--gem)}}
.f .t{{white-space:pre-wrap;margin-top:3px}}#n{{color:var(--mut);align-self:center}}
</style></head><body><main>
<h1>Muheymin türkcə tərcüməsi — problemlər</h1>
<div class="mut">Yaradılıb: {now}. Mənbə: Claude (<code>tools/muheymin-tr</code>, yalnız ikinci oxunuşdan keçmiş hissələr) və Gemini (<code>Muheymin-turkce.json</code>).</div>
<nav style="margin-top:10px"><a href="#qerar">1. Qərar gözləyənlər</a><a href="#gemini">2. Gemini işi</a><a href="#yoxla">3. Gemini qeydlərinin yoxlanması</a><a href="#ferq">4. AZ ↔ AR fərqləri</a></nav>
<div class="stats">
<div class="stat"><b>{len(dec)}</b>qərar gözləyən yer</div>
<div class="stat"><b>{len(rows)}</b>FLAG-lı hədis</div>
<div class="stat"><b>{len(ours)}</b>Claude hədisi (oxunmuş)</div>
<div class="stat"><b>{len(gem_rows)}</b>Gemini hədisi</div>
</div>
<table class="mut" style="font-size:13px;border-collapse:collapse"><tr><td>Cild</td>{''.join(f'<td style="padding:0 10px">{v}</td>' for v in range(1,8))}</tr>
<tr><td>Claude</td>{''.join(f'<td style="padding:0 10px">{ours_by_vol.get(v,0)}</td>' for v in range(1,8))}</tr>
<tr><td>Gemini</td>{''.join(f'<td style="padding:0 10px">{gem_by_vol.get(v,0)}</td>' for v in range(1,8))}</tr></table>
<h2 id="qerar">1. Sənin qərarını gözləyən yerlər</h2>
<p class="mut">Tərcümədə bir yol seçilib, amma kitab müəllifinin və ya sənin baxmağın lazımdır. Rəqəm — hədis id-si (və ya №).</p>""")
last = None
for sec, t in dec:
    if sec != last:
        if last is not None: w("</ul>")
        w(f"<h3>{html.escape(sec)}</h3><ul class='dec'>"); last = sec
    w(f"<li>{inline(t)}</li>")
if last is not None: w("</ul>")
w("<h2 id='gemini'>2. Gemini tərcüməsində tapılan problemlər</h2><p class='mut'>26 noyabrda 654 hədislik nümunə üzrə yoxlama (sonra Gemini 4-cü və 6-cı cildlərə də keçib — onlar ayrıca yoxlanmayıb).</p>")
for a, b in gemini_issues: w(f"<div class='issue'><b>{a}.</b> {b}</div>")
if chk:
    vc = collections.Counter(c[1] for c in chk); tc = collections.Counter(c[2] for c in chk)
    w(f"<h2 id='yoxla'>3. Gemini qeydlərinin yoxlanması</h2><p class='mut'>Gemini-nin FLAG yazdığı hədislərdən {len(chk)}-i ərəbcə ilə tutuşduruldu (2026-12-03): 50-si Opus ilə nümunə, qalanı Sonnet ilə paket-paket (davam edir). TR sütunu yalnız nümunədə doldurulub.</p>")
    w("<div class='stats'>" + "".join(f"<div class='stat'><b>{vc.get(k,0)}</b>{k}</div>" for k in ("DÜZ", "QİSMƏN", "ƏHƏMİYYƏTSİZ", "YANLIŞ")) + "</div>")
    w(f"<p class='mut'>TR-də düzəliş: bəli {tc.get('bəli',0)}, qismən {tc.get('qismən',0)}, xeyr {tc.get('xeyr',0)}. DÜZ — iddia doğrudur; QİSMƏN — bir hissəsi şişirdilib; ƏHƏMİYYƏTSİZ — doğrudur, amma məna fərqi yoxdur (durğu, Nəbi/Rəsulullah, yazılış).</p>")
    wc = collections.Counter(why_tag(c[1], c[3]) for c in chk if c[1] == "ƏHƏMİYYƏTSİZ")
    if wc:
        w("<h3>Niyə əhəmiyyətsiz?</h3><table style='border-collapse:collapse;font-size:14px;margin-bottom:12px'>")
        for t, k in wc.most_common():
            w(f"<tr style='border-top:1px solid var(--line);vertical-align:top'><td style='padding:3px 10px 3px 0'><b>{html.escape(t)}</b></td><td style='padding:3px 10px'>{k}</td><td>{html.escape(WHY_TEXT.get(t, WHY_TEXT['digər']))}</td></tr>")
        w("</table>")
    w("<table style='width:100%;border-collapse:collapse;font-size:14px'><tr class='mut'><td>id</td><td>hökm</td><td>TR</td><td>səbəb</td><td>Gemini-nin görmədiyi</td></tr>")
    for i, v, t, why, miss in sorted(chk, key=lambda c: ("DÜZ" in c[1], c[0])):
        tag = why_tag(v, why); w(f"<tr style='border-top:1px solid var(--line);vertical-align:top'><td>{i}</td><td><b>{html.escape(v)}</b>{'<br><span class=mut>' + html.escape(tag) + '</span>' if tag else ''}</td><td>{html.escape(t)}</td><td>{inline(why)}</td><td>{inline(miss) if miss not in ('-', '') else ''}</td></tr>")
    w("</table>")
w("""<h2 id="ferq">4. AZ kitabında ərəbcədən fərqlər (FLAG)</h2>
<p class="mut">Hər qeyd azərbaycanca mətnin ərəbcədən ayrıldığı yeri göstərir: TR ərəbcəyə görə yazılıb, AZ kitabında da düzəliş lazım ola bilər.</p>
<div class="bar"><input id="q" placeholder="Axtar: söz, id, hədis №…"><select id="v"><option value="">Bütün cildlər</option>""")
for v in sorted({r['vol'] for r in rows}): w(f"<option value='{v}'>{v}-ci cild</option>")
w("</select><select id='w'><option value=''>Claude + Gemini</option><option>Claude</option><option>Gemini</option></select><span id='n'></span></div><div id='list'>")
lastb = None
for r in rows:
    if r["book"] != lastb:
        w(f"<h3 class='bk' data-v='{r['vol']}'>{r['vol']}-ci cild · {html.escape(r['book_name'])} <span class='mut'>({r['book']})</span></h3>"); lastb = r["book"]
    w(f"<div class='f' data-v='{r['vol']}' data-w='{r['who']}'><div class='h'><span class='tag {r['who']}'>{r['who']}</span> № {r['no']} · id {r['id']} · {html.escape(r['part'])} · {html.escape(r['chapter'])}</div><div class='t'>{inline(r['flag'])}</div></div>")
w("""</div></main><script>
const q=document.getElementById('q'),v=document.getElementById('v'),wsel=document.getElementById('w'),n=document.getElementById('n');
const items=[...document.querySelectorAll('.f')],heads=[...document.querySelectorAll('.bk')];
function run(){const s=q.value.trim().toLowerCase();let k=0;
items.forEach(e=>{const ok=(!v.value||e.dataset.v==v.value)&&(!wsel.value||e.dataset.w==wsel.value)&&(!s||e.textContent.toLowerCase().includes(s));e.style.display=ok?'':'none';if(ok)k++;});
heads.forEach(h=>{let e=h.nextElementSibling,any=false;while(e&&!e.classList.contains('bk')){if(e.style.display!=='none')any=true;e=e.nextElementSibling;}h.style.display=any?'':'none';});
n.textContent=k+' qeyd';}
[q,v,wsel].forEach(e=>e.addEventListener('input',run));run();
</script></body></html>""")
out_path.write_text("\n".join(H_), encoding="utf-8")
print(out_path, len(dec), "qərar,", len(rows), "FLAG,", out_path.stat().st_size // 1024, "KB")
