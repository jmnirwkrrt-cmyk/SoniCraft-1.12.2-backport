import json,sys,zipfile
from nbt43 import *
z=zipfile.ZipFile(sys.argv[1]);assert z.testzip() is None
base='assets/sonicraft/backport/'
biomes=json.loads(z.read(base+'biomes.json'));ids={x['id'] for x in biomes};assert len(ids)==len(biomes)==25
blocks={x['id'] for x in json.loads(z.read(base+'blocks.json'))};new=['scorched_angel_island_jungle','marble_garden_zone','carnival_night_zone','launch_base_zone','lava_reef_zone'];sounds=json.loads(z.read('assets/sonicraft/sounds.json'));music=json.loads(z.read(base+'biome_music.json'))
for d in biomes:assert d['top'] in blocks and d['filler'] in blocks
for id in new:
 for sound in sounds[music[id]]['sounds']:
  name=sound if isinstance(sound,str) else sound['name'];assert z.read('assets/sonicraft/sounds/'+name.split(':')[-1]+'.ogg').startswith(b'OggS')
 assert id not in json.loads(z.read(base+'mobius_zones.json'))
features=[x for x in json.loads(z.read(base+'features45.json')) if x['template'].endswith('_p49')];assert len(features)==10
for f in features:
 assert all(id in ids for id in f['biomes']);t=loads(z.read('assets/sonicraft/structures_1201/'+f['template']+'.nbt'));pal=ls(t,'palette')
 for c in ls(t,'blocks'):
  name=pal[c['state'][1]]['Name'][1];assert name!='minecraft:jigsaw' and name!='minecraft:structure_block';assert not name.startswith('sonicraft:') or name[10:] in blocks,name
roster=json.loads(z.read(base+'badniks.json'))
for id in new:assert sum(any(s['biomes']=='sonicraft:'+id for s in d.get('spawns',[])) for d in roster)>=3
for name in ['super_gold_block_recipe','flint_and_emerald_shard_recipe']:
 d=json.loads(z.read('assets/sonicraft/recipes/'+name+'.json'));assert all('data' in v for v in list(d['key'].values())+[d['result']])
for id in ['angel_island','master_emerald_shard']:
 model=json.loads(z.read('assets/sonicraft/models/item/'+id+'.json'));assert 'assets/sonicraft/textures/'+model['textures']['layer0'].split(':')[1]+'.png' in z.namelist()
print('PASS 25 biome definitions, 10 island structures with complete block palettes, five music tracks, spawn rosters and portal recipes/resources')
