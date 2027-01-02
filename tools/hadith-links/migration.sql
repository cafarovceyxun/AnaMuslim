-- Hədis ↔ ayə/surə bağlantıları: oxucuda ayənin və surənin altında «N hədis», hədis kartında isə ayə çipləri.
--
-- Əsas serverə (Oracle) VƏ ehtiyata (Frankfurt) tətbiq olunur: ehtiyatda cədvəl olmasa gecəlik köçürmə dayanır.
-- Sətirlər: build_links.py → links_seed.sql (yalnız əsas serverə; ehtiyata gecə özü köçür).

begin;

create table public.hadith_verse_link (
  id         bigint generated always as identity primary key,
  -- Hədis silinəndə bağı da silinir: tətbiq bağları öz bazasındakı hədislərə görə süzür, yetim sətir isə heç nəyə yaramaz.
  hadith_id  bigint      not null references public.hadith (id) on delete cascade,
  chapter_no integer     not null,
  verse_no   integer,
  verse_end  integer,
  kind       text        not null,
  -- Eyni hədisin başqa yerdə təkrarı: siyahıda göstərilmir, hədisin öz kartında isə ayəsi görünür.
  is_repeat  boolean     not null default false,
  -- null = generatorun sətri (yenidən qurulanda silinib yazılır), dolu = adminin əl ilə yazdığı (toxunulmur).
  created_by uuid        default auth.uid() references auth.users (id) on delete set null,
  created_at timestamptz not null default now(),
  constraint hadith_verse_link_kind_check check (kind in ('revelation', 'quote', 'chapter', 'surah')),
  constraint hadith_verse_link_chapter_check check (chapter_no between 1 and 114),
  constraint hadith_verse_link_verse_check check (verse_no is null or verse_no >= 1),
  -- `case`: null müqayisə CHECK-dən keçməsin (docs/DEVELOPMENT.md → «CHECK NULL-da KEÇİR»).
  constraint hadith_verse_link_shape check (
    case kind
      when 'surah' then verse_no is null and verse_end is null
      else verse_no is not null and (verse_end is null or verse_end > verse_no)
    end
  )
);

create unique index hadith_verse_link_unique on public.hadith_verse_link
  (hadith_id, chapter_no, coalesce(verse_no, 0), coalesce(verse_end, 0));
create index hadith_verse_link_verse_idx on public.hadith_verse_link (chapter_no, verse_no);

alter table public.hadith_verse_link enable row level security;

revoke all on public.hadith_verse_link from anon, authenticated;
grant select on public.hadith_verse_link to anon;
grant select, insert, update, delete on public.hadith_verse_link to authenticated;

create policy hadith_verse_link_read on public.hadith_verse_link for select to anon, authenticated using (true);

-- Admin şərti Namaz bələdçisinin siyasətindən oxunur — ünvan repoda saxlanmır.
do $$
declare
  admin_check text;
begin
  select pg_get_expr(polqual, polrelid) into strict admin_check
  from pg_policy where polname = 'salah_evidence_write_admin';
  execute format(
    'create policy hadith_verse_link_write_admin on public.hadith_verse_link to authenticated using (%s) with check (%s)',
    admin_check, admin_check);
end $$;

commit;

notify pgrst, 'reload schema';
