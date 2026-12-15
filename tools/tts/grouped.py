#!/usr/bin/env python3
"""Quran v2: surənin ardıcıl ayələrini bir sorğuda səsləndirir, sərhədləri Whisper ilə tapır.

    uv run --with mlx-whisper --with scipy python3 tools/tts/grouped.py --chapters 35
    python3 tools/tts/grouped.py --chapters 35 --dry-run       # qrup/sorğu sayı, Whisper-siz
    python3 tools/tts/grouped.py --chapters 35 --check         # yalnız keşdəkiləri yoxla, API-siz

Niyə: v1-də hər ayə ayrıca sorğu idi və model hər sorğuda tembri bir az başqa seçirdi —
surə «bir neçə nəfər oxuyur» kimi səslənirdi. Bir sorğu boyunca isə səs eyni qalır.

Hər qrup üçün iki fayl keşdə durur (hash qrupun mətnindən, `synthesize.cache_path`):
    <hash>.wav          — qrupun bütöv səsi (kəsilmir, `assemble.py` onu olduğu kimi yığır)
    <hash>.split.json   — ayələrin qrup daxilindəki [start_ms, end_ms) pəncərələri

Whisper eyni zamanda keyfiyyət qapısıdır. Qrup bu hallarda rədd olunur və seed dəyişdirilib
yenidən çəkilir (`C.GROUP_RETRIES` dəfə):
  • promptun səsləndirilməsi (ingiliscə söz, mətndə olmayan söz silsiləsi),
  • təkrar (Whisper-in sözləri mətndən xeyli çoxdur),
  • buraxılmış ayə (ayənin sözlərinin çoxu səsdə tapılmır).
"""
from __future__ import annotations

import argparse
import io
import json
import re
import sys
import wave
from difflib import SequenceMatcher

try:
    import numpy as np
except ImportError:          # --dry-run və assemble.py numpy-siz də işləsin (uv yalnız render/bölmə üçün)
    np = None

import config as C
import synthesize
from synthesize import cache_path

WHISPER_MODEL = "mlx-community/whisper-large-v3-turbo"

# Promptun özündən sözlər — biri belə eşidilsə model təlimatı oxuyub.
_PROMPT_WORDS = {"read", "following", "azerbaijani", "narrator", "audiobook", "fluently",
                 "clearly", "brisk", "unhurried", "throughout", "anything"}


# ==================== Qruplaşdırma ====================

def chapter_groups(verses):
    """[{verse, spoken}] → [[{verse, spoken, shared:[boş ayələr]}...], ...]

    Boş sətirlər (birləşmiş ayələr, `-3, 4: …`) növbəti ayəyə qoşulur — onların səsi
    ortaqdır və `assemble` pəncərəni bərabər bölür (v1 ilə eyni qayda).
    """
    groups, cur, size, pending = [], [], 0, []
    for row in sorted(verses, key=lambda v: v["verse"]):
        text = row["spoken"].strip()
        if not text:
            pending.append(row["verse"])
            continue
        item = {"verse": row["verse"], "spoken": text, "shared": pending}
        pending = []
        n = len(text.encode("utf-8"))
        if cur and size + n > C.GROUP_MAX_BYTES:
            groups.append(cur)
            cur, size = [], 0
        cur.append(item)
        size += n + 2
    if cur:
        groups.append(cur)
    if pending and groups:                       # surənin sonunda boş ayə
        groups[-1][-1]["trailing"] = pending
    return groups


def group_text(group) -> str:
    # Boş sətir modelə ayələr arasında aydın fasilə verdirir — Whisper sərhədi orada tapır.
    return "\n\n".join(item["spoken"] for item in group)


def split_path(text: str):
    return cache_path(text).with_suffix(".split.json")


# ==================== Whisper ilə hizalama ====================

_TRANS = str.maketrans({"ı": "i", "İ": "i", "ə": "e", "Ə": "e", "ö": "o", "ü": "u",
                        "ğ": "g", "ç": "c", "ş": "s", "q": "g", "k": "g", "d": "t",
                        "b": "p", "x": "h", "â": "a", "û": "u", "î": "i"})


def _norm(word: str) -> str:
    """Kobud fonetik açar: Whisper «məxsustur»/«məxsusdur», «Qadir»/«qadir» kimi fərqlər verir."""
    w = re.sub(r"[^\wəıöüğçşİ]", "", word.lower(), flags=re.UNICODE).translate(_TRANS)
    return w[:5]


def _transcribe(pcm: np.ndarray, sr: int):
    import mlx_whisper
    from scipy.signal import resample_poly

    audio = pcm.astype(np.float32) / 32768
    if sr != 16000:
        g = np.gcd(16000, sr)
        audio = resample_poly(audio, 16000 // g, sr // g).astype(np.float32)
    # initial_prompt QƏSDƏN verilmir: mətni Whisper-ə pıçıldamaq səsdə olmayan sözləri də
    # «eşitdirə» bilər və yoxlama mənasını itirər.
    result = mlx_whisper.transcribe(audio, path_or_hf_repo=WHISPER_MODEL, language="az",
                                    word_timestamps=True, condition_on_previous_text=False)
    words = []
    for seg in result.get("segments", []):
        for w in seg.get("words", []):
            if w["word"].strip():
                words.append((w["word"].strip(), float(w["start"]), float(w["end"])))
    return words


def _frame_rms(pcm: np.ndarray, win: int) -> np.ndarray:
    n = len(pcm) // win
    seg = pcm[: n * win].astype(np.float32).reshape(n, win)
    return np.sqrt((seg ** 2).mean(1))


def _quietest_cut(pcm: np.ndarray, sr: int, lo_s: float, hi_s: float) -> int:
    """[lo, hi] aralığındakı ən uzun sakit hissənin **ortası** (ms).

    Ən sakit tək pəncərə adətən sözün bitdiyi andır — kəsim ora düşəndə əvvəlki ayənin
    pəncərəsi sükutsuz bitir, növbətininki isə uzun sükutla başlayır.
    """
    lo, hi = int(max(0, lo_s) * sr), int(min(len(pcm) / sr, hi_s) * sr)
    win = int(sr * 0.02)
    if hi - lo < win * 2:
        return round((lo + hi) / 2 / sr * 1000)
    rms = _frame_rms(pcm[lo:hi], win)
    quiet = rms <= rms.min() * 1.5 + 30          # int16 miqyası; ~-60 dBFS döşəmə
    best, run_start, best_run = (0, 1), None, 0
    for i, q in enumerate(list(quiet) + [False]):
        if q and run_start is None:
            run_start = i
        elif not q and run_start is not None:
            if i - run_start > best_run:
                best_run, best = i - run_start, (run_start, i)
            run_start = None
    mid = (best[0] + best[1]) / 2
    return round((lo + mid * win) / sr * 1000)


def _unheard_speech(pcm: np.ndarray, sr: int, words, min_s: float = 1.2):
    """Səs olan, amma Whisper-in heç bir söz yazmadığı uzun hissələr (s, s).

    `language="az"` verildikdə Whisper başqa dildəki nitqi **yazmır, sadəcə ötürür** —
    Fatir 3-ün əvvəlindəki ingiliscə prompt məhz belə görünməz qalırdı. Şırıltı/küy də
    eyni əlaməti verir: enerji var, söz yoxdur.
    """
    win = int(sr * 0.02)
    rms = _frame_rms(pcm, win)
    if not len(rms):
        return []
    voiced = rms > 0.12 * np.percentile(rms, 95)
    covered = np.zeros_like(voiced)
    for _, s, e in words:
        covered[max(0, int((s - 0.3) / 0.02)): int((e + 0.3) / 0.02) + 1] = True
    odd = voiced & ~covered
    runs, start, last = [], None, -100
    for i, v in enumerate(odd):
        if v:
            if start is None or i - last > 15:            # 0.3 s-dən qısa boşluqları birləşdir
                if start is not None:
                    runs.append((start, last))
                start = i
            last = i
    if start is not None:
        runs.append((start, last))
    return [(a * 0.02, (b + 1) * 0.02) for a, b in runs if (b + 1 - a) * 0.02 >= min_s]


def align(group, pcm: np.ndarray, sr: int):
    """Qrupu ayələrə bölür. Qaytarır: (pəncərələr, problemlər siyahısı)."""
    src, owner = [], []
    for k, item in enumerate(group):
        for w in item["spoken"].split():
            if _norm(w):
                src.append(_norm(w))
                owner.append(k)

    words = _transcribe(pcm, sr)
    hyp = [_norm(w) for w, _, _ in words]
    issues = []

    lowered = {re.sub(r"[^a-z]", "", w.lower()) for w, _, _ in words}
    leaked = sorted(lowered & _PROMPT_WORDS)
    if len(leaked) >= 2:
        issues.append(f"prompt səsləndirilib ({', '.join(leaked)})")

    for a, b in _unheard_speech(pcm, sr, words):
        issues.append(f"{a:.1f}–{b:.1f} s: səs var, söz tanınmadı (başqa dil / küy)")

    if len(hyp) > len(src) * 1.3 + 3:
        issues.append(f"təkrar ehtimalı: {len(hyp)} söz eşidildi, mətndə {len(src)}")

    sm = SequenceMatcher(None, src, hyp, autojunk=False)
    s2h = {}
    for blk in sm.get_matching_blocks():
        for i in range(blk.size):
            s2h[blk.a + i] = blk.b + i

    # Mətndə olmayan uzun söz silsiləsi (əlavə edilmiş cümlə, təkrar, ingiliscə təlimat).
    for tag, _i1, _i2, j1, j2 in sm.get_opcodes():
        if tag in ("insert", "replace") and (j2 - j1) - (_i2 - _i1) >= 6:
            extra = " ".join(w for w, _, _ in words[j1:j2])[:80]
            issues.append(f"artıq söz silsiləsi: «{extra}…»")

    # Hər ayənin neçə sözü səsdə tapıldı.
    first_hit, last_hit = {}, {}
    for si, k in enumerate(owner):
        if si in s2h:
            first_hit.setdefault(k, s2h[si])
            last_hit[k] = s2h[si]
    for k, item in enumerate(group):
        total = owner.count(k)
        hits = sum(1 for si, o in enumerate(owner) if o == k and si in s2h)
        if total and hits / total < 0.5:
            issues.append(f"ayə {item['verse']}: sözlərin {hits}/{total}-i eşidildi (buraxılıb?)")

    # Sərhədlər: əvvəlki ayənin son tapılan sözü ilə bu ayənin ilk tapılan sözü arasındakı
    # **ən uzun fasilə** — ayələr arasındakı boş sətir orada ən uzun pauzanı verir.
    dur_ms = round(len(pcm) / sr * 1000)
    cuts = [0]
    for k in range(1, len(group)):
        a = last_hit.get(k - 1)
        b = first_hit.get(k)
        if a is None or b is None or b <= a:
            issues.append(f"ayə {group[k]['verse']}: sərhəd tapılmadı")
            cuts.append(cuts[-1])
            continue
        gap_i = max(range(a, b), key=lambda j: words[j + 1][1] - words[j][2])
        lo, hi = words[gap_i][2], words[gap_i + 1][1]
        # Whisper-in söz vaxtları ±100 ms sürüşür — axtarışı bir az genişlət.
        cuts.append(max(cuts[-1], _quietest_cut(pcm, sr, lo - 0.12, hi + 0.12)))
    cuts.append(dur_ms)

    windows = [{"verse": item["verse"], "start_ms": cuts[k], "end_ms": cuts[k + 1]}
               for k, item in enumerate(group)]
    return windows, issues


# ==================== Render + yoxlama ====================

def render_group(group, check_only=False):
    """Qrupu render edir, bölür, yoxlayır. Uğurda split.json yazılır. Qaytarır: problemlər."""
    text = group_text(group)
    sp = split_path(text)
    if sp.exists():
        return []

    issues = []
    for attempt in range(C.GROUP_RETRIES + 1):
        if check_only and not cache_path(text).exists():
            return ["keşdə yoxdur"]
        raw = synthesize.synthesize_chunk(text, seed_offset=attempt)
        pcm, sr = _pcm_from(raw)
        windows, issues = align(group, pcm, sr)
        label = f"{group[0]['verse']}–{group[-1]['verse']}"
        if not issues:
            sp.write_text(json.dumps({"windows": windows}, ensure_ascii=False), encoding="utf-8")
            note = f" (cəhd {attempt + 1})" if attempt else ""
            print(f"  ✓ ayə {label}: {len(pcm) / sr:.0f} s{note}", flush=True)
            return []
        print(f"  ✗ ayə {label}: {'; '.join(issues)}", flush=True)
        if check_only:
            return issues
    return issues


def _pcm_from(raw: bytes):
    with wave.open(io.BytesIO(raw), "rb") as w:
        return np.frombuffer(w.readframes(w.getnframes()), dtype=np.int16), w.getframerate()


def render_chapter(verses, check_only=False):
    failures = []
    for group in chapter_groups(verses):
        issues = render_group(group, check_only=check_only)
        if issues:
            failures.append((group[0]["verse"], group[-1]["verse"], issues))
    return failures


def chapter_windows(verses):
    """`assemble.py` üçün: [(qrup wav yolu, [pəncərələr], [(ayə, shared, trailing)])]."""
    out = []
    for group in chapter_groups(verses):
        text = group_text(group)
        sp = split_path(text)
        if not sp.exists():
            raise SystemExit(f"bölünməyib: ayə {group[0]['verse']}–{group[-1]['verse']} — "
                             "əvvəlcə grouped.py işlət")
        windows = json.loads(sp.read_text(encoding="utf-8"))["windows"]
        out.append((cache_path(text), windows, group))
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--chapters", default="", help="vergüllə surə nömrələri (boş → hamısı)")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--check", action="store_true", help="API çağırmadan keşdəkini yoxla")
    ap.add_argument("--rpm", type=float, default=10.0)
    args = ap.parse_args()

    C.ensure_dirs()
    synthesize.PACER = synthesize.RatePacer(rpm=args.rpm)
    data = synthesize.load_source()
    only = {int(x) for x in args.chapters.split(",") if x.strip()}

    chapters = {}
    for v in data["verses"]:
        if not only or v["chapter"] in only:
            chapters.setdefault(v["chapter"], []).append(v)

    groups = {ch: chapter_groups(vs) for ch, vs in chapters.items()}
    todo = [(ch, g) for ch, gs in groups.items() for g in gs if not split_path(group_text(g)).exists()]
    chars = sum(len(group_text(g)) for _, g in todo)
    print(f"backend: {synthesize.backend_description()}  |  style={C.STYLE_MODE} seed={C.TTS_SEED}")
    print(f"{len(chapters)} surə, {sum(map(len, groups.values()))} qrup, "
          f"hazır olmayan {len(todo)} ({chars} simvol)")
    if args.dry_run or not todo:
        return 0
    if not args.check:
        synthesize.require_credentials()

    failures = []
    for ch in sorted(chapters):
        if not any(c == ch for c, _ in todo):
            continue
        print(f"surə {ch}:", flush=True)
        for a, b, issues in render_chapter(chapters[ch], check_only=args.check):
            failures.append((ch, a, b, issues))

    print("token uçotu:", synthesize.usage_summary())
    if failures:
        print(f"\n{len(failures)} qrup yoxlamadan keçmədi:")
        for ch, a, b, issues in failures:
            print(f"  {ch}:{a}–{b}  {'; '.join(issues)}")
        return 1
    print("hamısı hazırdır")
    return 0


if __name__ == "__main__":
    sys.exit(main())
