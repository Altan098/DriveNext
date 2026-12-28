-- Лаба 3: картинки машин (фото с Wikimedia Commons, свободная лицензия).
-- Выполнить в Supabase: SQL Editor → New query → вставить → Run (после lab3_cars.sql).

update public.cars set image_url = case model
    when 'S 500 Sedan'      then 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/8d/Mercedes-Benz_W223_IMG_3951.jpg/960px-Mercedes-Benz_W223_IMG_3951.jpg'
    when 'X5 xDrive40i'     then 'https://upload.wikimedia.org/wikipedia/commons/thumb/0/03/BMW_G05_45e_IMG_3714.jpg/960px-BMW_G05_45e_IMG_3714.jpg'
    when 'A6 Allroad'       then 'https://upload.wikimedia.org/wikipedia/commons/thumb/3/38/Audi_A6_Allroad_Quattro_C8_IMG_0070.jpg/960px-Audi_A6_Allroad_Quattro_C8_IMG_0070.jpg'
    when 'Camry'            then 'https://upload.wikimedia.org/wikipedia/commons/thumb/a/ac/2018_Toyota_Camry_%28ASV70R%29_Ascent_sedan_%282018-08-27%29_01.jpg/960px-2018_Toyota_Camry_%28ASV70R%29_Ascent_sedan_%282018-08-27%29_01.jpg'
    when 'Rio'              then 'https://upload.wikimedia.org/wikipedia/commons/thumb/c/c4/2021_Kia_Rio_3_MHEV_facelift_1.0.jpg/960px-2021_Kia_Rio_3_MHEV_facelift_1.0.jpg'
    when 'Solaris'          then 'https://upload.wikimedia.org/wikipedia/commons/thumb/4/44/2021_Hyundai_Accent_1.4_Value_%28Chile%29_front_view.jpg/960px-2021_Hyundai_Accent_1.4_Value_%28Chile%29_front_view.jpg'
    when 'Model 3'          then 'https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg/960px-Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg'
    when 'Polo'             then 'https://upload.wikimedia.org/wikipedia/commons/thumb/d/d4/2018_Volkswagen_Polo_SE_1.0_Front.jpg/960px-2018_Volkswagen_Polo_SE_1.0_Front.jpg'
    when 'Vesta'            then 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/8d/2024_Lada_Vesta_sedan_white_front.jpg/960px-2024_Lada_Vesta_sedan_white_front.jpg'
    when 'Land Cruiser 300' then 'https://upload.wikimedia.org/wikipedia/commons/thumb/6/6d/2021_Toyota_Land_Cruiser_300_3.4_ZX_%28Colombia%29_front_view_04.png/960px-2021_Toyota_Land_Cruiser_300_3.4_ZX_%28Colombia%29_front_view_04.png'
    else image_url
end;
