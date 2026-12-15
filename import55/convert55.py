from roster import *
import math,re
models={}
for chunk in open('source55').read().split('Compiled from "')[1:]:
 name=chunk.split('.')[0]
 if name in ['Modeltikal','Modelfake_block','Modelliving_block']:continue
 data=chunk.split('createBodyLayer();')[1].split('LayerDefinition.m_171565_')[0]
 def numbers(c):return re.findall(r'(?:[if]const_|bipush +|sipush +|// float )([\-\d.]+)',c)
 parts={1:-1};rows=[]
 try:
  for c in data.split('12: astore_1')[1].split('m_171599_')[:-1]:
   parent=parts[int(re.findall(r'aload[_ ]+(\d+)',c)[-1])]
   part=re.search('String (\\w+)',c)[1]
   index=len(parts)-1;parts[index+2]=index
   vals=[];boxes=[];mirror=0;rot=[0]*6
   for l in c.splitlines():
    vals+=numbers(l)
    if 'm_171514_' in l:uv=vals[-2:];vals=[]
    if 'm_171480_' in l:mirror=1
    if 'm_171555_' in l:mirror=0;vals=[]
    if 'm_171488_' in l:
     assert len(vals)==7,vals
     boxes.append(['b',*uv,mirror,*vals]);vals=[]
    if 'PartPose.' in l:
     assert len(vals) in (0,3,6),vals
     rot=vals+[0]*(6-len(vals));vals=[]
   rows.extend([['p',part,parent,*rot],*boxes])
  assert sum(row[0]=='b'for row in rows)==data.count('m_171488_')
  models[name]=[numbers(data)[-2:]]+rows
 except Exception as e:print('ERR',name,e)
def convert(geo):
 g=json.loads(o.read(base+'geo/'+geo+'.geo.json'))['minecraft:geometry'][0]
 desc=g['description'];rows=[[desc['texture_width'],desc['texture_height']]]
 idx={None:(-1,[0,0,0])};i=0
 def point(x):return [-x[0],24-x[1],x[2]]
 def part(name,parent,p,r):
  nonlocal i
  j,prev=idx[parent];idx[name]=(i,p);i+=1
  rows.append(['p',name.replace(' ','_'),j,*[a-b for a,b in zip(p,prev)],*map(math.radians,[-r[0],-r[1],r[2]])])
 for b in g['bones']:
  name=b['name'];p=point(b.get('pivot',[0,0,0]));part(name,b.get('parent'),p,b.get('rotation',[0,0,0]))
  for cube in b.get('cubes',[]):
   q=point(cube['pivot']) if 'pivot'in cube else p
   part('box'+str(i),name,q,cube.get('rotation',[0,0,0]))
   x,y,z1=point(cube['origin']);w,h,d=cube['size'];uv=cube.get('uv',[0,0])
   if isinstance(uv,dict):uv=next(iter(uv.values()))['uv']
   rows.append(['b',int(uv[0]),int(uv[1]),int(cube.get('mirror',b.get('mirror',False))),x-w-q[0],y-h-q[1],z1-q[2],w,h,d,cube.get('inflate',0)])
 return rows
pairs={}
for line in open('r55'):
 k=line.split()[0];model=re.search('Model\\w+',line);skin=re.search(r'(\w+)\.png',line)
 if model and skin and model[0]in models:pairs[k]=(model[0],skin[1])
for n in o.namelist():
 if not n.endswith('Model.class') or 'entity/model' not in n:continue
 k=n.split('/')[-1][:-11];ids=[t for t in miss if t.replace('_','')==k.lower()]
 if not ids:continue
 m=ids[0];geo=re.search(rb'(\w+)\.geo.json',o.read(n))[1].decode()
 raw=o.read(n.replace('entity/model/','entity/').replace('Model.class','Entity.class'))
 skins=sorted(set(x.decode()for x in re.findall(rb'[a-z_]+',raw)if x.decode().replace('_','')in tex and len(x)>3 and x!=b'wing'))
 skin=m if m.replace('_','') in tex else skins[0] if skins else None
 if m=='blue_booster':skin=m
 if m.startswith('pk_'):skin=m
 if m=='woodrow_bomb':skin='woodrow_bomb_primed'
 if m=='sonic_player_model':skin='sonic_texture'
 if not skin:print('NO SKIN',m);continue
 models[geo]=convert(geo);pairs[m]=(geo,skin)
pairs['orbinaut_unidasu']=('Modelorbinaut','orbinaut_labyrinth_all_orbs')
pairs['avatar_player']=('sonic','avatar_sonic')
for m,(model,skin) in list(pairs.items()):
 n=base+'textures/entities/'+skin+'.png'
 if n not in o.namelist() or model not in models:print('MISSING',m,model,skin);del pairs[m];continue
 put('textures/entities/p55/'+skin+'.png',o.read(n))
for k,rows in models.items():
 if k not in [e[0] for e in pairs.values()]:continue
 put('p55/'+k.lower()+'.txt','\n'.join(' '.join(map(str,row)) for row in rows)+'\n')
print(len(models),len(pairs))
print(' '.join(m for m in miss if m not in pairs and 'projectile' not in m))
json.dump(pairs,open('pairs.json','w'))
