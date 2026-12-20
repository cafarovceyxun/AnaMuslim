#!/usr/bin/env python3
"""Surəni mümkün qədər böyük paketlərlə səsləndirir (Gemini 3.8 Flash TTS, Interactions API).

    export GEMINI_API_KEY=...
    python3 tools/tts/packets.py --chapters 2,3 --dry-run          # mətn və paketlər, API-siz
    uv run --with mlx-whisper --with scipy --with lameenc \\
        python3 tools/tts/packets.py --chapters 2,3                # render + yoxlama + mp3

`grouped.py`-dən fərqi:
  • 3.8 `systemInstruction` qəbul etmir (400), uzun təlimat isə sənədə görə tembr sürüşməsinin
    əsas səbəbidir — üslub qısa və sabitdir, mətndən ayrı `speech_metadata.style` ilə gedir.
  • Paket ~8–10 dəqiqədir (bir sorğunun həddi 16 384 token ≈ 655 s) və rüku sərhədində kəsilir.

Çıxış: build/tts/packets/<səs>/ — paket wav-ları, 002.mp3, 002.timings.json.
"""
import argparse
import base64
import io
import json
import os
import re
import sys
import time
import urllib.error
import urllib.request
import wave

import config as C
import fetch
import normalize as N

MODEL = "gemini-3.8-flash-tts"
STYLE = "calm, clear narration"
MAX_CHARS = 7000
SR = 24000
PACKET_GAP_MS = 700

# Rüku başlanğıcları — paket sərhədi üçün üstünlük verilən yerlər.
RUKU = {
    2: [1, 8, 21, 30, 40, 47, 60, 62, 72, 83, 87, 97, 104, 113, 122, 130, 142, 148, 153, 164, 168,
        177, 183, 189, 197, 211, 217, 222, 229, 232, 236, 243, 249, 254, 258, 261, 267, 274, 282, 284],
    3: [1, 10, 21, 31, 42, 55, 64, 72, 81, 92, 102, 110, 121, 130, 144, 149, 156, 172, 181, 190],
}


# ==================== Mətn ====================

def spoken(raw: str) -> str:
    """`normalize_verse` + onun buraxdığı üç forma (mötərizələrin içi oxunur)."""
    t = N._pre(raw)
    t = re.sub(r'(?<=\w)\(-\s*(\w)', r'-(\1', t)         # əmin(-amanlıqda → əmin-(amanlıqda
    t = re.sub(r'(?<=\w)-\((\w[^()]*)\)', r'-\1', t)
    t = re.sub(r'(?<=\w)\(\s*,\s*', ', (', t)            # rəhmətinə(, onu → rəhmətinə, (onu
    t = re.sub(r'(?<=\w)\((etmək)\)', r' \1', t)         # əziyyət(etmək)lə → əziyyət etməklə
    t = re.sub(r'(?<=[.!?…])\d{1,2}(?!\d)', '', t)       # «bağışla!1» haşiyə nişanı
    t = N.normalize_verse(t)
    return re.sub(r'([.!?])\s*[:;,](?=\s)', r'\1', t)    # «bilmişdi.:»


def packets(chapter, verses):
    """Ardıcıl ayələr → paketlər; hədd daxilində ən son rüku sərhədində kəsilir."""
    starts, out, cur = set(RUKU.get(chapter, [])), [], []
    size = lambda vs: sum(len(v["spoken"]) + 2 for v in vs)                 # noqa: E731
    for v in verses:
        if cur and size(cur) + len(v["spoken"]) + 2 > MAX_CHARS:
            k = next((i for i in range(len(cur) - 1, 0, -1)
                      if cur[i]["verse"] in starts and size(cur[:i]) > MAX_CHARS * 0.55), len(cur))
            if v["verse"] in starts:
                k = len(cur)
            out.append(cur[:k])
            cur = cur[k:]
        cur.append(v)
    out.append(cur)
    return out


# ==================== API ====================

def call(text, voice, seed):
    body = {
        "model": MODEL,
        "input": [{"type": "user_input", "content": [{
            "type": "text", "text": text,
            "annotations": [{"type": "speech_metadata", "style": STYLE}]}]}],
        "response_format": {"type": "audio"},
        "generation_config": {"seed": seed, "speech_config": [{"voice": voice}]},
    }
    for attempt in range(6):
        req = urllib.request.Request(
            f"{C.GEMINI_ENDPOINT}/interactions", data=json.dumps(body).encode(),
            headers={"x-goog-api-key": C.GEMINI_API_KEY, "Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(req, timeout=1200) as resp:
                r = json.load(resp)
            audio = [c for s in r.get("steps", []) if s.get("type") == "model_output"
                     for c in s.get("content", []) if c.get("type") == "audio"]
            if audio:
                return base64.b64decode(audio[-1]["data"]), r.get("usage", {}).get("total_output_tokens", 0)
            print("  səs qayıtmadı, status:", r.get("status"), flush=True)
        except urllib.error.HTTPError as e:
            msg = e.read().decode("utf-8", "replace").replace(C.GEMINI_API_KEY, "***")[:300]
            print(f"  HTTP {e.code}: {msg}", flush=True)
            if e.code not in (429, 500, 502, 503, 504):
                sys.exit(1)
        except (urllib.error.URLError, TimeoutError) as e:
            print("  şəbəkə:", type(e).__name__, flush=True)
        time.sleep(20 * (attempt + 1))
    sys.exit("sorğu alınmadı — yenidən işlədəndə hazır paketlər atlanır")


# ==================== Ölçmə və yığım ====================

def voiced_rms(x):
    import numpy as np
    win = int(SR * 0.05)
    r = np.sqrt((x[: len(x) // win * win].astype(np.float32).reshape(-1, win) ** 2).mean(1))
    return r, r > 0.25 * np.percentile(r, 90)


def pitch(x):
    import numpy as np
    n, out = int(.04 * SR), []
    floor = np.sqrt((x.astype(float) ** 2).mean()) * .5
    for i in range(0, len(x) - n, int(.05 * SR)):
        f = x[i:i + n].astype(float)
        if np.sqrt((f ** 2).mean()) < floor:
            continue
        ac = np.fft.irfft(np.abs(np.fft.rfft((f - f.mean()) * np.hanning(n), 4096)) ** 2)
        k = SR // 350 + ac[SR // 350:SR // 65].argmax()
        if ac[k] > .45 * ac[0]:
            out.append(SR / k)
    return float(np.median(out))


def level(x, target_db=-19.0):
    """Yavaş səviyyə sürüşməsini düzəldir: ~40 s pəncərə, ən çox ±6 dB, pik -1 dBFS."""
    import numpy as np
    r, v = voiced_rms(x)
    half, idx = 400, np.arange(0, len(r), 20)
    gains = []
    for i in idx:
        s = slice(max(0, i - half), i + half)
        lv = np.sqrt((r[s][v[s]] ** 2).mean()) if v[s].any() else 10 ** (target_db / 20) * 32768
        gains.append(np.clip(target_db - 20 * np.log10(lv / 32768), -6, 6))
    g = np.interp(np.arange(len(x)), idx * int(SR * 0.05), gains)
    y = x * 10 ** (g / 20)
    lim = 32768 * 10 ** (-1 / 20)
    return np.where(np.abs(y) > lim * .8,
                    np.sign(y) * lim * (.8 + .2 * np.tanh((np.abs(y) / lim - .8) / .2)), y).astype(np.int16)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--chapters", required=True)
    ap.add_argument("--voice", default="schedar")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--retries", type=int, default=2)
    a = ap.parse_args()
    out = C.BUILD / "packets" / a.voice
    out.mkdir(parents=True, exist_ok=True)

    for ch in map(int, a.chapters.split(",")):
        src = out / f"{ch:03d}.source.json"
        if not src.exists():                 # render boyu mətn dəyişməsin
            rows = fetch._paged(f"translations?select=verse_no,text&slug=eq.{C.TRANSLATION_SLUG}"
                                f"&chapter_no=eq.{ch}&limit={{limit}}&offset={{offset}}&order=verse_no.asc")
            src.write_text(json.dumps(rows, ensure_ascii=False), encoding="utf-8")
        verses = [{"verse": r["verse_no"], "spoken": spoken(r["text"] or ""), "shared": []}
                  for r in json.loads(src.read_text(encoding="utf-8"))]
        assert all(v["spoken"] for v in verses), "boş ayə var — grouped.py qaydası lazımdır"
        ps = packets(ch, verses)
        print(f"surə {ch}: {len(verses)} ayə, {sum(len(v['spoken']) for v in verses)} simvol, {len(ps)} paket:",
              [(p[0]["verse"], p[-1]["verse"], sum(len(v["spoken"]) + 2 for v in p)) for p in ps], flush=True)
        if a.dry_run:
            for v in verses:
                print(v["verse"], v["spoken"])
            continue

        import lameenc
        import numpy as np
        import grouped as G
        read = lambda p: np.frombuffer(wave.open(str(p)).readframes(10 ** 9), dtype=np.int16)  # noqa: E731
        parts, timings, pos, problems = [np.zeros(int(SR * C.LEAD_IN_MS / 1000), np.int16)], [], C.LEAD_IN_MS, []
        for p in ps:
            name = f"{ch:03d}_{p[0]['verse']:03d}-{p[-1]['verse']:03d}"
            wav, meta = out / f"{name}.wav", out / f"{name}.json"
            text = "\n\n".join(v["spoken"] for v in p)
            m = json.loads(meta.read_text()) if meta.exists() else None
            if not m or m["text"] != text:
                best = None
                for t in range(a.retries + 1):
                    raw, tokens = call(text, a.voice, 42 + t)
                    x = np.frombuffer(wave.open(io.BytesIO(raw)).readframes(10 ** 9), dtype=np.int16)
                    windows, issues = G.align(p, x, SR)
                    if len(x) / SR > 645:
                        issues.append("token həddinə dirənib")
                    print(f"  {name} cəhd {t + 1}: {len(x) / SR:.0f} s, {tokens} token, "
                          f"{'; '.join(issues) or 'təmiz'}", flush=True)
                    if best is None or len(issues) < len(best[2]):
                        best = (raw, windows, issues)
                    if not issues:
                        break
                wav.write_bytes(best[0])
                m = {"text": text, "windows": best[1], "issues": best[2]}
                meta.write_text(json.dumps(m, ensure_ascii=False))
            x = read(wav)
            print(f"  {name}: F0 {pitch(x):.0f} Hz, {len(p) and len(text) / (len(x) / SR):.1f} simvol/s", flush=True)
            problems += [(name, i) for i in m["issues"]]
            if timings:
                parts.append(np.zeros(int(SR * PACKET_GAP_MS / 1000), np.int16))
                pos += PACKET_GAP_MS
            parts.append(level(x))
            timings += [{"verse": w["verse"], "start_ms": pos + w["start_ms"], "end_ms": pos + w["end_ms"]}
                        for w in m["windows"]]
            pos += round(len(x) / SR * 1000)
        enc = lameenc.Encoder()
        enc.set_bit_rate(int(C.QURAN_BITRATE.rstrip("k")))
        enc.set_in_sample_rate(SR)
        enc.set_channels(1)
        enc.set_quality(2)
        enc.silence()
        (out / f"{ch:03d}.mp3").write_bytes(enc.encode(np.concatenate(parts).tobytes()) + enc.flush())
        (out / f"{ch:03d}.timings.json").write_text(json.dumps(timings))
        print(f"surə {ch} hazır: {pos / 60000:.1f} dəq, {len(timings)} ayə vaxtı; problemlər: {problems or 'yoxdur'}",
              flush=True)


if __name__ == "__main__":
    main()
