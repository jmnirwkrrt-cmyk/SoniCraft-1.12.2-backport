import sys,json
from pathlib import Path
sys.path.insert(0,'tests')
from nbt43 import loads,ls,dumps,pos

def patch(changes,z):
 base='assets/sonicraft/'
 def read(n):return changes[n] if n in changes else z.read(n)
 def save(n,v):changes[n]=json.dumps(v,ensure_ascii=False,indent=1).encode()
 def path(a):return base+'structures_1201/'+a+'.nbt'
 f=base+'backport/features45.json'
 features=json.loads(read(f))
 for ent in features:
  if ent['id'].startswith('inky_'):
   ent['chance']*=4
   n=path(ent['template']);t=loads(read(n));pal=ls(t,'palette')
   air=next((i for i,b in enumerate(pal) if b['Name'][1]=='minecraft:air'),len(pal))
   if air==len(pal):pal.append({'Name':(8,'minecraft:air')})
   count=0
   for b in ls(t,'blocks'):
    v=pal[b['state'][1]];name=v['Name'][1]
    if name=='minecraft:chest':count+=1
    if name=='minecraft:chest' and count>1 or name.endswith('shulker_box'):
     b['state']=(3,air);b.pop('nbt',None)
   for v in pal:
    name=v['Name'][1]
    if name=='minecraft:iron_block':v.clear();v['Name']=(8,'sonicraft:chaostone_bricks')
    if name.endswith('shulker_box'):v.clear();v['Name']=(8,'minecraft:air')
    if name=='minecraft:chest':
     for prop in ['type','waterlogged']:v.get('Properties',(10,{}))[1].pop(prop,None)
   changes[n]=dumps(t)
  if ent['template']=='seaside_track54':ent['chance']=6
  if ent['template']=='seaside_hill_small_island':ent['chance']=5
 for i,(name,biomes,chance,depth) in enumerate([
    ('seaside_hill_orca_island','seaside_hill_zone',10,-12),
    ('animal_capsule_surface56','green_hill_zone marble_zone chemical_plant_zone spring_yard casino_night_zone star_light_zone studiopolis_zone emerald_hill_zone press_garden_zone night_carnival_zone hill_top_zone mirage_saloon_zone angel_island_jungle aquatic_ruin_zone carnival_night_zone ice_cap_zone marble_garden_zone sandopolis_zone scorched_angel_island_jungle',64,-1),
    ('barrel_of_doom','carnival_night_zone',10,5),
    ('cope_sign','spring_yard',13,26),('cpu_sign','spring_yard',13,38),
    ('sky_sanctuary_tower','lava_reef_zone',17,44),
    ('sky_sanctuary_cloud','lava_reef_zone',14,47),
    ('sky_sanctuary_island_1','lava_reef_zone',17,47),
    ('sky_sanctuary_island_2','lava_reef_zone',13,47),
    ('sky_sanctuary_warp_point','lava_reef_zone',13,47),
    ('vision_platforms','green_hill_zone marble_zone chemical_plant_zone spring_yard aquatic_ruin_zone hill_top_zone seaside_hill_zone mirage_saloon_zone casino_night_zone star_light_zone scorched_angel_island_jungle launch_base_zone studiopolis_zone press_garden_zone night_carnival_zone angel_island_jungle marble_garden_zone mushroom_hill_zone sandopolis_zone lava_reef_zone carnival_night_zone ice_cap_zone emerald_hill_zone',24,1),
    ('chao_garden','green_hill_zone emerald_hill_zone mushroom_hill_zone angel_island_jungle marble_garden_zone',80,-9)]):
  features.append(dict(id='feature56_'+name,template=name,original=name,biomes=biomes.split(),chance=chance,salt=70033901+i*193073,offset=[0,depth,0],rotate=True,mirror=False,ground=[]))
  if name=='animal_capsule_surface56':features[-1].update(original='animal_capsule',offset=[-1,-1,-1],rotate=False)
 save(f,features)
 n=base+'backport/structures_catalog.txt'
 changes[n]=('\n'.join(sorted(set(read(n).decode().splitlines())|{v['template'] for v in features}))+'\n').encode()
 n=base+'backport/sites43.json';sites=json.loads(read(n))
 for s in sites:
  if s['key']=='chaogarden':s['rule'][:2]=[12,6]
  if s['key']=='oceanpalace':s['rule'][:2]=[7,4]
 for key in ['district48_scrap_brain_factory_building_','district48_casino_night_city_building_']:
  for s in sites:
   if s['key'].startswith(key):s['height']-=1
 save(n,sites)
 for name in ['animal_capsule','animal_capsule_p48','chao_garden','seaside_track54']:
  n=path(name);t=loads(read(n))
  for v in ls(t,'palette'):
   props=v.get('Properties',(10,{}))[1];props.pop('waterlogged',None)
   if v['Name'][1]=='minecraft:chest':props.pop('type',None)
   new={'minecraft:big_dripleaf':'minecraft:leaves','minecraft:big_dripleaf_stem':'minecraft:fence','minecraft:cobweb':'minecraft:web','minecraft:soul_wall_torch':'minecraft:torch','minecraft:smooth_sandstone':'minecraft:sandstone'}.get(v['Name'][1])
   if new:v.clear();v['Name']=(8,new)
  for e in ls(t,'entities'):
   if e['nbt'][1]['id'][1] not in ('sonicraft:black_market_chao','sonicraft:bobsled_entity'):continue
   xyz=[27.5,9.,4.5] if name=='chao_garden' else [4.5,18.,35.5]
   e['pos']=(9,(6,xyz));e['blockPos']=(9,(3,list(map(int,xyz))));e['nbt'][1]['Pos']=e['pos']
  if name.startswith('animal_capsule'):
   # Keep animals in the core until it opens, avoiding suffocation inside the model.
   ls(t,'entities')[:]=[e for e in ls(t,'entities') if e['nbt'][1]['id'][1]=='sonicraft:capsule_core_entity']
  changes[n]=dumps(t)
 t=loads(read(path('animal_capsule_p48')))
 t['size']=(9,(3,[3,5,3]))
 ls(t,'blocks')[:]=[b for b in ls(t,'blocks') if pos(b)[1]>=11]
 for b in ls(t,'blocks'):ls(b,'pos')[1]-=11
 for e in ls(t,'entities'):
  ls(e,'pos')[1]-=11
  e['blockPos']=(9,(3,[1,1,1]));e['nbt'][1]['Pos']=e['pos']
 changes[path('animal_capsule_surface56')]=dumps(t)
 for screen in [False,True]:
  key='segasonic_popcorn_shop_arcade_machine'+('_screen' if screen else '')
  n=base+'blockstates/'+key+'.json';states=json.loads(read(n))
  model='cabinet56'+('_screen' if screen else '')
  for k in states['variants']:
   facing=next((a[7:] for a in k.split(',') if a.startswith('facing=')),'north')
   states['variants'][k]=dict(model='sonicraft:'+model,y={'east':90,'south':180,'west':270}.get(facing,0))
  save(n,states)
  def box(a,b,front):
   return {'from':a,'to':b,'faces':{d:{'texture':'#'+(front if d=='north' else 'shell')} for d in ['up','down','north','south','west','east']}}
  save(base+'models/block/'+model+'.json',{'textures':{'shell':'sonicraft:blocks/segasonic_popcorn_shop_machine_particle','monitor':'sonicraft:blocks/segasonic_popcorn_shop_machine_screen_title','panel':'sonicraft:blocks/studiopolis_popcorn_shop_floor','particle':'#shell'},'elements':[box([0,0,2],[16,16,16],'monitor')] if screen else [box([1,0,2],[15,9,16],'panel'),box([0,9,0],[16,11,16],'shell'),box([1,11,4],[15,16,16],'monitor')]})
 blocks=json.loads(read(base+'backport/blocks.json'))
 ru=json.loads(Path('translated56.json').read_text())
 for lang in ['en_us','ru_ru']:
  n=base+'lang/'+lang+'.lang';lines=read(n).decode().splitlines()
  labels=dict(l.split('=',1) for l in lines if '=' in l)
  update={'entity.sonicraft.egg_pawn_pick.name':'Пешка-шахтёр' if lang=='ru_ru' else 'Egg Pawn Miner'}
  for b in blocks:
   key=b['id'];name='tile.sonicraft.'+key+'.name'
   value=(ru.get(key) if lang=='ru_ru' else None) or labels.get(name) or key.replace('_',' ').title()
   update[name]=value
   for alias in ['tile.'+key+'.name','tile.sonicraft:'+key+'.name','item.sonicraft.'+key+'.name']:
    if alias not in labels:update[alias]=value
  changes[n]=('\n'.join([l for l in lines if l.split('=',1)[0] not in update]+[k+'='+v for k,v in update.items()])+'\n').encode()
  changes[n]+= ('town56.stats=Деревень %s, в очереди %s, отклонено с P56 %s\ntown56.pending=Ближайший кандидат X %s, Z %s. Для проверки места держитесь в 40–60 блоках.\n' if lang=='ru_ru' else 'town56.stats=Towns %s, pending %s, rejected since P56 %s\ntown56.pending=Nearest candidate X %s, Z %s. Stay 40–60 blocks away for terrain checks.\n').encode()

  changes[n]+= ('features56.info=%s — размещено %s, ожидает %s, пробы грунта отклонены %s, место занято или высота %s, ошибка шаблона %s, отказ размещения %s, очередь полна %s. Последнее место %s\n' if lang=='ru_ru' else 'features56.info=%s — placed %s, queued %s, ground checks rejected %s, terrain or height %s, template errors %s, placement failures %s, queue full %s. Last site %s\n').encode()
