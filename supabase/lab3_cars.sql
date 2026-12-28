-- Лаба 3: таблица автомобилей для экранов «Главная» и «Результаты поиска».
-- Выполнить в Supabase: SQL Editor → New query → вставить → Run (после setup.sql).

create table if not exists public.cars (
    id             bigint generated always as identity primary key,
    brand          text    not null,
    model          text    not null,
    price_per_day  integer not null,
    transmission   text    not null, -- «А/Т» или «М/Т»
    fuel           text    not null, -- «Бензин», «Дизель», «Электро»
    seats          integer not null default 5,
    image_url      text,             -- ссылка на картинку (можно оставить пустой)
    created_at     timestamptz not null default now()
);

alter table public.cars enable row level security;

-- Список машин могут смотреть все вошедшие пользователи
drop policy if exists "cars_select_all" on public.cars;
create policy "cars_select_all" on public.cars
    for select to authenticated using (true);

-- Тестовые данные
insert into public.cars (brand, model, price_per_day, transmission, fuel, seats)
select * from (values
    ('Mercedes-Benz', 'S 500 Sedan', 2500, 'А/Т', 'Бензин', 5),
    ('BMW', 'X5 xDrive40i', 2200, 'А/Т', 'Бензин', 5),
    ('Audi', 'A6 Allroad', 1900, 'А/Т', 'Дизель', 5),
    ('Toyota', 'Camry', 1200, 'А/Т', 'Бензин', 5),
    ('Kia', 'Rio', 700, 'М/Т', 'Бензин', 5),
    ('Hyundai', 'Solaris', 750, 'А/Т', 'Бензин', 5),
    ('Tesla', 'Model 3', 2000, 'А/Т', 'Электро', 5),
    ('Volkswagen', 'Polo', 800, 'М/Т', 'Бензин', 5),
    ('Lada', 'Vesta', 600, 'М/Т', 'Бензин', 5),
    ('Toyota', 'Land Cruiser 300', 3500, 'А/Т', 'Дизель', 7)
) as v(brand, model, price_per_day, transmission, fuel, seats)
where not exists (select 1 from public.cars);

-- Профиль: пользователь может поменять аватар в том же bucket «documents»
-- (политики insert/update/select для своей папки уже созданы в setup.sql)
