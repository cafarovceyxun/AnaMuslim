#!/usr/bin/env python3
"""Kitabın üç sütunlu (ərəbcə | azərbaycanca | türkcə) baxış səhifəsi + FLAG siyahısı.  python3 review_html.py c1te3"""
import html, json, sys
from lib import *
b = sys.argv[1]
d = load(); H = {h["id"]: h for h in d["hadiths"]}
plan = json.loads((OUT / "plan.json").read_text())
name = next(x["name"] for x in d["books"] if x["slug"] == b)
e = lambda s: html.escape(s or "")
rows, flags = [], []
for n in plan:
    p = OUT / "tr" / f"{n}.txt"
    if not n.startswith(b + "-") or not p.exists(): continue
    r = parse(p.read_text(encoding="utf-8"))
    for i in plan[n]:
        if i not in r: continue
        h, t = H[i], r[i]; src = t.get("src") or source_auto(h["source"]) or ""
        no = re.match(r"-?\s*(\d+)", clean(h["text_az"])); no = "№ " + no.group(1) if no else f"id {i}"
        if t.get("flag"): flags.append((no, i, t["flag"]))
        note = lambda s: f"<hr>{e(s)}" if s else ""
        rows.append(f"<section id=h{i}><h3>{no}</h3><div class=g><p dir=rtl>{e(clean(h['text_ar']))}</p><p>{e(clean(h['text_az']))}\n<i>{e(clean(h['source']))}</i>{note(clean(h['note']))}</p>"
                    f"<p class=tr>{e(t['text'])}\n<i>{e(src)}</i>{note(t.get('note'))}</p></div>" + (f"<p class=f>⚑ {e(t['flag'])}</p>" if t.get("flag") else "") + "</section>")
fl = "".join(f"<li><a href=#h{i}>{no}</a> — {e(f)}</li>" for no, i, f in flags)
out = OUT / f"baxis-{b}.html"
out.write_text(f"""<!doctype html><meta charset=utf-8><meta name=viewport content="width=device-width"><title>{e(name)} — türkcə</title>
<style>body{{font:15px/1.5 system-ui;margin:16px;max-width:1500px;background:#fff;color:#111}}.g{{display:grid;grid-template-columns:1fr 1fr 1fr;gap:18px}}.g p{{white-space:pre-wrap;margin:0;overflow-wrap:anywhere}}
[dir=rtl]{{font-size:18px;line-height:1.9}}.tr{{background:#f2f7f3;padding:8px;border-radius:6px}}section{{border-top:1px solid #ccc;padding:10px 0}}.f{{background:#fff3d6;padding:6px;white-space:pre-wrap}}@media(max-width:800px){{.g{{grid-template-columns:1fr}}}}</style>
<h1>{e(name)}</h1><p>{len(rows)} sətir, {len(flags)} qeyd. ⚑ — azərbaycanca ilə ərəbcə arasında fərq.</p><details><summary>Fərqlər siyahısı</summary><ul>{fl}</ul></details>{''.join(rows)}""", encoding="utf-8")
print(out, len(rows), "sətir", len(flags), "FLAG")
