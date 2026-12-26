#!/usr/bin/env python3
"""Tətbiqin Lottie animasiyalarını yaradır (kənar fayl yoxdur, ona görə lisenziya da).

İşlətmək: python3 tools/lottie/make_lottie.py
Hamısı bir rənglidir (ağ): rəngi tətbiq verir (`LottieIcon` → tint), beləcə hər mövzuya uyğundur.
"""
import json, math, pathlib

OUT = pathlib.Path(__file__).resolve().parents[2] / "shared/src/commonMain/composeResources/files/lottie"
FPS = 60


def still(v): return {"a": 0, "k": v}


def anim(*keys):
    """(kadr, dəyər) cütləri; aralar yumşaq keçidlidir."""
    out = []
    for i, (t, v) in enumerate(keys):
        k = {"t": t, "s": v if isinstance(v, list) else [v]}
        if i < len(keys) - 1:
            n = len(k["s"])
            k["o"] = {"x": [0.4] * n, "y": [0.0] * n}
            k["i"] = {"x": [0.3] * n, "y": [1.0] * n}
        out.append(k)
    return {"a": 1, "k": out}


def path(points, closed, ins=None, outs=None):
    z = [[0, 0]] * len(points)
    return {"ty": "sh", "ks": still({"c": closed, "v": points, "i": ins or z, "o": outs or z})}


def ellipse(x, y, d): return {"ty": "el", "p": still([x, y]), "s": still([d, d])}
def fill(): return {"ty": "fl", "c": still([1, 1, 1, 1]), "o": still(100), "r": 1}
def stroke(w, o=100): return {"ty": "st", "c": still([1, 1, 1, 1]), "o": still(o), "w": still(w), "lc": 2, "lj": 2}
def trim(end): return {"ty": "tm", "s": still(0), "e": end, "o": still(0), "m": 1}


def group(*items):
    tr = {"ty": "tr", "p": still([0, 0]), "a": still([0, 0]), "s": still([100, 100]), "r": still(0), "o": still(100)}
    return {"ty": "gr", "it": [*items, tr]}


def layer(i, name, shapes, frames, anchor=(100, 100), rotation=None, opacity=None, scale=None):
    p = [*anchor, 0]
    return {"ddd": 0, "ind": i, "ty": 4, "nm": name, "sr": 1, "ao": 0, "ip": 0, "op": frames, "st": 0, "bm": 0,
            "ks": {"o": opacity or still(100), "r": rotation or still(0), "p": still(p), "a": still(p),
                   "s": scale or still([100, 100, 100])},
            "shapes": shapes}


def save(name, frames, layers):
    OUT.mkdir(parents=True, exist_ok=True)
    doc = {"v": "5.7.4", "fr": FPS, "ip": 0, "op": frames, "w": 200, "h": 200, "nm": name, "ddd": 0,
           "assets": [], "layers": layers}
    (OUT / f"{name}.json").write_text(json.dumps(doc, separators=(",", ":")) + "\n")


def bell():
    """Zəng yuxarı nöqtəsindən yellənib sönür, dili gecikir, yanlardan səs dalğası çıxır; sonra fasilə."""
    n = 150
    swing = [(0, 0), (8, 18), (20, -16), (32, 12), (44, -9), (56, 6), (68, -3), (80, 0)]
    late = [(0, 0), (12, 24), (24, -22), (36, 17), (48, -12), (60, 8), (72, -4), (84, 0)]
    body = path(
        [[100, 44], [138, 84], [138, 112], [152, 138], [48, 138], [62, 112], [62, 84]], True,
        ins=[[-22, 0], [0, -22], [0, 0], [-6, -8], [0, 0], [0, 10], [0, 0]],
        outs=[[22, 0], [0, 0], [0, 10], [0, 0], [6, -8], [0, 0], [0, -22]])
    waves = []
    for side in (-1, 1):
        for r, at in ((66, 4), (84, 12)):
            a = math.radians(24)
            k = 4 / 3 * math.tan(a / 2) * r
            x, y = r * math.cos(a), r * math.sin(a)
            tx, ty = k * math.sin(a), k * math.cos(a)
            c = path([[100 + side * x, 86 - y], [100 + side * x, 86 + y]], False,
                     ins=[[0, 0], [side * tx, -ty]], outs=[[side * tx, ty], [0, 0]])
            waves.append((at, c))
    layers = [
        layer(1, "body", [group(body, fill()), group(ellipse(100, 42, 16), fill())], n, (100, 40), anim(*swing)),
        layer(2, "clapper", [group(ellipse(100, 150, 24), fill())], n, (100, 40), anim(*late)),
    ]
    for i, (at, c) in enumerate(waves):
        layers.append(layer(3 + i, f"wave{i}", [group(c, stroke(7))], n, (100, 86),
                            opacity=anim((at, 0), (at + 10, 80), (at + 34, 45), (at + 60, 0)),
                            scale=anim((at, [88, 88, 100]), (at + 60, [106, 106, 100]))))
    save("bell", n, layers)


def greeting():
    """Loqonun ətrafında yuxarıdan başlayıb özünü çəkən nazik halqa.

    Qəsdən sadə dairədir: içi boş çoxguşəli ulduz ilk baxışda Davud ulduzuna oxşayırdı.
    """
    n = 60
    ring = group(ellipse(100, 100, 184), trim(anim((0, 0), (50, 100))), stroke(2.4))
    save("greeting", n, [layer(1, "ring", [ring], n)])


bell()
greeting()
