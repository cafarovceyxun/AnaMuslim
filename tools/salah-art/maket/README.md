# Namaz bələdçisinin maketi

> 2026-12-22-dən kadrlar `../maket3d`-dən (yeni uşaq) çıxır; `engine.h`, `trace.h` və `body.h` orada da işlənir.

«Namazın qılınışı» kadrlarındakı uşağın (üzsüz, dişli çolka, uzun köynək) 3D maketi. Dəstəmaz, qüsl, təyəmmüm
və xuff kadrları bu maketi pozaya salmaqla çəkilir, ona görə nisbət, saç və xəttin qalınlığı hamısında eynidir.
Kənar asılılıq yoxdur: `clang++` və `zlib` (macOS-da hazırdır).

- `engine.h` — məsafə sahələri (SDF), kamera, xəttin çıxarılması (siluet, dərinlik fərqi, qırış).
- `body.h` — baş, əl (barmaq-barmaq), ayaq, köynək, oturuşlar; kran, ləyən, torpaq, damcı.
- `scenes.h` — hər kadr bir funksiyadır. Pozanı dəyişmək üçün yalnız bura bax.
- `trace.h` — xətti hamar Bezye yoluna çevirir (VectorDrawable / SVG).
- `build.sh` — hamısını `dr_salah_*.xml` kimi yazır.

Sol qol və sol ayaq sağın güzgüsüdür. Namaz pozaları (`dr_salah_pose_*`) buradan gəlmir — onlar maketin mənbəyidir.
