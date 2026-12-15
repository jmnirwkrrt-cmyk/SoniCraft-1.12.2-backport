import json
def patch(c,z):
 def read(n):return json.loads(c[n] if n in c else z.read(n))
 def put(n,v):c[n]=json.dumps(v,ensure_ascii=False,indent=2).encode()
 path='assets/sonicraft/loot_tables/chests/cpz_chest.json'
 loot=read(path);entry=loot['pools'][0]['entries'][21]
 assert entry['type']=='empty' and entry['weight']==2
 entry.update(type='item',name='sonicraft:phantom_ruby')
 put(path,loot)
 path='assets/sonicraft/sounds.json'
 sounds=read(path);sounds['phantomruby.activate']={'sounds':['sonicraft:rubyswirl']};sounds['nullspace.music']={'sounds':[{'name':'sonicraft:null_space','stream':True}]}
 put(path,sounds)
 for lang,labels in [('ru_ru',['Фантомный рубин','Прототип Фантомного рубина','Нулевое пространство','Shift + ПКМ — перейти между мирами. ПКМ по мобу — перенести его.','Ближайшая точка появления Инфинита  X %s, Z %s','Перенос невозможен. Проверьте цель, свободное место и правило nullSpaceAccess.','Инфинит заточил вас в Нулевом пространстве на 12 секунд.','Возврат через %s с. Отпустите Shift для отмены.']),('en_us',['Phantom Ruby','Phantom Ruby Prototype','Null Space','Sneak and use to travel. Use on a mob to transfer it.','Nearest Infinite spawn  X %s, Z %s','Transfer unavailable. Check the target, clearance and nullSpaceAccess.','Infinite trapped you in Null Space for 12 seconds.','Returning in %s s. Release sneak to cancel.'])]:
  path='assets/sonicraft/lang/'+lang+'.lang'
  keys=['item.sonicraft.phantom_ruby.name','item.sonicraft.phantom_ruby_prototype.name','biome.sonicraft.null_space']+['sonicraft.null58.'+k for k in ['hint','guide','blocked','exile','exit']]
  c[path]+=('\n'+'\n'.join(k+'='+v for k,v in zip(keys,labels))+'\n').encode()
 path='assets/sonicraft/sounds.json'
 sounds=read(path);sounds['super.transform']={'sounds':['sonicraft:supertransform']};put(path,sounds)
 for lang,need,rings in [('ru_ru','Нужны все семь Хаос-изумрудов и 50 золотых колец.','Суперформа · Колец осталось %s'),('en_us','Collect all seven Chaos Emeralds and 50 gold rings.','Super form · Rings left %s')]:
  c['assets/sonicraft/lang/'+lang+'.lang']+=('sonicraft.null58.need='+need+'\nsonicraft.null58.rings='+rings+'\n').encode()
