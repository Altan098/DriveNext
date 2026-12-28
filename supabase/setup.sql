-- DriveNext: таблица пользователей и хранилище документов.
-- Выполнить один раз в Supabase: SQL Editor → New query → вставить → Run.

-- 1. Анкета пользователя (id совпадает с id в auth.users)
create table if not exists public.users (
    id                  uuid primary key references auth.users (id) on delete cascade,
    email               text        not null,
    last_name           text        not null,
    first_name          text        not null,
    middle_name         text,
    birth_date          date        not null,
    gender              text        not null check (gender in ('male', 'female')),
    license_number      varchar(10) not null check (char_length(license_number) = 10),
    license_issue_date  date        not null,
    avatar_path         text,
    license_photo_path  text        not null,
    passport_photo_path text        not null,
    created_at          timestamptz not null default now()
);

-- Row Level Security: пользователь видит и меняет только свою строку
alter table public.users enable row level security;

drop policy if exists "users_select_own" on public.users;
create policy "users_select_own" on public.users
    for select to authenticated using (auth.uid() = id);

drop policy if exists "users_insert_own" on public.users;
create policy "users_insert_own" on public.users
    for insert to authenticated with check (auth.uid() = id);

drop policy if exists "users_update_own" on public.users;
create policy "users_update_own" on public.users
    for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);

-- 2. Закрытый bucket для фото профиля, ВУ и паспорта
insert into storage.buckets (id, name, public)
values ('documents', 'documents', false)
on conflict (id) do nothing;

-- Файлы лежат в папке <id пользователя>/..., доступ — только к своей папке
drop policy if exists "documents_insert_own" on storage.objects;
create policy "documents_insert_own" on storage.objects
    for insert to authenticated
    with check (bucket_id = 'documents' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "documents_select_own" on storage.objects;
create policy "documents_select_own" on storage.objects
    for select to authenticated
    using (bucket_id = 'documents' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "documents_update_own" on storage.objects;
create policy "documents_update_own" on storage.objects
    for update to authenticated
    using (bucket_id = 'documents' and (storage.foldername(name))[1] = auth.uid()::text);
