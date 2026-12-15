from check import *
from pathlib import Path
import struct
v=zipfile.ZipFile(glob.glob('upload/Son*')[0]);a=json.loads(next(v.read(n) for n in v.namelist() if n.endswith('jem')))
def rc(p):return loads(zipfile.ZipFile(p).read('worldData.nbt'))['blockCollection'][1]
def decode(f,shift=0):
 b=rc(f);w,h,d=[b[key][1] for key in ('width','height','length')];c=b['blocks'][1]['blocksCompressed'][1];n=c['data_bitLength'][1];l=c['data_length'][1];buf=c['data_bytes'][1];val=int.from_bytes(buf,'big');names=ls(b,'mapping')
 return (w,h,d),{(i%w,i//w%h,i//(w*h)):(names[(val>>((l-1-i)*n+shift))%(1<<n)],b['metadata'][1][i])for i in range(l)}
out=Path('p55/assets/assets/sonicraft')
def put(name,data):
 p=out/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data if isinstance(data,bytes) else data.encode())
if __name__=='__main__':
 for f in glob.glob('plan/*.rcst'):
  b=rc(f);q=b['blocks'][1]['blocksCompressed'][1];dim,c=decode(f,len(q['data_bytes'][1])*8-q['data_length'][1]*q['data_bitLength'][1]);rows=[]
  for (x,y,z1),(name,m) in c.items():
   ns,n=name.split(':')
   if ns=='mobian_disaster_mod':
    n=n.replace('chaotic_cobblestone','cobbled_chaostone').replace('neon_pine','hillpine').replace('neon_palm','green_hill_palm').replace('hillpine_leaf','hillpine_leaves')
    name={'green_hill_palm_pressure_plate':'minecraft:wooden_pressure_plate','hillpine_pressure_plate':'minecraft:wooden_pressure_plate','green_hill_palm_door':'minecraft:wooden_door','hillpine_door':'minecraft:wooden_door','green_hill_grass_block':'sonicraft:neo_green_hill_grass'}.get(n,'sonicraft:'+n)
   elif ns!='minecraft':name={'leaves_repairing':'sonicraft:hillpine_leaves','double_slab':'sonicraft:hillpine_planks','gas_flammable':'minecraft:air'}[n];m=0
   if name=='minecraft:air':continue
   if name=='minecraft:wall_sign':continue
   if name=='minecraft:standing_banner':continue
   if name.endswith('_leaves'):m=4
   if name.endswith('_log'):m&=12
   if name.startswith('sonicraft:'):assert name[10:] in [b['id']for b in read('blocks')],name
   rows.append(f'{x} {y} {z1} {name} {m}')
  put('village/'+Path(f).stem+'.txt',' '.join(map(str,dim))+'\n'+'\n'.join(rows)+'\n')
 for name in ['villager','villager2','farmer']:
  put('textures/entities/resident/'+name+'.png',next(v.read(k) for k in v.namelist() if k.endswith('/'+name+'.png')))
 lines=[]
 def add(m,part,offset,flip=False):
  for box in m.get('boxes',[]):
   x,y,z1,w,h,d=box['coordinates'];u,v1=box['textureOffset'];xx,yy,zz=offset
   lines.append(f'  add({part},{u},{v1},{-x-w-xx}f,{-y-h-yy}f,{z1-zz}f,{w},{h},{d},{str("mirrorTexture" in m).lower()});')
  for sub in m.get('submodels',[]):
   if sub.get('id')in ('Tail','Tail2'):add(sub,sub['id'].lower(),(0,0,0))
   else:add(sub,part,offset)
 for m in a['models']:
  part=m['part']
  if part in ('head','body','right_leg','left_leg'):add(m,part,{'head':(0,-22,0),'body':(0,-21,0),'right_leg':(-2,-12,0),'left_leg':(2,-12,0)}[part])
 Path('p55/src/P55Model.java').write_text(Path('model55').read_text().replace('/*JEM*/','\n'.join(lines)))
