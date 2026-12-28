-- Лаба 5: автомобили, которые пользователи сдают в аренду («Подключить свой автомобиль»).
-- Выполнить в Supabase: SQL Editor → New query → вставить → Run (после setup.sql).

create table if not exists public.user_cars (
    id           uuid primary key,          -- id создаёт приложение, поэтому повторная отправка не делает дубль
    owner_id     uuid    not null references auth.users (id) on delete cascade,
    address      text    not null,
    year         integer not null check (year between 1950 and 2100),
    brand        text    not null,
    model        text    not null,
    transmission text    not null,
    mileage      integer not null check (mileage >= 0),
    description  text    not null,
    photo_paths  text[]  not null default '{}', -- пути к фото в bucket «documents»
    status       text    not null default 'approved',
    created_at   timestamptz not null default now()
);

-- Пользователь видит, добавляет и меняет только свои машины
alter table public.user_cars enable row level security;

drop policy if exists "user_cars_select_own" on public.user_cars;
create policy "user_cars_select_own" on public.user_cars
    for select to authenticated using (auth.uid() = owner_id);

drop policy if exists "user_cars_insert_own" on public.user_cars;
create policy "user_cars_insert_own" on public.user_cars
    for insert to authenticated with check (auth.uid() = owner_id);

drop policy if exists "user_cars_update_own" on public.user_cars;
create policy "user_cars_update_own" on public.user_cars
    for update to authenticated using (auth.uid() = owner_id) with check (auth.uid() = owner_id);

grant select, insert, update on public.user_cars to authenticated;

-- Фото лежат в bucket «documents» в папке <id пользователя>/cars/<id машины>/,
-- права на свою папку уже выданы в setup.sql.

-- Чтобы API сразу увидел новую таблицу
notify pgrst, 'reload schema';
