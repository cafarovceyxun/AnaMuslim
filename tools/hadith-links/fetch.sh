#!/usr/bin/env bash
# Canlı bazadan hədis cədvəllərini JSONL kimi çıxarır (yalnız oxuma) — build_links.py-nin girişi.
#
#     bash fetch.sh <giriş qovluğu>
set -euo pipefail

out=${1:?giriş qovluğu yazılmayıb}
mkdir -p "$out"

dump() {
  ssh -n -i ~/.ssh/oracle_cafarovceyxun ubuntu@130.61.171.105 \
    "sudo docker exec supabase-db psql -U postgres -d postgres -X -At -c 'select row_to_json(t) from (select * from public.$1 order by 1) t'" \
    > "$out/$2.jsonl.part"
  [ -s "$out/$2.jsonl.part" ] || { echo "$1: boş cavab" >&2; exit 1; }
  mv "$out/$2.jsonl.part" "$out/$2.jsonl"
  echo "$1: $(wc -l < "$out/$2.jsonl" | tr -d ' ') sətir"
}

pids=()
dump hadith_volume volumes & pids+=($!)
dump hadith_book books & pids+=($!)
dump hadith_chapter chapters & pids+=($!)
dump hadith_sub_chapter subchapters & pids+=($!)
dump hadith hadith & pids+=($!)
rc=0
for p in "${pids[@]}"; do wait "$p" || rc=1; done
exit $rc
