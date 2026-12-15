import zipfile,json,zlib
from pathlib import Path
from nbt43 import *
r=Path(__file__).parent;b=zipfile.ZipFile(r/'base-mcp.jar');o=zipfile.ZipFile(r.parent/'input/Minecraft мод/sonicraft-1.10.1-forge-1.20.1.jar')
def put(n,v):
 p=r/'assets'/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(v if isinstance(v,bytes) else (json.dumps(v,ensure_ascii=False,indent=2)+'\n').encode())
def read(n):return json.loads(o.read(n))
base='assets/sonicraft/backport/';biomes=json.loads(b.read(base+'biomes.json'));blockdefs=json.loads(b.read(base+'blocks.json'));blocks={d['id'] for d in blockdefs};music=json.loads(b.read(base+'biome_music.json'))
dim=read('data/sonicraft/dimension/angel_island.json');palette=dim['generator']['biome_source']['biomes'];new=['scorched_angel_island_jungle','marble_garden_zone','carnival_night_zone','launch_base_zone','lava_reef_zone']
def states(v):
 out=[]
 if isinstance(v,dict):
  if 'result_state' in v:out.append(v['result_state']['Name'].split(':')[1])
  for x in v.values():out+=states(x)
 elif isinstance(v,list):
  for x in v:out+=states(x)
 return out
for id in new:
 source=read('data/sonicraft/worldgen/biome/'+id+'.json');surface=next(x['then_run'] for x in dim['generator']['settings']['surface_rule']['sequence'] if 'sonicraft:'+id in x.get('if_true',{}).get('biome_is',[]));materials=states(surface)
 for mat in materials:
  if mat not in blocks:
   model=read('assets/sonicraft/models/block/'+mat+'.json');model.pop('render_type',None)
   for key,val in list(model.get('textures',{}).items()):
    if val.startswith('sonicraft:block/'):
     tex=val.split(':block/')[1];model['textures'][key]='sonicraft:blocks/'+tex;put('assets/sonicraft/textures/blocks/'+tex+'.png',o.read('assets/sonicraft/textures/block/'+tex+'.png'))
   put('assets/sonicraft/models/block/'+mat+'.json',model);put('assets/sonicraft/models/item/'+mat+'.json',dict(parent='sonicraft:block/'+mat));put('assets/sonicraft/blockstates/'+mat+'.json',dict(variants={'normal':dict(model='sonicraft:'+mat)}));blockdefs.append(dict(id=mat,kind='bulk_cube',material='stone',hardness=2.0,resistance=10,tool=True));blocks.add(mat)
 fx=source['effects'];biomes.append(dict(id=id,top=materials[0],filler=materials[-1],climate='WARM',industrial=True,temperature=source['temperature'],rain=source['downfall'],height=.18,variation=.12,grass=fx.get('grass_color',9470285)&0xffffff,foliage=fx.get('foliage_color',10387789)&0xffffff,water=fx['water_color']&0xffffff,sky=fx['sky_color']&0xffffff));music[id]=fx['ambient_sound'].split(':')[1]
put(base+'blocks.json',blockdefs);put(base+'biomes.json',biomes);put(base+'biome_music.json',music)
# Source surface structures that were blocked by missing biomes in P48.
keys=['angel_island_boulder_scorched_feature','angel_island_fire_feature','carnival_night_building_1_feature','launch_base_building_1_feature','launch_base_building_2_feature','launch_base_pole_1_feature','launch_base_pole_2_feature','lava_reef_mountain_feature','marble_garden_pole_1_feature','marble_garden_pole_2_feature']
rows=json.loads(b.read(base+'features45.json'));report=[]
for key in keys:
 c=read('data/sonicraft/worldgen/configured_feature/'+key+'.json')['config'];placements=read('data/sonicraft/worldgen/placed_feature/'+key+'.json')['placement'];bio=read('data/sonicraft/forge/biome_modifier/'+key+'_biome_modifier.json')['biomes'];bio=[bio] if isinstance(bio,str) else bio
 name=c['structure'].split(':')[1];ignored=c.get('ignored_blocks',[]);ignored=[ignored] if isinstance(ignored,str) else ignored;t=loads(o.read('data/sonicraft/structures/'+name+'.nbt'));pal=ls(t,'palette');cells=ls(t,'blocks');cells[:]=[x for x in cells if pal[x['state'][1]]['Name'][1] not in ignored];assert all(pal[x['state'][1]]['Name'][1]!='minecraft:jigsaw' for x in cells),key
 grounds=[]
 def pred(p):
  if p['type']=='minecraft:all_of':
   for x in p['predicates']:pred(x)
  elif p['type']=='minecraft:matching_blocks':
   assert p.get('offset')==[0,-1,0],p;v=p['blocks'];grounds.extend([v] if isinstance(v,str) else v)
  else:raise AssertionError(p)
 for p in placements:
  if p['type']=='minecraft:block_predicate_filter':pred(p['predicate'])
 chance=next(p['chance'] for p in placements if p['type']=='minecraft:rarity_filter');put('assets/sonicraft/structures_1201/'+name+'_p49.nbt',dumps(t));rows.append(dict(id=key,template=name+'_p49',original=name,biomes=[x.split(':')[1] for x in bio],chance=chance,salt=zlib.crc32(key.encode()),offset=c.get('offset',[0,0,0]),rotate=c.get('random_rotation',False),mirror=c.get('random_mirror',False),ground=grounds));report.append(dict(feature=key,size=ls(t,'size')))
put(base+'features45.json',rows)
# Adapted roster for source island zones with no source add_spawns entries.
defs=json.loads(b.read(base+'badniks.json'));roster={'scorched_angel_island_jungle':['rhinobot','buzz_bomber','eggrobo'],'marble_garden_zone':['spikes_badnik','rhinobot','eggrobo'],'carnival_night_zone':['egg_pawn_bunny','battle_flapper','egg_pawn'],'launch_base_zone':['eggrobo','flapper','egg_pawn'],'lava_reef_zone':['gohla','rhinobot','batbrain']}
for zone,ids in roster.items():
 for id in ids:
  d=next(d for d in defs if d['id']==id);d.setdefault('spawns',[]).append(dict(biomes='sonicraft:'+zone,weight=6,min=1,max=2))
put(base+'badniks.json',defs)
for name in ['angel_island_portal_ns','angel_island_portal_ew']:
 d=read('assets/sonicraft/models/block/'+name+'.json');d.pop('render_type',None);d['textures']={k:v.replace(':block/',':blocks/') for k,v in d['textures'].items()};put('assets/sonicraft/models/block/'+name+'.json',d)
state=read('assets/sonicraft/blockstates/angel_island_portal.json')
for v in state['variants'].values():v['model']=v['model'].replace(':block/',':')
put('assets/sonicraft/blockstates/angel_island_portal.json',state)
for id,texture in [('angel_island','flint_and_emerald_shard'),('master_emerald_shard','master_emerald_shard')]:
 put('assets/sonicraft/models/item/'+id+'.json',dict(parent='item/generated',textures=dict(layer0='sonicraft:items/'+texture)));put('assets/sonicraft/textures/items/'+texture+'.png',o.read('assets/sonicraft/textures/item/'+texture+'.png'))
for name in ['super_gold_block_recipe','flint_and_emerald_shard_recipe']:
 d=read('data/sonicraft/recipes/'+name+'.json');d.pop('category',None)
 for v in list(d['key'].values())+[d['result']]:v['data']=0
 put('assets/sonicraft/recipes/'+name+'.json',d)
for lang,lines in [('en_us','item.sonicraft.angel_island.name=Flint and Emerald Shard\nitem.sonicraft.master_emerald_shard.name=Master Emerald Shard\nsonicraft.island.unlocked=Seven Chaos Emeralds collected! Use the shards to craft a Super Gold portal frame and its igniter.\n'),('ru_ru','item.sonicraft.angel_island.name=Кремень и осколок изумруда\nitem.sonicraft.master_emerald_shard.name=Осколок Мастер-изумруда\nsonicraft.island.unlocked=Собраны семь Изумрудов Хаоса! Из осколков можно изготовить суперзолотую раму портала и её активатор.\n')]:put('assets/sonicraft/lang/'+lang+'.lang',b.read('assets/sonicraft/lang/'+lang+'.lang')+b'\n'+lines.encode())
(r/'asset_report.json').write_text(json.dumps(dict(biomes=new,island_palette=palette,features=report,adapted_spawns=roster),indent=2));print('Prepared',len(new),'biomes,',len(report),'features; original portal recipes')
sounds=json.loads(b.read('assets/sonicraft/sounds.json'));original=read('assets/sonicraft/sounds.json')
for id in new:
 event=music[id];sounds[event]=original[event]
 for sound in original[event]['sounds']:
  name=sound if isinstance(sound,str) else sound['name'];name=name.split(':')[-1];path='assets/sonicraft/sounds/'+name+'.ogg';put(path,o.read(path))
put('assets/sonicraft/sounds.json',sounds)
# Keep full terrain block labels from upstream for the two newly registered blocks.
for lang in ['en_us','ru_ru']:
 originalLang=read('assets/sonicraft/lang/'+lang+'.json') if 'assets/sonicraft/lang/'+lang+'.json' in o.namelist() else read('assets/sonicraft/lang/en_us.json')
 path='assets/sonicraft/lang/'+lang+'.lang';existing=(r/'assets'/path).read_bytes()
 for mat in ['marble_garden_grass','marble_garden_bricks']:
  label=originalLang.get('block.sonicraft.'+mat,mat.replace('_',' ').title());existing+=('tile.sonicraft.'+mat+'.name='+label+'\n').encode()
 put(path,existing)
