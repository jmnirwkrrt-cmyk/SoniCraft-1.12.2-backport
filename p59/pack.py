import hashlib,json,struct,sys,zipfile
def utf8_replace(data,old,new):
    buf=bytearray(data[:10]);count=struct.unpack('>H',data[8:10])[0];pos=10;i=1;hits=0
    while i<count:
        tag=data[pos];buf.append(tag);pos+=1
        if tag==1:
            n=struct.unpack('>H',data[pos:pos+2])[0];s=data[pos+2:pos+2+n];pos+=2+n
            if s==old:s=new;hits+=1
            buf.extend(struct.pack('>H',len(s)));buf.extend(s)
        else:
            n={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,18:4}[tag];buf.extend(data[pos:pos+n]);pos+=n
            if tag in (5,6):i+=1
        i+=1
    buf.extend(data[pos:]);assert hits==1,hits;return bytes(buf)
from pathlib import Path
base,out=map(Path,sys.argv[1:])
assert hashlib.sha256(base.read_bytes()).hexdigest()=='c3e1e4564be6e82acebc20c2364d1b26f345c81f8371b1f2e8db3f0c9283fd45'
old,new=b'0.1.27-p49-angel-island',b'0.1.37-p59'
def encode(x):return json.dumps(x,indent=2,ensure_ascii=False).encode()
with zipfile.ZipFile(base) as z:
 changes={p.relative_to('dist').as_posix():p.read_bytes() for p in Path('dist').rglob('*.class')}
 main='org/sonicraft/backport/SonicraftLegacy.class'
 changes[main]=utf8_replace(changes[main],old,new)
 changes['mcmod.info']=z.read('mcmod.info').replace(old,new)
 root='assets/sonicraft/backport/'
 b=root+'biomes.json'
 biomes=json.loads(z.read(b))
 for i in biomes:
    i['temperature']=0.0 if i['id'] in ('press_garden_zone','ice_cap_zone') else 1.5 if 'sand' in i['top'] else 0.675
 changes[b]=encode(biomes)
 f=root+'sites43.json'
 sites=json.loads(z.read(f))
 for i in sites:
    if i['key'].startswith('studiobuilding'):i['rule']=[3,1,34297211]
    if i['key'].startswith('district48_scrap_brain_factory_building_'):i['rule']=[3,1,97133614]
    if i['key']=='chaogarden':i.update(rule=[30,18,921168784],height=-8)
 changes[f]=encode(sites)
 for n in z.namelist():
    if not n.startswith('assets/sonicraft/loot_tables/') or b'"sonicraft:item_box"' not in z.read(n):continue
    table=json.loads(z.read(n))
    for pool in table['pools']:
        dst=[]
        for e in pool['entries']:
            if e.get('name')!='sonicraft:item_box':
                dst.append(e);continue
            for k,box in enumerate(('rings','shield','aqua_shield','flame_shield','thunder_shield','invincibility','sonic','tails')):
                dst.append(dict(type='item',name='sonicraft:item_box_'+box,weight=e['weight']-7 if k==0 else 1,entryName=e['entryName']+'_'+box))
        pool['entries']=dst
    changes[n]=encode(table)
 for lang,a,b in [('ru_ru','Останусь на месте.','Буду охранять это место.'),('en_us','Holding position.','Guarding this spot.')]:
    n='assets/sonicraft/lang/'+lang+'.lang'
    changes[n]=z.read(n)+f'\nsonicraft.companion.hold={a}\nsonicraft.companion.guard={b}\n'.encode()
 for p in Path("assets").rglob("*"):
    if p.is_file():changes[p.relative_to("assets").as_posix()]=p.read_bytes()
 for lang,pay,name in [("ru_ru","Положите кольца сюда","Торговец Чао"),("en_us","Place your rings here!","Black Market Chao")]:
    n="assets/sonicraft/lang/"+lang+".lang"
    changes[n]+=f"sonicraft.market.pay={pay}\nentity.sonicraft.black_market_chao.name={name}\n".encode()
    title,descr=("Добро пожаловать на чёрный рынок!","Найдите торговца Чао") if lang=="ru_ru" else ("Welcome To The Black Market!","Find a Black Market Chao")
    changes[n]+=f"advancements.black_market_advancement.title={title}\nadvancements.black_market_advancement.descr={descr}\n".encode()
 for p in Path('src').glob('*.java'):changes['META-INF/sonicraft-p59/'+p.name]=p.read_bytes()
 import extra
 extra.extend(changes,z)
 import data56;data56.patch(changes,z)
 soundpath="assets/sonicraft/sounds.json";sounds=json.loads(changes[soundpath] if soundpath in changes else z.read(soundpath));sounds["fleets57"]={"sounds":["sonicraft:p57/eggpawn.shot"]};changes[soundpath]=encode(sounds)
 import data58;data58.patch(changes,z)
 with zipfile.ZipFile(out,'w',compression=zipfile.ZIP_DEFLATED) as dest:
    for n in z.namelist():
        if n not in changes:dest.writestr(n,z.read(n))
    for n,raw in sorted(changes.items()):dest.writestr(n,raw)
