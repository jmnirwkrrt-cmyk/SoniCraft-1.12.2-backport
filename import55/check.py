import sys,json,gzip,zipfile,glob,collections
sys.path.insert(0,'p55/tests')
from nbt43 import *
z=zipfile.ZipFile('P54.jar');base='assets/sonicraft/'
def read(k):return json.loads(z.read(base+'backport/'+k+'.json'))
if __name__=='__main__':
 for f in ['features45','sites43']:
  a=read(f);print(f,len(a))
  for x in a:
   if any(i in str(x) for i in ['popcorn','seaside','robotropolis','neogreen','labyrinth','studiobuilding1','scrap_brain_factory_building_1']):print(str(x)[:200])
 print([x for x in read('biome_music') if any(t in x for t in ['scrap','oil','marble','green','lava'])])
 for n in z.namelist():
  if 'clapperboard_spring.json' in n and 'custom/' not in n:print(n,z.read(n)[:160])
  if n.endswith('nbt') and any(k in gzip.decompress(z.read(n)) for k in [b'hornet_van',b'popcorn',b'garage_door',b'labyrinth_zone_spawner']):print(n.split('/')[-1],end=' ')
 print()
 for jar in ['inky.jar','baseinky.jar']:
  print([n.split('/')[-1][:-4] for n in zipfile.ZipFile(jar).namelist() if n.endswith('nbt')][:60])
def template(k,jar=z):
 return loads(jar.read(next(n for n in jar.namelist() if n.endswith('/'+k+'.nbt'))))
def cells(t):
 pal=[p['Name'][1].split(':')[-1] for p in ls(t,'palette')]
 return {pos(b):pal[b['state'][1]] for b in ls(t,'blocks')}
