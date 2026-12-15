import json,zipfile,sys
from nbt43 import loads,ls,pos
z=zipfile.ZipFile(sys.argv[1])
root='assets/sonicraft/'
def js(k):return json.loads(z.read(root+k+'.json'))
def code(n):return z.read('org/sonicraft/backport/'+n+'.class')
def recipe(n,parts,result,count=1):
 t=js('recipes/'+n)
 assert t['result']['item']==result and t['result'].get('count',1)==count
 assert sorted(t['key'][key]['item'] for key in ''.join(t['pattern']) if key!=' ')==sorted(parts)
recipe('gold_nugget_to_ring',['minecraft:gold_nugget']*4,'sonicraft:gold_ring',16)
recipe('flint_and_ring_recipe',['minecraft:flint','sonicraft:gold_ring'],'sonicraft:mobius')
recipe('super_gold_block_recipe',['minecraft:gold_block']*8+['sonicraft:master_emerald_shard'],'sonicraft:super_gold_block',8)
recipe('flint_and_emerald_shard_recipe',['minecraft:flint','sonicraft:master_emerald_shard'],'sonicraft:angel_island')
assert b'field_150340_R' in code('MobiusPortal') and b'super_gold_block' in code('IslandPortal49')
assert b'EmeraldProgression' in code('SoniBoss') and b'KEY' in code('SoniBoss')
assert all(k in code('GoalSignpost') for k in [b'signpost_spinning',b'signpost_player',b'redeem'])
def nbt(k):return loads(z.read(root+'structures_1201/'+k+'.nbt'))
cpz=nbt('chemical_plant_city')
pal=[v['Name'][1] for v in ls(cpz,'palette')]
assert 'sonicraft:signpost' in pal and 'sonicraft:egg_poison_spawn_trigger' in pal
assert b'egg_poison_spawn_trigger' in code('BossArena')
assert b'BossArena' in code('StructurePort') and b'ZoneChestLoot' in code('StructurePort')
assert any(b.get('nbt',(0,{}))[1].get('LootTable')==(8,'sonicraft:chests/cpz_chest') for b in ls(cpz,'blocks'))
pool=js('loot_tables/chests/cpz_chest')['pools'][0]
entry=pool['entries'][21]
assert entry['weight']==2 and entry['name']=='sonicraft:phantom_ruby' and entry['type']=='item'
assert sum(e.get('weight',1) for e in pool['entries'])==184
for s in ('phantom_ruby','phantom_ruby_prototype'):
 assert s.encode() in code('P58Ruby')
 tex=js('models/item/'+s)['textures']['layer0'].split(':')[1]
 assert z.read(root+'textures/'+tex+'.png').startswith(b'\x89PNG')
assert b'P58Null' in code('SonicraftLegacy') and b'SoniBoss$Infinite' in code('P58Null$Generator')
assert ls(nbt('infinite_boss'),'entities')[0]['nbt'][1]['id'][1]=='sonicraft:infinite'
assert b'getBiomeForCoords' in code('P58Null')
assert b'P58Power' in code('P58Power') and b'gold_ring' in code('P58Power')
for k in ('null_space','rubyswirl','supertransform'):assert z.read(root+'sounds/'+k+'.ogg').startswith(b'OggS')
print('PASS portal recipes, Chemical Plant chest, signpost and boss references, ruby loot weight, Infinite template and dimension bindings')
