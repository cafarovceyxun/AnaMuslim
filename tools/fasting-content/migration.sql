-- Oruc bələdçisinin dəlil cədvəli. Forma `salah_evidence` ilə eynidir (eyni sütunlar, CHECK-lər, indekslər,
-- trigger, hüquqlar); fərq yalnız `kind`-dədir: «women» növü yoxdur.
--
-- Əsas serverə (Oracle) VƏ ehtiyata (Frankfurt) tətbiq olunur: ehtiyatda cədvəl olmasa gecəlik köçürmə dayanır.
-- Sətirlər: evidence.py → fasting_seed.sql (yalnız əsas serverə; ehtiyata gecə özü köçür).

begin;

create table public.fasting_evidence (
  id              bigint generated always as identity primary key,
  topic           text        not null,
  kind            text        not null default 'evidence',
  source_type     text        not null,
  hadith_id       bigint,
  chapter_no      integer,
  verse_no        integer,
  verse_end       integer,
  text_ar         text        not null,
  text_az         text        not null,
  transliteration text,
  note            text,
  source          text,
  sort_no         integer     not null default 0,
  created_by      uuid        default auth.uid() references auth.users (id) on delete set null,
  created_at      timestamptz not null default now(),
  updated_at      timestamptz not null default now(),
  constraint fasting_evidence_kind_check check (kind in ('evidence', 'dhikr')),
  constraint fasting_evidence_source_type_check check (source_type in ('hadith', 'quran')),
  constraint fasting_evidence_topic_shape check (topic ~ '^[a-z][a-z0-9_]{0,39}$'),
  constraint fasting_evidence_text_ar_len check (char_length(text_ar) between 1 and 6000),
  constraint fasting_evidence_text_az_len check (char_length(text_az) <= 6000),
  constraint fasting_evidence_transliteration_len check (transliteration is null or char_length(transliteration) between 1 and 6000),
  constraint fasting_evidence_note_len check (note is null or char_length(note) <= 2000),
  constraint fasting_evidence_source_len check (source is null or char_length(source) <= 300),
  -- `case`: null müqayisə CHECK-dən keçməsin (docs/DEVELOPMENT.md → «CHECK NULL-da KEÇİR»).
  constraint fasting_evidence_source_shape check (
    case source_type
      when 'hadith' then hadith_id is not null and chapter_no is null and verse_no is null and verse_end is null
      when 'quran' then hadith_id is null and chapter_no is not null and chapter_no between 1 and 114
        and verse_no is not null and verse_no >= 1 and (verse_end is null or verse_end >= verse_no)
      else false
    end
  )
);

create unique index fasting_evidence_unique on public.fasting_evidence
  (topic, md5(text_ar), coalesce(hadith_id, -1), coalesce(chapter_no, -1), coalesce(verse_no, -1));
create index fasting_evidence_topic_idx on public.fasting_evidence (topic, kind, sort_no, id);
create index fasting_evidence_hadith_idx on public.fasting_evidence (hadith_id) where hadith_id is not null;

create trigger fasting_evidence_set_updated_at before update on public.fasting_evidence
  for each row execute function public.set_dua_updated_at();

alter table public.fasting_evidence enable row level security;

revoke all on public.fasting_evidence from anon, authenticated;
grant select on public.fasting_evidence to anon;
grant select, insert, update, delete on public.fasting_evidence to authenticated;

create policy fasting_evidence_read on public.fasting_evidence for select to anon, authenticated using (true);

-- Admin şərti Namaz bələdçisinin siyasətindən oxunur — ünvan repoda saxlanmır.
do $$
declare
  admin_check text;
begin
  select pg_get_expr(polqual, polrelid) into strict admin_check
  from pg_policy where polname = 'salah_evidence_write_admin';
  execute format(
    'create policy fasting_evidence_write_admin on public.fasting_evidence to authenticated using (%s) with check (%s)',
    admin_check, admin_check);
end $$;

commit;

notify pgrst, 'reload schema';
