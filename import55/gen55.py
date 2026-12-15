from roster import *
import re
pairs=json.load(open('pairs.json'))
groups={
'Ride':'speed_star blank_race_car royal_chariot whirlwind_sport dark_reaper pink_cabriolet lip_spyder land_breaker bobsled_entity cyclone tails_cyclone egg_drillster death_egg_robot_player mirage_saloon_bar_stool_seat',
'Friend':'super_sonic hyper_sonic super_tails super_knuckles burning_blaze super_shadow tails_flying werehog avatar_player sonic_player_model',
'Pet':'chao cheese escher_bird escher_fish',
'Foe':'chopper rexon_head orbinaut_unidasu caterkiller_head caterkiller_body blue_blobs blue_booster',
'Shot':' '.join(m for m in miss if 'projectile' in m)+' marble_fireball metal_overlord_claw_missile_entity metal_overlord_spine_missile_entity egg_crusher_bulb_energy_orb_entity',
'Fuse':'eggman_bomb death_egg_robot_bomb woodrow_bomb ball_hog_bomb_entity blast_processing_primed',
'Call':' '.join(m for m in miss if m.endswith('_spawnpoint'))+' egg_wrecker_boss big_arms_boss weather_globe_boss egg_poison_boss neo_metal_sonic_transform hero_character_spawner',
'Device':'camera_entity air_bubble_spawner_entity star_light_fan_entity player_proximity_sensor_entity weather_globe_sensor_entity labyrinth_gargoyle_entity press_garden_wood_chipper_entity marble_crusher_cylinder_entity scrap_brain_crusher_cylinder_entity egg_crusher_bulb_entity capsule_core_entity night_carnival_switch_entity studiopolis_tv_antennae_entity weather_globe_tv_screen_entity vision_target eggman_entity_magnet cheese_entity_magnet hint_orb_entity'
}
def cls(m):return ''.join(s.title()for s in m.split('_'))
g={m:c for c,l in groups.items()for m in l.split()};g.update({m:'Effect'for m in miss if m not in g});assert set(g)==set(miss)
print('effects:',*[m for m in g if g[m]=='Effect'])
n='package org.sonicraft.backport;\nimport net.minecraft.world.World;\nimport static org.sonicraft.backport.P55Actors.*;\npublic final class P55List {\n'
for m in miss:n+=' public static final class '+cls(m)+' extends '+g[m]+'{public '+cls(m)+'(World w){super(w,"'+m+'");}}\n'
n+=' static void install(){\n'
for m in miss:
 model,skin=pairs.get(m,('',''))
 n+=f'  add("{m}",{cls(m)}.class,"{model.lower()}","{skin}");\n'
Path('p55/src/P55List.java').write_text(n+' }\n}\n')
ru={'chao':'Чао','cheese':'Чиз','caterkiller_head':'Голова Катеркиллера','caterkiller_body':'Сегмент Катеркиллера','chopper':'Чоппер','orbinaut_unidasu':'Орбинавт Унидасу','bobsled_entity':'Боб','cyclone':'Циклон','tails_cyclone':'Тейлз на Циклоне','blank_race_car':'Стандартный гоночный автомобиль','death_egg_robot_player':'Пилотируемый робот Яйца Смерти','super_tails':'Супер Тейлз','super_sonic':'Супер Соник','super_shadow':'Супер Шедоу','super_knuckles':'Супер Наклз','hyper_sonic':'Гипер Соник','burning_blaze':'Пылающая Блейз','werehog':'Соник-оборотень','escher_bird':'Птица Эшера','escher_fish':'Рыба Эшера','rexon_head':'Голова Рексона','mirage_saloon_bar_stool_seat':'Барный стул'}
for i,lang in enumerate(['en_us','ru_ru']):
 text=json.loads(o.read(base+'lang/en_us.json'))
 lines=[]
 for m in miss:
  label=text.get('entity.sonicraft.'+m,m.replace('_',' ').title())
  if i:label=ru.get(m,label)
  lines.append('entity.sonicraft.'+m+'.name='+label)
  if m in groups['Ride'].split()[:10]:lines.append('item.sonicraft.'+('stock_race_car'if m=='blank_race_car' else m+'_item')+'.name='+label)
 Path('p55/'+lang+'55.lang').write_text('\n'.join(lines)+'\n')
for i,m in enumerate(groups['Ride'].split()[:10]):
 key='stock_race_car'if m=='blank_race_car' else m+'_item'
 skin=pairs[m][1]
 img=next((k for k in o.namelist() if '/textures/block/' in k and k.endswith('/'+skin+'.png')),base+'textures/entities/'+skin+'.png')
 if m in ['cyclone','bobsled_entity']:img=base+'textures/item/'+('cyclone_item' if m=='cyclone'else'bobsled_icon')+'.png'
 put('textures/items/'+key+'.png',o.read(img))
 put('models/item/'+key+'.json',json.dumps({'parent':'item/generated','textures':{'layer0':'sonicraft:items/'+key}}))
 mat=['lapis_block','iron_block','gold_block','blaze_powder','obsidian','pink','diamond','piston','snow','redstone_block'][i]
 mat={'item':'minecraft:'+mat}if mat!='pink'else{'item':'minecraft:dye','data':9}
 recipe=dict(type='minecraft:crafting_shaped',pattern=[' M ','ICI','I I'],key={'I':{'item':'minecraft:iron_ingot'},'M':mat,'C':{'item':'minecraft:minecart' if i in (1,8,9)else 'sonicraft:stock_race_car'}},result={'item':'sonicraft:'+key})
 put('recipes/p55_'+key+'.json',json.dumps(recipe))
Path('p55/registry55.tsv').write_text('id\tfamily\tmodel\tskin\n'+''.join(m+'\t'+g[m]+'\t'+'\t'.join(pairs.get(m,('','')))+'\n'for m in miss))
