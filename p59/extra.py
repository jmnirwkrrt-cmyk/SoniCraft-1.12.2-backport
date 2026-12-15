import json
from pathlib import Path
def extend(changes,z):
    root='assets/sonicraft/backport/'
    def read(k):
        path=root+k+'.json'
        return json.loads(changes.get(path,z.read(path)))
    def put(k,v):changes[root+k+'.json']=json.dumps(v,indent=2).encode()
    sites=read('sites43')
    for site in sites:
        if site['key']=='bigarms':site.update(biomes=['launch_base_zone'],height=0)
    sites.extend([dict(key='hidden',biomes=['lava_reef_zone'],rule=[30,15,1842599514],height=0),
         dict(key='hydroscorched',biomes=['scorched_angel_island_jungle'],rule=[12,6,109728486],height=0)])
    put('sites43',sites)
    pools=read('complex_pools_022')
    pools['roots']['hydroscorched']='hydrocity_1_scorched_spawner'
    put('complex_pools_022',pools)
    features=read('features45')
    features.append(dict(id='lava_reef_pool_feature',template='lava_reef_pool',original='lava_reef_pool',biomes=['lava_reef_zone'],chance=3,salt=1570127339,offset=[0,-6,0],rotate=True,mirror=False,ground=['sonicraft:lava_reef_stone']))
    put('features45',features)
    for lang,file in [('ru_ru','lines.tsv'),('en_us','lines_en.tsv')]:
        lines=[]
        for row in Path(file).read_text().splitlines():
            char,*texts=row.split('|')
            assert len(texts)==6
            for key,text in zip(['help','rad','air','enemy','rescue','calm'],texts):
                lines.append('sonicraft.say.'+char+'.'+key+'='+text)
        assert len(lines)==108
        messages=['Держись крепче, взлетаем!','Сначала давай подружимся!','Слишком низкий потолок!','Кламер','Орбинавт','Стар Пойнтер','Орбинавт II','Шипастый шар'] if lang=='ru_ru' else ['Hold tight, here we go!','Let’s be friends first!','We need more headroom!','Clamer','Orbinaut','Star Pointer','Orbinaut Mk II','Spike ball']
        for k,v in zip(['sonicraft.say.tails.lift','sonicraft.lift.friend','sonicraft.lift.space']+['entity.sonicraft.'+i+'.name' for i in ['clamer','orbinaut','star_pointer','orbinaut_mk_ii','clamer_spikeball_projectile']],messages):lines.append(k+'='+v)
        changes['assets/sonicraft/lang/'+lang+'.lang']+=('\n'+'\n'.join(lines)+'\n').encode()
        names='lanolin whisper tangle sally possessed_amy sonic_exe tails_exe mephiles_minion egg_drillster_boss mecha_sonic super_mecha_sonic mephiles neo_metal_sonic metal_overlord eggman_boss'.split()
        ru='Ланолин|Виспер|Тэнгл|Салли|Одержимая Эми|Sonic.exe|Tails.exe|Прислужник Мефилеса|Эгг Дриллстер|Меха Соник|Супер Меха Соник|Мефилес|Нео Метал Соник|Метал Оверлорд|Доктор Эггман'.split('|')
        labels=['entity.sonicraft.'+k+'.name='+(v if lang=='ru_ru' else k.replace('_',' ').title().replace(' Exe','.exe')) for k,v in zip(names,ru)]
        for a in read('blocks'):
            k=a['id']
            if 'assets/sonicraft/blockstates/'+k+'.json' in changes:labels.append('tile.sonicraft.'+k+'.name='+k.replace('_',' ').title())
        changes['assets/sonicraft/lang/'+lang+'.lang']+=('\n'.join(labels)+'\n').encode()
        labels=[]
        for c in read('characters'):
            k=c['id']
            if k.startswith('e_'):
                _,num,name=k.split('_')
                labels.append('entity.sonicraft.'+k+'.name=E-'+num+' '+name.title())
        labels.append('entity.sonicraft.swat_bot.name='+('Сватбот' if lang=='ru_ru' else 'SWAT Bot'))
        changes['assets/sonicraft/lang/'+lang+'.lang']+=('\n'.join(labels)+'\n').encode()
        for key,name in zip('cucky pecky picky ricky rocky'.split(),'Каки Пеки Пики Рики Роки'.split()):
            changes['assets/sonicraft/lang/'+lang+'.lang']+=('entity.sonicraft.'+key+'.name='+(name if lang=='ru_ru' else key.title())+'\n').encode()
        names='canister crawlton ice_bomba ice_bomba_no_bomb juggle_saw newtron_blue newtron_green roller_mk_ii splats_classic orca froggy iblis_biter iblis_taker iblis_worm mic_drop wingtail'.split()
        ru='Канистра|Кроултон|Айс Бомба|Айс Бомба без бомбы|Джаггл Со|Синий Ньютрон|Зелёный Ньютрон|Роллер II|Классический Сплэтс|Косатка|Фрогги|Кусака Иблиса|Ловец Иблиса|Червь Иблиса|Мик Дроп|Вингтейл'.split('|')
        for k,r in zip(names,ru):
            changes['assets/sonicraft/lang/'+lang+'.lang']+=('entity.sonicraft.'+k+'.name='+(r if lang=='ru_ru' else k.replace('_',' ').title())+'\n').encode()
        names='motobug_pet buzz_bomber_pet crabmeat_pet newtron_pet splats_pet caterkiller_pet tikal omochao_entity mephiles_disguise replica_shadow replica_metal_sonic replica_chaos chaos_zero totem_of_guidance_projectile'.split()
        ru='Ручной Мотобаг|Ручной Базз Бомбер|Ручной Крабмит|Ручной Ньютрон|Ручной Сплэтс|Ручной Катеркиллер|Тикал|Омочао|Замаскированный Мефилес|Копия Шэдоу|Копия Метал Соника|Копия Хаоса|Хаос Зеро|Сфера Тикал'.split('|')
        for k,r in zip(names,ru):
            changes['assets/sonicraft/lang/'+lang+'.lang']+=('entity.sonicraft.'+k+'.name='+(r if lang=='ru_ru' else k.replace('_',' ').title())+'\n').encode()
        changes['assets/sonicraft/lang/'+lang+'.lang']+=('item.sonicraft.totem_of_guidance.name='+('Тотем наставничества' if lang=='ru_ru' else 'Totem of Guidance')+'\n').encode()
    for lang,col in [('ru_ru',1),('en_us',2)]:
        lines=[]
        for row in Path('refuse.tsv').read_text().splitlines():
            values=row.split('|')
            lines.append('sonicraft.refuse.'+values[0]+'='+values[col])
        for key,ru,en in [
          ('sonicraft.escape.whisper','…Я дальше сама.','…I can walk from here.'),
          ('sonicraft.escape.lanolin','Я нужна отряду. Дальше пойду сама!','My squad needs me. I can walk!'),
          ('entity.sonicraft.hornet_van.name','Новостной фургон','Hornet Van'),
          ('entity.sonicraft.popcorn.name','Попкорн','Popcorn')]:
            lines.append(key+'='+(ru if col==1 else en))
        changes['assets/sonicraft/lang/'+lang+'.lang']+=('\n'+'\n'.join(lines)+'\n').encode()
    music=read('biome_music')
    for zone,track in [('robotropolis','scrap_brain_zone'),('castle_eggman','marble_zone'),('eggman_land','chemical_plant_zone'),('neo_green_hill','green_hill_zone')]:
        music[zone]=music[track]
    put('biome_music',music)
    pools['roots']['labyrinth']='labyrinth_entry54'
    put('complex_pools_022',pools)
    for site in sites:
        key=site['key']
        if key=='labyrinth':site['height']=-48
        if key=='oceanpalace':site['height']=0
        if key.startswith('district48_scrap_brain_factory_building_'):site['height']=-18
    put('sites43',sites)
    for f in features:
        if f['id']=='seaside_hill_columns':f.update(chance=4,ground=[])
        if f['id'].startswith('inky_'):f.update(chance=max(4,f['chance']-2),ground=[])
    for i,(name,zones,chance,depth) in enumerate([
        ('shadowchamber','robotropolis eggman_land',13,-1),
        ('cybercitywall','robotropolis',6,-1),
        ('minieggbase','eggman_land robotropolis castle_eggman',12,-1),
        ('babylongarden','neo_green_hill castle_eggman',16,-1),
        ('seaside_track54','seaside_hill_zone',9,-16),
        ('seaside_hill_palm_tree','seaside_hill_zone',3,0),
        ('seaside_hill_small_island','seaside_hill_zone',9,-11),
        ('popcorn_shop','studiopolis_zone',7,-16),
        ('studiopolis_garage','studiopolis_zone',9,-17)]):
        features.append(dict(id=('inky_' if i<4 else 'feature54_')+name,template=name,original=name,biomes=zones.split(),chance=chance,salt=22309101+i*159733,offset=[0,depth,0],rotate=True,mirror=False,ground=[]))
    put('features45',features)
    cat=root+'structures_catalog.txt'
    catalog=set(z.read(cat).decode().splitlines())
    catalog.update(f['template'] for f in features)
    catalog.update(pools['roots'].values())
    changes[cat]=('\n'.join(sorted(catalog))+'\n').encode()
    for row in Path('orders.tsv').read_text().splitlines():
        char,*texts=row.split('|')
        assert len(texts)==8
        for lang,index in [('ru_ru',0),('en_us',4)]:
            for i,cmd in enumerate(('wander','hold','guard','follow')):
                changes['assets/sonicraft/lang/'+lang+'.lang']+=('sonicraft.order.'+char+'.'+cmd+'='+texts[index+i]+'\n').encode()
    for name in ('studiopolis_clapperboard_spring','studiopolis_interior_clapperboard_spring'):
        path='assets/sonicraft/blockstates/'+name+'.json'
        v=json.loads(z.read(path))['variants']
        states={'blockstate='+str(i)+',facing='+d:v.get('facing='+d,v['facing=north']) for i in range(2) for d in ('north','east','south','west','up','down')}
        if name.startswith('studiopolis_interior'):states.update(v)
        changes[path]=json.dumps(dict(variants=states),indent=2).encode()
    chars=read("characters")
    guard=next(c for c in chars if c['id']=='e_102_gamma').copy()
    guard.update(id='gamma_guard',javaClass='GammaGuard',enemy=False,health=100,damage=12,armor=6)
    chars.append(guard);put('characters',chars)
    for lang,res,guard in [('ru_ru','Житель-мобианец','Э-102 Гамма · защитник деревни'),('en_us','Mobian Villager','E-102 Gamma · Village Guardian')]:
        changes['assets/sonicraft/lang/'+lang+'.lang']+=f'entity.sonicraft.mobian_villager.name={res}\nentity.sonicraft.gamma_guard.name={guard}\n'.encode()
    for l,hint in [('ru_ru','ПКМ с любимой едой помогает подружиться с мобианцем.'),('en_us','Offer a Mobian their favorite food to become friends.')]:
        changes['assets/sonicraft/lang/'+l+'.lang']+=Path(l+'55.lang').read_bytes()+('sonicraft.hint55='+hint+'\n').encode()
    changes[root+'registry55.tsv']=Path('registry55.tsv').read_bytes()
