# SoniCraft Legacy P57 · сверка с 1.10.1

В JAR найдено 361 из 361 исходных шаблонов NBT. Побайтно совпадают 306. В исходном реестре 256 записей, включая транспорт, маркеры и снаряды. Сопоставлено по ID 256. Совпадение ID не доказывает полноту поведения. Разные ID могут реализовывать общую механику.

## Боссы

Критерий отбора — ссылка на ServerBossEvent в классе сущности оригинала. Фазы, награды и доступность арен в игре не проверены.

| Исходный ID | Что найдено в порте |
|---|---|
| `big_arms_boss` | P55 · Call · Modeleggmobile |
| `death_egg_robot` | Совпадает ID |
| `egg_crusher` | Адаптация с отдельными поршнями |
| `egg_drillster_boss` | Класс P53, адаптированный бой |
| `egg_poison_boss` | P55 · Call · eggmobile_poison |
| `egg_wrecker_boss` | P55 · Call · Modelegg_wrecker |
| `eggman_boss` | Класс P53, адаптированный бой |
| `infinite` | Адаптация infinite_boss |
| `mecha_sonic` | Класс P53, адаптированный бой |
| `mephiles` | Класс P53, адаптированный бой |
| `metal_overlord` | Класс P53, адаптированный бой |
| `metal_sonic` | Адаптация metal_sonic_boss |
| `neo_metal_sonic` | Класс P53, адаптированный бой |
| `shiversaw` | Совпадает ID |
| `silver_sonic` | Совпадает ID |
| `super_mecha_sonic` | Класс P53, адаптированный бой |
| `weather_globe_boss` | P55 · Call · eggmobile_weather_globe |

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

Списки сущностей, шаблонов и биомов находятся в каталоге audit архива исходников. Сверка читает классы и ресурсы оригинала, таблицы персонажей и бадников порта. Для отдельных регистраторов использован список ID P54 из кода. Повторный запуск для другой версии требует обновить этот список.

SHA-256 проверенной сборки `25ca725eb49865ff9f2853ec97c13c75e5f77ff9039296560f16bb88e1e43e45`

## Реестр P55

Добавлены 139 классов с отдельными идентификаторами. Для 87 связей есть конвертированная геометрия и текстура. Часть классов использует одну модель с разными текстурами. Количество идентификаторов не равно количеству самостоятельных существ. Служебные записи и отдельные варианты одного персонажа тоже входят в эти 256.

| Группа | ID | Что реализовано |
|---|---|---|
| Friend | 10 | Формы героев с общим поведением союзника. Превращения самого игрока воспроизведены не полностью. |
| Pet | 4 | Чао, Чиз, птица и рыба. Уход и следование за игроком упрощены. |
| Ride | 14 | Транспорт и сиденья, общий контроллер. Особые режимы машин и вооружение техники не перенесены полностью. |
| Foe | 7 | Противники с общим ИИ и отдельными атаками. |
| Shot | 36 | Общий полёт и столкновения. Часть исходных вызывающих процедур отсутствует. |
| Fuse | 5 | Таймер и взрыв без разрушения блоков. |
| Call | 15 | Передача управления другому классу босса или герою. Маркеры старых арен оставлены существующему генератору. |
| Device | 18 | Сенсоры, ловушки и устройства. Часть взаимодействий с блоками и сценами упрощена. |
| Effect | 30 | Эффекты, промежуточные стадии, платформы и визуальные формы. Оригинальные сценарии воспроизведены частично. |

В архиве исходников audit/p55.tsv связывает каждый новый ID с обработчиком и ресурсами. Для проверки реального спавна и переходов нужны игровые тесты.

## Дополнения к генерации P54–P56

| Шаблон | Биом | Шанс на подходящий чанк до проверки места |
|---|---|---|
| neogreenhillloop | neo_green_hill | 1 из 20 |
| neogreenhillbridge | neo_green_hill | 1 из 36 |
| neogreenhillwaterfall | neo_green_hill | 1 из 28 |
| freedomhq | neo_green_hill | 1 из 152 |
| robotropolisbuilding | robotropolis | 1 из 16 |
| eggmanlandbuilding | eggman_land | 1 из 16 |
| castleeggmanbuilding | castle_eggman | 1 из 16 |
| sky_sanctuary_p53 | marble_garden_zone | 1 из 100 |
| shadowchamber | robotropolis, eggman_land | 1 из 52 |
| cybercitywall | robotropolis | 1 из 24 |
| minieggbase | eggman_land, robotropolis, castle_eggman | 1 из 48 |
| babylongarden | neo_green_hill, castle_eggman | 1 из 64 |
| seaside_track54 | seaside_hill_zone | 1 из 6 |
| seaside_hill_palm_tree | seaside_hill_zone | 1 из 3 |
| seaside_hill_small_island | seaside_hill_zone | 1 из 5 |
| popcorn_shop | studiopolis_zone | 1 из 7 |
| studiopolis_garage | studiopolis_zone | 1 из 9 |
| seaside_hill_orca_island | seaside_hill_zone | 1 из 10 |
| animal_capsule_surface56 | green_hill_zone, marble_zone, chemical_plant_zone, spring_yard, casino_night_zone, star_light_zone, studiopolis_zone, emerald_hill_zone, press_garden_zone, night_carnival_zone, hill_top_zone, mirage_saloon_zone, angel_island_jungle, aquatic_ruin_zone, carnival_night_zone, ice_cap_zone, marble_garden_zone, sandopolis_zone, scorched_angel_island_jungle | 1 из 64 |
| barrel_of_doom | carnival_night_zone | 1 из 10 |
| cope_sign | spring_yard | 1 из 13 |
| cpu_sign | spring_yard | 1 из 13 |
| sky_sanctuary_tower | lava_reef_zone | 1 из 17 |
| sky_sanctuary_cloud | lava_reef_zone | 1 из 14 |
| sky_sanctuary_island_1 | lava_reef_zone | 1 из 17 |
| sky_sanctuary_island_2 | lava_reef_zone | 1 из 13 |
| sky_sanctuary_warp_point | lava_reef_zone | 1 из 13 |
| vision_platforms | green_hill_zone, marble_zone, chemical_plant_zone, spring_yard, aquatic_ruin_zone, hill_top_zone, seaside_hill_zone, mirage_saloon_zone, casino_night_zone, star_light_zone, scorched_angel_island_jungle, launch_base_zone, studiopolis_zone, press_garden_zone, night_carnival_zone, angel_island_jungle, marble_garden_zone, mushroom_hill_zone, sandopolis_zone, lava_reef_zone, carnival_night_zone, ice_cap_zone, emerald_hill_zone | 1 из 24 |
| chao_garden | green_hill_zone, emerald_hill_zone, mushroom_hill_zone, angel_island_jungle, marble_garden_zone | 1 из 80 |

Проверены ссылки на биомы и шаблоны 36 правил крупных построек и 56 малых объектов. Это статическая проверка. В игре высота, занятое место и соседние чанки влияют на результат. Для четырёх новых биомов температура равна 0,675.

## Покрытие идентификаторов

Таблица включает маркеры, технические сущности и отдельные формы. По статической таблице сопоставлены все исходные ID. Часть процедур, источников появления и анимаций ещё не перенесена.

## Правила спавна из оригинала

Сверены 56 записей forge:add_spawns с одиночным объектом spawners. Среди записей для имеющихся биомов без совпадения ID осталось 0. Совпадение ID не проверяет частоту и условия появления.


## Что осталось за пределами сверки

У 36 снарядов из таблицы P55 есть визуальные ресурсы. Для 21 ID используются спрайты, для 15 — модели. Список находится в audit/shots57.tsv. Проверка не доказывает вызов каждого снаряда в игре.

Исходные биомы без одноимённой записи в biomes.json порта — blue_sphere_zone, crisis_city_zone, null_space, secret_zone, test_zone.

Для следующих структур нет исходного биома в таблице порта. Это не исключает других способов вызова босса или размещения шаблона.

- blue_spheres_track (blue_sphere_zone)
- infinite_boss (null_space)
- null_space_floor (null_space)
- special_stage_dungeon (secret_zone)
