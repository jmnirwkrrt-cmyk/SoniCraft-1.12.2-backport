import sys,json,zipfile
from nbt43 import loads,ls,pos
z=zipfile.ZipFile(sys.argv[1])
assert z.testzip() is None
assert len(z.namelist())==len(set(z.namelist()))
assert not any(n.startswith('software/bernie/') for n in z.namelist())
assert json.loads(z.read('mcmod.info'))[0]['version']=='0.1.37-p59'
read=lambda n:json.loads(z.read('assets/sonicraft/backport/'+n+'.json'))
biomes=read('biomes')
assert len(biomes)==29
for i in biomes:
    assert i['temperature']==(0.0 if i['id'] in ('ice_cap_zone','press_garden_zone') else 1.5 if i['id'] in ('mirage_saloon_zone','sandopolis_zone') else .675)
roots=read('complex_pools_022')['roots']
sites={s['key']:s for s in read('sites43')}
target=[k for k in sites if k.startswith(('district48_scrap_brain_factory_building_','studiobuilding'))]
assert len(target)==7 and all(sites[k]['rule'][:2]==[3,1] for k in target)
template=lambda name: loads(z.read('assets/sonicraft/structures_1201/'+name+'.nbt'))
for k in target+['chaogarden']:
    t=template(roots[k])
    assert 0<len(ls(t,'blocks'))<=70000
assert any(e['nbt'][1]['id'][1]=='sonicraft:black_market_chao' for e in ls(t,'entities'))
assert sites['chaogarden']['height']==-8
buttons=0
for n in z.namelist():
    if 'structures_1201/night_carnival_city_' in n and n.endswith('.nbt'):
        t=loads(z.read(n))
        pal=[v['Name'][1] for v in ls(t,'palette')]
        cells={pos(b):pal[b['state'][1]] for b in ls(t,'blocks')}
        for p,block in cells.items():
            if block!='sonicraft:switch_night_carnival':continue
            buttons+=1
            assert any(i=='sonicraft:night_carnival_switch_wireless_connector' and sum(abs(x-y) for x,y in zip(p,q))==1 for q,i in cells.items())
assert buttons==8
changed=0
for n in z.namelist():
    if not n.startswith('assets/sonicraft/loot_tables/') or not n.endswith('.json'):continue
    assert b'"sonicraft:item_box"' not in z.read(n)
    for pool in json.loads(z.read(n))['pools']:
        entries=[e for e in pool['entries'] if e.get('entryName','').startswith('source_entry_3_') and e.get('name','').startswith('sonicraft:item_box_')]
        if not entries: continue
        assert len(entries)==8 and sum(e['weight'] for e in entries) in (10,12)
        for e in entries:assert 'assets/sonicraft/models/item/'+e['name'].split(':')[1]+'.json' in z.namelist()
        print(n);changed+=1
assert changed==2
print('PASS 29 biomes, 7 buildings, garden and trader marker, 8 switches, 2 loot pools')
base='assets/sonicraft/'
for name in ['textures/entities/chao_black_market.png','textures/screens/black_market_gui.png']:
    assert z.read(base+name).startswith(b'\x89PNG')
for lang in ['ru_ru','en_us']:
    labels=z.read(base+'lang/'+lang+'.lang').decode()
    for key in ['sonicraft.market.pay','entity.sonicraft.black_market_chao.name','advancements.black_market_advancement.title']:
        assert key+'=' in labels
assert json.loads(z.read(base+'advancements/black_market_advancement.json'))['rewards']['experience']==1
assert z.read('META-INF/sonicraft-p59/P51Chao.java').count(b'.addBox(')==26
for cls,hook in [('ClientProxy','P51Client'),('EmeraldMenu','P51Shop'),('P50World','P51Shop$Trader'),('P50','P51Door')]:
    assert hook.encode() in z.read('org/sonicraft/backport/'+cls+'.class')
print('PASS market assets, model, translations, advancement and hooks')
for key,zone in [('bigarms','launch_base_zone'),('hidden','lava_reef_zone'),('hydroscorched','scorched_angel_island_jungle')]:
    assert sites[key]['biomes']==[zone] and sites[key]['height']==0
    assert ls(template(roots[key]),'blocks')
assert any(t['template']=='lava_reef_pool' for t in read('features45'))
for lang in ('ru_ru','en_us'):
    lines=[s.split('=',1) for s in z.read(base+'lang/'+lang+'.lang').decode().splitlines() if s.startswith('sonicraft.say.')]
    assert len(dict(lines))==109 and all(s.strip() for k,s in lines)
for cls,hook in [('P51Life','P52Warp'),('P51Client','P52Lift'),('EmeraldMenu','P52Lift'),('P50','P52Speech'),('IslandPortal49','MobiusWorld'),('IslandPortal49$Igniter','MobiusWorld'),('P52Island','orbinaut_mk_ii')]:
    assert hook.encode() in z.read('org/sonicraft/backport/'+cls+'.class'),cls
print('PASS island roots, lava pool, 109 lines per language, WarpDrive, portal, flight and speech hooks')
import struct
char=read('characters')
assert len({c['id'] for c in char})==len({c['javaClass'] for c in char})==71
ns='org/sonicraft/backport/'
actors=z.read(ns+'P53Actors.class')
for c in char[17:]:
    assert c['javaClass'].encode() in actors
    assert any(n.endswith('$'+c['javaClass']+'.class') for n in z.namelist())
    g=json.loads(z.read(base+'geo/'+c['geo']+'.geo.json'))['minecraft:geometry'][0]
    names=[b['name'] for b in g['bones']]
    assert len(set(names))==len(names) and all(b.get('parent') in names+[None] for b in g['bones'])
    d=g['description']
    width,height=struct.unpack('>II',z.read(base+'textures/entities/'+c['texture']+'.png')[16:24])
    assert width*d['texture_height']==height*d['texture_width']
    a=json.loads(z.read(base+'animations/'+c['geo']+'.animation.json'))['animations']
    assert {'idle','walk',*c['clips']}<=set(a),c['id']
    assert all(n in names for clip in a.values() for n in clip.get('bones',{})),c['id']
    for lang in ('ru_ru','en_us'):
        assert ('entity.sonicraft.'+c['id']+'.name=').encode() in z.read(base+'lang/'+lang+'.lang')
assert next(x['texture'] for x in char if x['id']=='possessed_amy')=='possessedamyrosetexture'
assert len([c for c in char if c['id'].startswith('e_')])==14
block_ids={b['id'] for b in read('blocks')}
for k in ['sally','lanolin','tangle','whisper']:assert 'item_box_'+k not in block_ids
for name in ['Drill','Mecha','Super','Dark','Neo','Overlord','Doctor']:
    assert ('P53Boss$'+name).encode() in z.read(ns+'BossRenderers.class')
assert b'P53Boss' in z.read(ns+'BossRoster.class')
assert b'P53Zones' in z.read(ns+'Features45.class')
assert b'P53Rescue' in z.read(ns+'GroundBadnik.class')
assert b'Ah, shit, here we go again...' in z.read(ns+'P53Friends.class')
print('PASS 53 added actor definitions, models, textures, animation bones, languages, 7 boss bindings and rescue hook')
zones={b['id'] for b in biomes}
assert set(['castle_eggman','neo_green_hill','eggman_land','robotropolis'])<=set(read('mobius_zones'))<=zones
features=read('features45')
assert len({f['id'] for f in features})==len(features)==56
assert len(sites)==36
for item in features+list(sites.values()):
    assert set(item['biomes'])&zones
    if 'chance' in item:assert item['chance']>0
    else:assert item['rule'][0]>item['rule'][1]>=0
    k=item['template'] if 'template' in item else roots[item['key']]
    t=template(k)
    assert 0<len(ls(t,'blocks'))<=70000,k
    assert all(name in block_ids or name=='solid_structure_void' for name in (b['Name'][1][10:] for b in ls(t,'palette') if b['Name'][1].startswith('sonicraft:'))),k
    if item.get('id','').startswith('inky_'):
        assert all(b['Name'][1].split(':')[0] in ('sonicraft','minecraft') for b in ls(t,'palette'))
        assert not ls(t,'entities')
        assert all(all(0<=a<dim for a,dim in zip(pos(b),ls(t,'size'))) for b in ls(t,'blocks'))
print('PASS 36 site roots and 56 features, biome references, palettes, new structure bounds')
cat=set(z.read(base+'backport/structures_catalog.txt').decode().splitlines())
assert {f['template'] for f in features}|set(roots.values())<=cat
assert all(base+'structures_1201/'+n+'.nbt' in z.namelist() for n in cat)
for lang in ['ru_ru','en_us']:
    labels=z.read(base+'lang/'+lang+'.lang').decode().splitlines()
    for stem,total in [('sonicraft.order.',72),('sonicraft.refuse.',18)]:
        keys=[s.split('=',1) for s in labels if s.startswith(stem)]
        assert len(dict(keys))==len({v for _,v in keys})==total
    for speaker in [line.split('|')[0] for line in open('orders.tsv')]:
        assert any(l.startswith('entity.sonicraft.'+speaker+'.name=') for l in labels),speaker
for k in ('studiopolis_clapperboard_spring','studiopolis_interior_clapperboard_spring'):
    states=json.loads(z.read(base+'blockstates/'+k+'.json'))['variants']
    for i in range(2):
        for d in ('north','east','south','west','up','down'):
            assert 'blockstate='+str(i)+',facing='+d in states
assert read('biome_music')['robotropolis']==read('biome_music')['scrap_brain_zone']
assert set(read('biome_music'))==zones
assert sites['labyrinth']['height']==-48 and roots['labyrinth']=='labyrinth_entry54'
for k in ('labyrinth_entry54','seaside_track54'):
    t=template(k)
    cells={pos(b):ls(t,'palette')[b['state'][1]]['Name'][1] for b in ls(t,'blocks')}
    assert len(cells)==len(ls(t,'blocks')) and all(all(0<=a<d for a,d in zip(q,ls(t,'size')))for q in cells)
    if k=='labyrinth_entry54':
        assert all(cells[17,y,17]=='minecraft:air' for y in range(45,55))
        assert list(cells.values()).count('minecraft:jigsaw')==3
for k,id_,count in [('studiopolis_garage','hornet_van',1),('studiopolis_city_building_2','hornet_van',1),('popcorn_shop','popcorn',38)]:
    assert sum(e['nbt'][1]['id'][1]=='sonicraft:'+id_ for e in ls(template(k),'entities'))==count
    assert ('sonicraft:'+id_).encode() in z.read(ns+'P50World.class')
for cls,token in [('LegacyCharacter$Tails','P52Lift'),('P52Lift','field_191988_bg'),('P53Friends','techguns:teslagun'),('P53Friends','roughtweaks'),('P53Friends$Shop','IMerchant'),('CityComplexWorldgen','P54Studio'),('Physics43','func_70634_a')]:
    assert token.encode() in z.read(ns+cls+'.class'),(cls,token)
print('PASS catalog, music, 180 localized replies, clapper states, labyrinth shaft, Seaside, van and popcorn markers, flight and trade')

assert b'net/minecraft/entity/NpcMerchant' not in z.read(ns+'P53Friends$Shop.class')
import csv,io
roster=list(csv.DictReader(io.StringIO(z.read(base+'backport/registry55.tsv').decode()),delimiter='\t'))
assert len(roster)==len({r['id']for r in roster})==139
mapping=z.read(ns+'P55List.class')
for r in roster:
    assert r['id'].encode() in mapping
    cls=''.join(s.title()for s in r['id'].split('_'))
    assert ns+'P55List$'+cls+'.class' in z.namelist()
    if r['model']:
        assert base+'textures/entities/p55/'+r['skin']+'.png' in z.namelist()
        lines=z.read(base+'p55/'+r['model'].lower()+'.txt').decode().splitlines()
        assert all(int(x)>0 for x in lines[0].split())
        part=boxes=0
        for line in lines[1:]:
            a=line.split()
            if a[0]=='p':
                assert len(a)==9 and -1<=int(a[2])<part
                part+=1
            else:
                assert a[0]=='b' and len(a)==11 and part and min(map(float,a[7:10]))>=0
                boxes+=1
        assert boxes>0,r['id']
for n in [n for n in z.namelist() if '/village/mobian_' in n]:
    lines=z.read(n).decode().splitlines()
    dims=list(map(int,lines[0].split()));built={}
    for line in lines[1:]:
        x,y,q,b,meta=line.split();p=tuple(map(int,[x,y,q]))
        assert p not in built and all(0<=a<d for a,d in zip(p,dims))
        assert b.startswith('minecraft:') or (b.startswith('sonicraft:') and b[10:] in block_ids)
        built[p]=(b,int(meta))
    for (x,y,q),(b,m) in built.items():
        if b=='minecraft:wooden_door' and m<8:assert built[x,y+1,q][0]==b and built[x,y+1,q][1]>=8
assert len([n for n in z.namelist() if '/village/mobian_' in n])==5
assert b'field_70963_i' in z.read(ns+'P55Town$Resident.class')
assert b'func_90011_a' in z.read(ns+'P55Town$Resident.class')
assert b'func_190672_a' in z.read(ns+'P55Town$Resident.class')
assert b'net/minecraft/entity/passive/EntityVillager' in z.read(ns+'P55Town$Resident.class')
assert b'P55Model' in z.read(ns+'P51Client.class') and b'P55Render' in z.read(ns+'P51Client.class')
assert len([n for n in z.namelist() if n.startswith(base+'recipes/p55_')])==10
print('PASS 139 entity bindings, model hierarchy and skins, 10 recipes, five village plans, wooden door pairs, trade and child hooks')
from collections import Counter
import re
for lang in ['ru_ru','en_us']:
    labels=dict(l.split('=',1) for l in z.read(base+'lang/'+lang+'.lang').decode().splitlines() if '=' in l)
    for k in block_ids:
        val=labels['tile.sonicraft.'+k+'.name']
        assert val.strip() and ('=' not in val),k
        if lang=='ru_ru':assert re.search('[а-яА-ЯёЁ]',val),(k,val)
print('PASS',len(block_ids),'RU/EN block labels')
for f in features:
    if f['id'].startswith('inky_'):
        t=template(f['template'])
        pal=[b['Name'][1] for b in ls(t,'palette')]
        cells=Counter(pal[b['state'][1]] for b in ls(t,'blocks'))
        assert cells['minecraft:chest']<=1 and not cells['minecraft:iron_block']
        assert not any('shulker_box' in k for k in cells)
assert {'animal_capsule_surface56','seaside_hill_orca_island','chao_garden'}<={f['template'] for f in features}
for name in ['animal_capsule','animal_capsule_p48']:
    t=template(name)
    assert [b['nbt'][1]['id'][1] for b in ls(t,'entities')]==['sonicraft:capsule_core_entity']
    assert all(not b.get('Properties',(10,{}))[1].get('waterlogged') for b in ls(t,'palette'))
for name in ['chao_garden','seaside_track54']:
    t=template(name)
    cells={pos(b):ls(t,'palette')[b['state'][1]]['Name'][1] for b in ls(t,'blocks')}
    x,y,a=ls(ls(t,'entities')[0],'blockPos')
    assert all(cells.get((x,y+i,a),'minecraft:air')=='minecraft:air' for i in [0,1]),(name,x,y,a)
    assert cells[(x,y-1,a)]!='minecraft:air'
for name in ['cpz_factory_1','cpz_factory_2','chemical_plant_building_1_extension','chemical_plant_building_2','chemical_plant_building_3']:
    t=template(name);pal=[b['Name'][1] for b in ls(t,'palette')]
    cells={pos(b):pal[b['state'][1]] for b in ls(t,'blocks')}
    for (x,y,a),b in cells.items():
        if b=='sonicraft:cpz_syringe_needle':assert cells[(x,y-1,a)].startswith('sonicraft:mega_mack_block')
assert b'__no_liquid_conversion__' in z.read(ns+'StructurePort.class')
assert b'P56World' in z.read(ns+'StructurePort.class')
assert b'P56Friends' in z.read(ns+'CharacterMonitor43.class')
assert b'P55Actors' in z.read(ns+'EggPawn46.class')
assert b'P56Siege$Miner' in z.read(ns+'P55Actors.class')
assert z.read(base+'p55/pick56.txt').startswith(b'128 128')
assert struct.unpack('>II',z.read(base+'textures/entities/p55/pick56.png')[16:24])==(128,128)
for name in ['cabinet56','cabinet56_screen']:
    m=json.loads(z.read(base+'models/block/'+name+'.json'))
    assert m['elements']
    for tex in m['textures'].values():
        if tex.startswith('#'):
            assert tex[1:] in m['textures'];continue
        assert base+'textures/'+tex.split(':')[1]+'.png' in z.namelist()
print('PASS Inky loot cap, Mobius sites, capsule, merchant and sled clearance, Mega Mack, miner mesh, cabinet assets and hooks')
import struct
shots=read('shot57')
assert shots['egg_gun_projectile']=='badnik_bullet' and shots['eggrobo_gun_projectile']=='eggrobo_bullet'
assert 'egg_gun_projectile' in z.read(ns+'P55List$EggGunProjectile.class').decode('latin1')
assert b'P55Actors$Shot' in z.read(ns+'P55List$EggGunProjectile.class')
assert b'P55List$EggGunProjectile' in z.read(ns+'P55Actors.class')
assert b'P57Sprites' in z.read(ns+'P55Render.class')
for c in ['EggPawn46','P55Combat']:
 assert b'egg_gun_projectile' in z.read(ns+c+'.class')
assert b'egg_pawn_bunny' in z.read(ns+'P55Combat.class')
assert z.read('assets/sonicraft/sounds/p57/eggpawn.shot.ogg').startswith(b'OggS')
assert json.loads(z.read('assets/sonicraft/sounds.json'))['fleets57']['sounds']==['sonicraft:p57/eggpawn.shot']
rows=[s.split('\t') for s in z.read('assets/sonicraft/backport/registry55.tsv').decode().splitlines()[1:] if '\tShot\t' in s]
assert len(rows)==36 and {r[0] for r in rows if not r[2]}==set(shots)
for k,g,m,t in rows:
 if m:
  assert z.read('assets/sonicraft/p55/'+m.lower()+'.txt')
  assert z.read('assets/sonicraft/textures/entities/p55/'+t+'.png')
 else:
  fn='assets/sonicraft/textures/shot57/'+shots[k]+'.png'
  w,h=struct.unpack('>II',z.read(fn)[16:24])
  assert h%w==0
  if h>w:
   anim=json.loads(z.read(fn+'.mcmeta'))['animation']
   assert all(0<=i<h//w for i in anim.get('frames',[]))
   if k=='egg_gun_projectile':assert anim['frames']==list(range(6))
for suffix in 'base black blue brown cyan gray green light_gray lime magenta orange pink purple red white yellow'.split():
 assert z.read('assets/sonicraft/textures/chao57/chao_neutral_child'+('' if suffix=='base' else '_'+suffix)+'.png')
print('PASS pawn and Eggrobo bindings, sound, 36 projectile models/sprites, animation bounds and 16 Chao skins')
