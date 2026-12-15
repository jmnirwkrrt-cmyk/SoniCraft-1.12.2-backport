from roster import *
import re
def norm(n):return n.lower().replace('_','')
renders={norm(n.split('/')[-1][:-14]):n for n in o.namelist() if n.endswith('Renderer.class') and 'client/renderer/' in n}
for name in miss:
 k=norm(name)
 if k in renders:
  data=o.read(renders[k]);print(name,','.join(set(a.decode().split('/')[-1] for a in re.findall(rb'(?:client/model/Model\w+|[\w/]+\.png|[\w/]+\.geo.json)',data)))[:78])
