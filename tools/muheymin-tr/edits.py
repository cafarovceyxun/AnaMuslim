"""Gemini-nin AZ↔AR qeydlərindən `hadith_edits` təklifləri (2026-12-04).

  python3 edits.py s2        # 1-ci mərhələnin CİDDİ-lərindən out/edits/s2/in-NNN.txt paketləri
  python3 edits.py check     # out-NNN.jsonl-ləri bazanın cari mətninə tətbiq edib yoxlayır → out/edits/proposals.json
  python3 edits.py sql       # proposals.json → out/edits/insert.sql (gözləyən təklif, editor_email = 'muheymin-audit')

Bazanın nüsxəsi: out/edits/db_hadith.json (hadith cədvəlinin JSON dump-ı). Təklif bazanın **xam** mətninə
tətbiq olunur ki, paneldəki fərqdə yalnız düzəliş görünsün.
"""
import json, sys, re
from pathlib import Path
import lib

E = lib.OUT / "edits"
EXPORT = Path.home() / "Desktop/tercümə/Muheymin-turkce.json"
BUDGET = 60000  # paket başına simvol (AR + AZ + qeyd)
EDITOR = "muheymin-audit"


def db():
    return {r["id"]: r for r in json.loads((E / "db_hadith.json").read_text(encoding="utf-8"))}


def s1():
    res = {}
    for f in sorted((E / "s1").glob("out-*.tsv")):
        for line in f.read_text(encoding="utf-8").splitlines():
            p = line.split("\t")
            if len(p) >= 2 and p[0].strip().isdigit():
                res[int(p[0])] = (p[1].strip(), p[2].strip() if len(p) > 2 else "")
    return res


def build_s2():
    rows, flags = db(), {x["id"]: x["flag_az"] for x in json.loads(EXPORT.read_text(encoding="utf-8"))["hadiths"]}
    serious = sorted(i for i, (v, _) in s1().items() if v.upper().startswith("C"))
    d = E / "s2"; d.mkdir(exist_ok=True)
    pkgs, cur, size = [], [], 0
    for i in serious:
        r = rows[i]
        n = len(r["text_az"] or "") + len(r["text_ar"] or "") + len(flags[i])
        if cur and size + n > BUDGET:
            pkgs.append(cur); cur, size = [], 0
        cur.append(i); size += n
    if cur: pkgs.append(cur)
    s1r = s1()
    for k, ids in enumerate(pkgs, 1):
        with open(d / f"in-{k:03d}.txt", "w", encoding="utf-8") as f:
            for i in ids:
                r = rows[i]
                f.write(f"=== {i}\n[CİDDİ] {s1r[i][1]}\n[GEMINI] {flags[i].strip()}\n[MƏNBƏ] {r['source'] or ''}\n"
                        f"[AR]\n{lib.clean(r['text_ar'])}\n[AZ]\n{(r['text_az'] or '').replace(chr(13), '')}\n\n")
    print(f"{len(serious)} ciddi, {len(pkgs)} paket")


def check():
    rows, props, bad = db(), [], []
    for f in sorted((E / "s2").glob("out-*.jsonl")):
        for line in f.read_text(encoding="utf-8").splitlines():
            if not line.strip():
                continue
            o = json.loads(line)
            if o.get("verdict") != "DÜZƏLİŞ" or not o.get("edits"):
                continue
            r = rows[o["id"]]
            # Baza bəzi mətnlərdə \r\n saxlayır; agent \n görüb. Tətbiqdən sonra orijinal sətir sonu bərpa olunur.
            crlf = "\r\n" in (r["text_az"] or "")
            new = {"text_az": (r["text_az"] or "").replace("\r\n", "\n"), "source": r["source"] or ""}
            err = None
            for e in o["edits"]:
                fld, old = e.get("field"), e.get("old", "")
                if fld == "source" and not old and not new["source"].strip():
                    new["source"] = e.get("new", ""); continue  # boş mənbə sətrinin doldurulması
                if fld not in new or not old:
                    err = f"sahə/old boş: {fld}"; break
                c = new[fld].count(old)
                if c != 1:
                    err = f"{fld}: old {c} dəfə keçir: {old[:60]!r}"; break
                new[fld] = new[fld].replace(old, e.get("new", ""))
            if err:
                bad.append((o["id"], f.name, err)); continue
            taz = new["text_az"].replace("\n", "\r\n") if crlf else new["text_az"]
            # Bütöv rəvayət/cümlə əlavəsi agentin öz tərcüməsidir — admin onu ərəbcə ilə tutuşdurmalıdır.
            grown = max((len(e.get("new", "")) - len(e["old"]) for e in o["edits"]), default=0)
            reason = o.get("reason", "").strip()
            # Mötərizə tərcüməçinin təfsiridir — onu silən düzəliş qaydaya ziddir, admin ayrıca baxsın.
            if any(e["old"].count("(") > e.get("new", "").count("(") for e in o["edits"]):
                reason = "⚠️ Mötərizəli izah silinir. " + reason
            if not (r["text_ar"] or "").strip():
                reason = "⚠️ Bazada ərəbcə mətn yoxdur — düzəliş Gemini qeydinə əsaslanır. " + reason
            if grown >= 250:
                reason = f"⚠️ Böyük əlavə (+{grown} simvol) — ərəbcə ilə yoxla. " + reason
            p = {"id": o["id"], "reason": reason,
                 "text_az": taz if taz != r["text_az"] else None,
                 "source": new["source"] if new["source"] != (r["source"] or "") else None,
                 "base_az": r["text_az"], "file": f.name}
            if p["text_az"] is None and p["source"] is None:
                bad.append((o["id"], f.name, "dəyişiklik yoxdur")); continue
            props.append(p)
    (E / "proposals.json").write_text(json.dumps(props, ensure_ascii=False, indent=1), encoding="utf-8")
    (E / "rejected.tsv").write_text("".join(f"{i}\t{fn}\t{e}\n" for i, fn, e in bad), encoding="utf-8")
    print(f"təklif {len(props)}, alınmayan {len(bad)} (rejected.tsv)")


def q(s):
    return "null" if s is None else "$q$" + s + "$q$" if "$q$" not in s else None


def sql():
    rows, props = db(), json.loads((E / "proposals.json").read_text(encoding="utf-8"))
    out = ["begin;", f"delete from public.hadith_edits where editor_email = '{EDITOR}' and status = 'pending';"]
    for p in props:
        r = rows[p["id"]]
        # Mətn sahələrindən başqası null: təsdiq trigger-i coalesce edir, yəni bab/nömrə/haşiyə toxunulmaz qalır.
        # `note` qəsdən null-dur — təsdiqdə hədisin öz haşiyəsinə köçərdi; səbəb `reason`-dadır.
        vals = [str(p["id"]), q(p["text_az"]), q(p["source"]), q(p["reason"]),
                f"'{EDITOR}'", "'pending'", str(r["hadith_no"]) if r["hadith_no"] is not None else "null"]
        base_az, base_src = q(r["text_az"] or ""), q(r["source"] or "")
        assert None not in vals and base_az and base_src, p["id"]
        # Dump-dan sonra mətn dəyişibsə təklif köhnə mətnə əsaslanır və təsdiqdə həmin dəyişikliyi silərdi — atlanır.
        out.append("insert into public.hadith_edits (hadith_id, text_az, source, reason, editor_email, status, hadith_no) "
                   f"select {', '.join(vals)} where exists (select 1 from public.hadith h where h.id = {p['id']} "
                   f"and coalesce(h.text_az, '') = {base_az} and coalesce(h.source, '') = {base_src});")
    out += [f"select count(*) from public.hadith_edits where editor_email = '{EDITOR}' and status = 'pending';", "commit;"]
    (E / "insert.sql").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"{len(props)} insert → out/edits/insert.sql")


if __name__ == "__main__":
    {"s2": build_s2, "check": check, "sql": sql}[sys.argv[1]]()
