from village import *
import csv,re
o=zipfile.ZipFile('orig.jar')
miss=[e['original'] for e in csv.DictReader(open('history/P54/audit/entities.tsv'),delimiter='\t') if e['same_id']=='0']
def names(pref,end):return {n.split('/')[-1][:-len(end)].replace('_',''):n.split('/')[-1][:-len(end)] for n in o.namelist() if n.startswith(base+pref)and n.endswith(end)}
geos=names('geo/','.geo.json');tex=names('textures/entities/','.png');anim=names('animations/','.animation.json')
if __name__=='__main__':
 for m in miss:
  t=m.replace('_','');print(m,''.join(c if t in l else '-'for c,l in zip('gta',[geos,tex,anim])),end='  ')
