-- Лаба 4: адрес, где стоит автомобиль (нужен на экранах «Оформление аренды» и «Бронирование»).
-- Выполнить в Supabase: SQL Editor → New query → вставить → Run (после lab3_cars.sql).

alter table public.cars add column if not exists address text;

update public.cars set address = case model
    when 'S 500 Sedan'      then 'Москва, ул. Тверская, 12'
    when 'X5 xDrive40i'     then 'Москва, Ленинградский пр-т, 39'
    when 'A6 Allroad'       then 'Москва, ул. Арбат, 24'
    when 'Camry'            then 'Москва, Кутузовский пр-т, 30'
    when 'Rio'              then 'Москва, ул. Профсоюзная, 56'
    when 'Solaris'          then 'Москва, ул. Новый Арбат, 15'
    when 'Model 3'          then 'Москва, Пресненская наб., 8'
    when 'Polo'             then 'Москва, ул. Авиамоторная, 8А'
    when 'Vesta'            then 'Москва, Варшавское ш., 87'
    when 'Land Cruiser 300' then 'Москва, Рублёвское ш., 52'
    else address
end;
