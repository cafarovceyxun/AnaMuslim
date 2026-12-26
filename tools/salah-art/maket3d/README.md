# Namaz bələdçisinin uşağı

`models/qawmah_boy` dizaynının poza ala bilən variantı: üzsüz uşaq, yana daranmış saç, dik yaxalı köynək, şalvar.
Təharət kadrları (`dr_salah_wudu_*`, `ghusl_*`, `tayammum_*`, `khuff`) buradan çıxır. Əl, ayaq, qol İK-sı, əşyalar,
xəttin çıxarılması və izləyici `../maket/`-dən gəlir (`body.h`, `engine.h`, `trace.h`) — o qovluğu silmə.

- `boy.h` — baş, saç, geyim, qırışlar, oturuşlar. `scenes3d.cpp` — hər kadr bir funksiyadır.
- `build.sh` — hamısını VectorDrawable kimi yazır. Bir kadr: `./build.sh wudu_face`.
- `_` ilə başlayan adlar (`_ruku`, `_sajda` …) namaz pozalarının sınağıdır, `build.sh` onları yazmır.
- Rəngli variant: `kid wudu_face a.obj .012`, sonra
  `blender -b --factory-startup --python render.py -- a.obj a.png 1000 48`. İki renderi eyni vaxtda işlətmə.
