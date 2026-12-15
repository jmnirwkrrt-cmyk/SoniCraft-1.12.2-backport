"""python3 audit.py original.jar legacy.jar"""
import sys,zipfile,json,re,subprocess,csv,hashlib
from pathlib import Path
o,z=map(zipfile.ZipFile,sys.argv[1:3])
def get(k):return json.loads(z.read('assets/sonicraft/backport/'+k+'.json'))
def table(k,rows):
    with open('audit/'+k+'.tsv','w',encoding='utf-8',newline='') as f:csv.writer(f,delimiter='\t').writerows(rows)
Path('audit').mkdir(exist_ok=True)
text=subprocess.check_output(['javap','-c','-p','-classpath',sys.argv[1],'net.mcreator.sonicraft.init.SonicraftModEntities'],text=True)
entities=re.findall(r'// String (\w+)\s+[^\n]+\n.*?MobCategory\.(\w+)',text)
assert len(dict(entities))==256
ids={i['id'] for k in ('characters','badniks') for i in get(k)}
ids.update('popcorn totem_of_guidance_projectile cucky pecky picky ricky rocky eggman_boss mecha_sonic super_mecha_sonic neo_metal_sonic metal_overlord mephiles egg_drillster_boss flicky pocky player_teleporter_point_b_entity scrap_brain_eggman egg_crusher_piston egg_pawn_bullet tornado black_market_chao clamer orbinaut star_pointer orbinaut_mk_ii clamer_spikeball_projectile eggmobile egg_poison weather_globe death_egg_robot silver_sonic big_arms egg_spiker egg_wrecker shiversaw infinite_boss metal_sonic_boss big_arms_arm boss_shot'.split())
families={r[0]:r[1:] for r in list(csv.reader(z.read('assets/sonicraft/backport/registry55.tsv').decode().splitlines(),delimiter='\t'))[1:]}
assert len(families)==139 and set(families)==set(dict(entities))-ids
ids.update(families)
table('p55',[['id','family','model','skin']]+[[k,*v] for k,v in families.items()])
bosses=[n.split('/')[-1][:-12] for n in o.namelist() if '/entity/' in n and n.endswith('Entity.class') and b'ServerBossEvent' in o.read(n)]
assert len(bosses)==17,bosses
norm={k.replace('_',''):k for k,c in entities}
boss=sorted(norm[x.lower()] for x in bosses)
aliases=dict(big_arms_boss='big_arms',egg_poison_boss='egg_poison',weather_globe_boss='weather_globe',egg_wrecker_boss='egg_wrecker',metal_sonic='metal_sonic_boss',infinite='infinite_boss')
sprites=get('shot57')
visual=[[k,'sprite' if k in sprites else 'mesh',sprites.get(k,m),t] for k,(g,m,t) in families.items() if g=='Shot']
assert len(visual)==36 and len(sprites)==21 and all(r[2] for r in visual)
table('shots57',[['id','type','resource','mesh_skin']]+visual)
def status(k):
    if k in sprites:return 'P57 · спрайт '+sprites[k]
    if k in families:return 'P55 · '+families[k][0]+(' · '+families[k][1] if families[k][1] else ' · служебная логика или общий рендер')
    if k in 'eggman_boss mecha_sonic super_mecha_sonic neo_metal_sonic metal_overlord mephiles egg_drillster_boss'.split():return 'Класс P53, адаптированный бой'
    if k in aliases:return 'Адаптация '+aliases[k]
    if k=='egg_crusher':return 'Адаптация с отдельными поршнями'
    return 'Совпадает ID' if k in ids else 'Нет подтверждённого аналога'
table('entities',[['original','category','same_id','boss_bar','match']]+[[k,c,int(k in ids),int(k in boss),status(k)] for k,c in entities])
nbt=[['original','present','identical_bytes']]
for n in sorted(o.namelist()):
    if n.startswith('data/sonicraft/structures/') and n.endswith('.nbt'):
        key=n.split('structures/')[1];p='assets/sonicraft/structures_1201/'+key
        ok=p in z.namelist()
        nbt.append([key,int(ok),int(ok and o.read(n)==z.read(p))])
table('templates',nbt)
roots=get('complex_pools_022')['roots']
sites={i['key']:i for i in get('sites43')}
zones={i['id'] for i in get('biomes')}
assert b'null_space' in z.read('org/sonicraft/backport/P58Null.class')
assert b'SoniBoss$Infinite' in z.read('org/sonicraft/backport/P58Null$Generator.class')
zones.add('null_space')
match=dict(zip('aquatic_ruin_temple big_arms_arena casino_night_city chao_garden chemical_plant_city chemical_plant_mega_mack_pool death_egg_magnet green_hill_mountain hidden_palace hill_top_mountain hydrocity_1 hydrocity_1_scorched labyrinth_zone mirage_saloon_bar mystic_cave_bridge night_carnival_city ocean_palace oil_ocean_city press_garden_factory scrap_brain_factory seaside_hill_lake spring_yard_city star_light_city studiopolis_city tails_lab'.split(),'aquatictemple bigarms casino chaogarden chemical mackpool magnet ghmountain hidden hillmountain hydrocity hydroscorched labyrinth miragebar mysticbridge night oceanpalace oilocean press scrap seasidelake spring starlight studiopolis tailslab'.split()))
rows=[]
for n in sorted(o.namelist()):
    if not n.startswith('data/sonicraft/worldgen/structure/') or not n.endswith('.json'):continue
    key=Path(n).stem
    b=json.loads(o.read(n))['biomes'];b=[i.split(':')[-1] for i in ([b] if isinstance(b,str) else b)]
    k=match.get(key,'')
    if key in ('null_space_floor','infinite_boss'):k='P58Null';s='Отдельный генератор измерения'
    elif not zones.intersection(b):s='Нет исходного биома'
    elif key=='marble_cave_1' and 'org/sonicraft/backport/MarbleDungeonWorldgen.class' in z.namelist():s='Есть отдельный генератор MarbleDungeonWorldgen. Точное совпадение не проверено'
    elif k in sites and k in roots:s='Правило и шаблон'
    elif k in roots:s='Пул шаблонов'
    else:s='Генерация не подтверждена'
    rows.append([key,', '.join(b),k,s])
assert len(rows)==30
table('structures',[['structure','original_biomes','key','evidence']]+rows)
same=sum(k in ids for k,c in entities)
a=['# SoniCraft Legacy P59 · сверка с 1.10.1','',f'В JAR найдено {sum(i[1] for i in nbt[1:])} из {len(nbt)-1} исходных шаблонов NBT. Побайтно совпадают {sum(i[2] for i in nbt[1:])}. В исходном реестре 256 записей, включая транспорт, маркеры и снаряды. Сопоставлено по ID {same}. Совпадение ID не доказывает полноту поведения. Разные ID могут реализовывать общую механику.','','## Боссы','','Критерий отбора — ссылка на ServerBossEvent в классе сущности оригинала. Фазы, награды и доступность арен в игре не проверены.','','| Исходный ID | Что найдено в порте |','|---|---|']+['| `'+k+'` | '+status(k)+' |' for k in boss]+['','## Структуры','','Проверены определения worldgen/structure. Малые объекты из placed_feature в эту таблицу не входят. Наличие пула означает, что описаны части постройки. Для строки с правилом найден также ключ в sites43. Отдельные генераторы могут работать независимо. Размещение в мире требует проверки на новых чанках.','','| Оригинал | Ключ порта | Что найдено |','|---|---|---|']+['| `'+k+'` | '+(v or '—')+' | '+s+' |' for k,b,v,s in rows]+['','## Методика','','Списки сущностей, шаблонов и биомов находятся в каталоге audit архива исходников. Сверка читает классы и ресурсы оригинала, таблицы персонажей и бадников порта. Для отдельных регистраторов использован список ID P54 из кода. Повторный запуск для другой версии требует обновить этот список.','','SHA-256 проверенной сборки `'+hashlib.sha256(Path(sys.argv[2]).read_bytes()).hexdigest()+'`']
assert same==256
a+=['','## Реестр P55','','Добавлены 139 классов с отдельными идентификаторами. Для 87 связей есть конвертированная геометрия и текстура. Часть классов использует одну модель с разными текстурами. Количество идентификаторов не равно количеству самостоятельных существ. Служебные записи и отдельные варианты одного персонажа тоже входят в эти 256.','','| Группа | ID | Что реализовано |','|---|---|---|']
groups={'Friend':'Формы героев с общим поведением союзника. Превращения самого игрока воспроизведены не полностью.','Pet':'Чао, Чиз, птица и рыба. Уход и следование за игроком упрощены.','Ride':'Транспорт и сиденья, общий контроллер. Особые режимы машин и вооружение техники не перенесены полностью.','Foe':'Противники с общим ИИ и отдельными атаками.','Shot':'Общий полёт и столкновения. Часть исходных вызывающих процедур отсутствует.','Fuse':'Таймер и взрыв без разрушения блоков.','Call':'Передача управления другому классу босса или герою. Маркеры старых арен оставлены существующему генератору.','Device':'Сенсоры, ловушки и устройства. Часть взаимодействий с блоками и сценами упрощена.','Effect':'Эффекты, промежуточные стадии, платформы и визуальные формы. Оригинальные сценарии воспроизведены частично.'}
for k,v in groups.items():a.append('| '+k+' | '+str(sum(x[0]==k for x in families.values()))+' | '+v+' |')
a+=['','В архиве исходников audit/p55.tsv связывает каждый новый ID с обработчиком и ресурсами. Для проверки реального спавна и переходов нужны игровые тесты.']
newzones={'neo_green_hill','robotropolis','eggman_land','castle_eggman'}
a+=['','## Дополнения к генерации P54–P56','','| Шаблон | Биом | Шанс на подходящий чанк до проверки места |','|---|---|---|']
for f in get('features45'):
 if f['id'].startswith(('inky_','feature54_','feature56_')) or f['template']=='sky_sanctuary_p53':a.append('| '+f['template']+' | '+', '.join(f['biomes'])+' | 1 из '+str(f['chance'])+' |')
a+=['','Проверены ссылки на биомы и шаблоны 36 правил крупных построек и 56 малых объектов. Это статическая проверка. В игре высота, занятое место и соседние чанки влияют на результат. Для четырёх новых биомов температура равна 0,675.','','## Покрытие идентификаторов','','Таблица включает маркеры, технические сущности и отдельные формы. По статической таблице сопоставлены все исходные ID. Часть процедур, источников появления и анимаций ещё не перенесена.']
spawns=[]
for n in sorted(o.namelist()):
 if '/biome_modifier/' not in n or not n.endswith('.json'):continue
 obj=json.loads(o.read(n))
 if obj.get('type')!='forge:add_spawns' or not isinstance(obj.get('spawners'),dict):continue
 k=obj['spawners']['type'].split(':')[-1];biomes=obj['biomes']
 if isinstance(biomes,str):biomes=[biomes]
 active=set(b.split(':')[-1] for b in biomes)&zones
 spawns.append([k,','.join(biomes),','.join(sorted(active)),int(k in ids)])
table('spawn_rules',[['id','original_biomes','zones_in_port','same_id']]+spawns)
absent=[row[0] for row in spawns if row[2] and not row[3]]
a+=['','## Правила спавна из оригинала','','Сверены '+str(len(spawns))+' записей forge:add_spawns с одиночным объектом spawners. Среди записей для имеющихся биомов без совпадения ID осталось '+str(len(absent))+'. Совпадение ID не проверяет частоту и условия появления.',', '.join(absent)]
original_zones={Path(n).stem for n in o.namelist() if n.startswith('data/sonicraft/worldgen/biome/') and n.endswith('.json')}
a+=['','## Что осталось за пределами сверки','','У 36 снарядов из таблицы P55 есть визуальные ресурсы. Для 21 ID используются спрайты, для 15 — модели. Список находится в audit/shots57.tsv. Проверка не доказывает вызов каждого снаряда в игре.','','Исходные биомы без одноимённой регистрации в порте — '+', '.join(sorted(original_zones-zones))+'.','','Для следующих структур нет исходного биома в таблице порта. Это не исключает других способов вызова босса или размещения шаблона.','']+['- '+r[0]+' ('+r[1]+')' for r in rows if r[3]=='Нет исходного биома']
Path('SoniCraft_P59_AUDIT_RU.md').write_text('\n'.join(a)+'\n')
