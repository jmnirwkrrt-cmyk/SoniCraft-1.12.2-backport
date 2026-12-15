# SoniCraft Legacy P53 · сверка с 1.10.1

В JAR найдено 361 из 361 исходных шаблонов NBT. Побайтно совпадают 307. В исходном реестре 256 записей, включая транспорт, маркеры и снаряды. Сопоставлено по ID 115. Совпадение ID не доказывает полноту поведения. Разные ID могут реализовывать общую механику.

## Боссы

Критерий отбора — ссылка на ServerBossEvent в классе сущности оригинала. Фазы, награды и доступность арен в игре не проверены.

| Исходный ID | Что найдено в порте |
|---|---|
| `big_arms_boss` | Адаптация big_arms |
| `death_egg_robot` | Совпадает ID |
| `egg_crusher` | Адаптация с отдельными поршнями |
| `egg_drillster_boss` | Новый класс P53, адаптированный бой |
| `egg_poison_boss` | Адаптация egg_poison |
| `egg_wrecker_boss` | Адаптация egg_wrecker |
| `eggman_boss` | Новый класс P53, адаптированный бой |
| `infinite` | Адаптация infinite_boss |
| `mecha_sonic` | Новый класс P53, адаптированный бой |
| `mephiles` | Новый класс P53, адаптированный бой |
| `metal_overlord` | Новый класс P53, адаптированный бой |
| `metal_sonic` | Адаптация metal_sonic_boss |
| `neo_metal_sonic` | Новый класс P53, адаптированный бой |
| `shiversaw` | Совпадает ID |
| `silver_sonic` | Совпадает ID |
| `super_mecha_sonic` | Новый класс P53, адаптированный бой |
| `weather_globe_boss` | Адаптация weather_globe |

## Структуры

Проверены определения worldgen/structure. Малые объекты из placed_feature в эту таблицу не входят. Наличие пула означает, что описаны части постройки. Для строки с правилом найден также ключ в sites43. Отдельные генераторы могут работать независимо. Размещение в мире требует проверки на новых чанках.

| Оригинал | Ключ порта | Что найдено |
|---|---|---|
| `aquatic_ruin_temple` | aquatictemple | Правило и шаблон |
| `big_arms_arena` | bigarms | Правило и шаблон |
| `blue_spheres_track` | — | Нет исходного биома |
| `casino_night_city` | casino | Пул шаблонов |
| `chao_garden` | chaogarden | Правило и шаблон |
| `chemical_plant_city` | chemical | Пул шаблонов |
| `chemical_plant_mega_mack_pool` | mackpool | Правило и шаблон |
| `death_egg_magnet` | magnet | Правило и шаблон |
| `green_hill_mountain` | ghmountain | Правило и шаблон |
| `hidden_palace` | hidden | Правило и шаблон |
| `hill_top_mountain` | hillmountain | Правило и шаблон |
| `hydrocity_1` | hydrocity | Правило и шаблон |
| `hydrocity_1_scorched` | hydroscorched | Правило и шаблон |
| `infinite_boss` | — | Нет исходного биома |
| `labyrinth_zone` | labyrinth | Правило и шаблон |
| `marble_cave_1` | — | Есть отдельный генератор MarbleDungeonWorldgen. Точное совпадение не проверено |
| `mirage_saloon_bar` | miragebar | Правило и шаблон |
| `mystic_cave_bridge` | mysticbridge | Правило и шаблон |
| `night_carnival_city` | night | Пул шаблонов |
| `null_space_floor` | — | Нет исходного биома |
| `ocean_palace` | oceanpalace | Правило и шаблон |
| `oil_ocean_city` | oilocean | Пул шаблонов |
| `press_garden_factory` | press | Пул шаблонов |
| `scrap_brain_factory` | scrap | Пул шаблонов |
| `seaside_hill_lake` | seasidelake | Правило и шаблон |
| `special_stage_dungeon` | — | Нет исходного биома |
| `spring_yard_city` | spring | Пул шаблонов |
| `star_light_city` | starlight | Пул шаблонов |
| `studiopolis_city` | studiopolis | Пул шаблонов |
| `tails_lab` | tailslab | Пул шаблонов |

## Методика

Списки сущностей, шаблонов и биомов находятся в каталоге audit архива исходников. Сверка читает классы и ресурсы оригинала, таблицы персонажей и бадников порта. Для отдельных регистраторов использован список ID P53 из кода. Повторный запуск для другой версии требует обновить этот список.

SHA-256 проверенной сборки `bdb7b73cf99a1bca47e9f6d068e1fabcfb24989139fe63e0393b44f169447e49`

## Дополнения к генерации P53

| Шаблон | Биом | Шанс на подходящий чанк до проверки места |
|---|---|---|
| neogreenhillloop | neo_green_hill | 1 из 7 |
| neogreenhillbridge | neo_green_hill | 1 из 11 |
| neogreenhillwaterfall | neo_green_hill | 1 из 9 |
| freedomhq | neo_green_hill | 1 из 40 |
| robotropolisbuilding | robotropolis | 1 из 5 |
| eggmanlandbuilding | eggman_land | 1 из 5 |
| castleeggmanbuilding | castle_eggman | 1 из 6 |
| sky_sanctuary_p53 | marble_garden_zone | 1 из 100 |

Проверены ссылки на биомы и шаблоны 36 правил крупных построек и 35 малых объектов. Это статическая проверка. В игре высота, занятое место и соседние чанки влияют на результат. Для четырёх новых биомов температура равна 0,675.

## Оставшиеся расхождения по ID

Таблица включает маркеры, технические сущности и отдельные формы. Отсутствие отдельной записи не всегда означает отсутствие действия.

### AMBIENT · 2

`escher_bird`, `escher_fish`

### CREATURE · 19

`tails_flying`, `cyclone`, `tails_cyclone`, `sonic_ball_form`, `super_sonic_ball_form`, `hint_orb_entity`, `blast_processing_primed`, `tails_swipe`, `cheese`, `mecha_sonic_ball_form`, `super_tails`, `super_knuckles`, `burning_blaze`, `hero_character_spawner`, `ball_hog_bomb_entity`, `super_sonic`, `hyper_sonic`, `super_shadow`, `orbinaut_unidasu`

### MISC · 34

`badnik_blaster_controller_projectile`, `cyclone_turret_projectile`, `infinite_blaster_controller_projectile`, `egg_gun_projectile`, `eggrobo_gun_projectile`, `mecha_sonic_projectiles_projectile`, `super_flicky_projectile`, `death_egg_robot_projectile_projectile`, `ball_hog_bomb_projectile`, `iblis_spikeball_projectile`, `omega_bullet_projectile`, `mephiles_projectile_projectile`, `scepter_of_darkness_projectile`, `pk_wooden_container_projectile_projectile`, `psychic_knife_projectile`, `pk_steel_container_projectile_projectile`, `pk_explosive_crate_projectile_projectile`, `pk_blue_crate_projectile_projectile`, `shuriken_star_projectile`, `gum_bubble_trigger`, `metal_overlord_claw_missile_projectile`, `metal_overlord_spine_missile_projectile`, `metal_overlord_fire_projectile`, `badnik_coconut_projectile`, `egg_crusher_bulb_energy_orb_projectile`, `rexon_bullet_projectile`, `crabmeat_bullet_projectile`, `unidasu_spikeball_projectile`, `labyrinth_gargoyle_fireball_projectile`, `item_capsule_blaster_projectile`, `shutterbug_flash_trigger`, `canister_film_reel_projectile`, `egg_poison_projectile`, `booster_engine_projectile`

### MONSTER · 81

`caterkiller_head`, `caterkiller_body`, `air_bubble`, `death_egg_robot_damaged`, `magnet_effect`, `escaping_eggman`, `eggman_entity_magnet`, `cpz_metal_sonic_death_trigger`, `popcorn`, `camera_entity`, `cheese_entity_magnet`, `ring_spawner_outline`, `speed_star`, `blank_race_car`, `royal_chariot`, `whirlwind_sport`, `dark_reaper`, `pink_cabriolet`, `lip_spyder`, `land_breaker`, `mecha_sonic_ring`, `egg_drillster`, `marble_fireball`, `sonic_player_model`, `werehog`, `avatar_player`, `vision_target`, `emerald_power_pickaxe`, `pk_wooden_container`, `pk_steel_container`, `pk_explosive_crate`, `pk_blue_crate`, `silver_sonic_spawnpoint`, `death_egg_robot_spawnpoint`, `big_arms_spawnpoint`, `metal_sonic_spawnpoint`, `bobsled_entity`, `neo_metal_sonic_transform`, `metal_slime_block_flying`, `metal_overlord_defeated`, `metal_overlord_claw_missile_entity`, `metal_overlord_spine_missile_entity`, `metal_overlord_crystal_cage`, `rexon_head`, `egg_crusher_spawnpoint`, `egg_crusher_bulb_entity`, `egg_crusher_bulb_energy_orb_entity`, `player_proximity_sensor_entity`, `labyrinth_gargoyle_entity`, `marble_crusher_cylinder_entity`, `scrap_brain_crusher_cylinder_entity`, `mirage_saloon_bar_stool_seat`, `hornet_van`, `weather_globe_sensor_entity`, `weather_globe_tv_screen_entity`, `eggman_boss_damaged`, `weather_globe_effect_spawn`, `studiopolis_egg_tv_poster_flying`, `blue_booster`, `studiopolis_tv_antennae_entity`, `weather_globe_spawnpoint`, `weather_globe_rain_cloud`, `weather_globe_lightning`, `blue_blobs`, `egg_poison_mega_mack`, `egg_poison_spawnpoint`, `egg_spiker_spawnpoint`, `eggman_bomb`, `star_light_fan_entity`, `death_egg_robot_player`, `death_egg_robot_bomb`, `air_bubble_spawner_entity`, `chao`, `capsule_core_entity`, `spinning_chaos_emeralds`, `spinning_super_emeralds`, `night_carnival_switch_entity`, `shiversaw_spawnpoint`, `asteron_platform`, `press_garden_wood_chipper_entity`, `woodrow_bomb`

### WATER_CREATURE · 1

`chopper`

## Правила спавна из оригинала

Сверены 56 записей forge:add_spawns с одиночным объектом spawners. Среди записей для имеющихся биомов без совпадения ID осталось 0. Совпадение ID не проверяет частоту и условия появления.

