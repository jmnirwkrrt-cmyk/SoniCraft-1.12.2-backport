import re,sys
model=sys.argv[2]
roots=['jaw','bone','bb_main'] if model=='Clamer' else ['tubinaut_spin','orbinaut_spin','head']
if model=="Spike":roots=["orb1"]
data=open(sys.argv[1]).read().split('createBodyLayer();')[1].split('1340: aload_0')[0]
prefix=('''package org.sonicraft.backport;
import net.minecraft.client.model.*;
import net.minecraft.entity.Entity;
public final class P53'''+model+''' extends ModelBase {
 private final ModelRenderer '''+','.join(roots)+''';
 public P53'''+model+'''(){
 textureWidth=32; textureHeight='''+('64' if model=='Clamer' else '32')+''';''')
roots=[]
for c in data.split('12: astore_1')[1].split('m_171599_')[:-1]:
 if int(re.findall(r'aload[_ ]+(\d+)',c)[-1])==1:roots.append(re.search('String (\w+)',c)[1])
print(prefix[:prefix.index('ModelRenderer ')]+'ModelRenderer '+','.join(roots)+prefix[prefix.index(';\n public P53'):])
parts={1:None}
for c in data.split('12: astore_1')[1].split('m_171599_')[:-1]:
 name=re.search('String (\\w+)',c)[1]
 parent=int(re.findall(r'aload[_ ]+(\d+)',c)[-1])
 parts[len(parts)+1]=name
 print(('' if name in roots else 'ModelRenderer ')+name+'=new ModelRenderer(this);')
 if parts[parent]:print(parts[parent]+'.addChild('+name+');')
 nums=[]
 for l in c.splitlines():
  r=re.search(r'(?:[if]const_|bipush +|sipush +|// float )([-\d.]+)',l)
  if r:nums.append(r[1])
  if 'm_171514_' in l:
   assert len(nums)==2
   print(name+'.setTextureOffset('+','.join(nums)+');');nums=[]
  if 'm_171480_' in l: print(name+'.mirror=true;')
  if 'm_171555_' in l:print(name+'.mirror=false;');nums=[]
  if 'm_171488_' in l:
   assert len(nums)==7,nums
   print(name+'.addBox('+','.join(str(int(float(v))) if 3<=i<=5 else v+'f' for i,v in enumerate(nums))+');')
   nums=[]
  if 'PartPose.' in l:
   assert len(nums) in (3,6)
   print(name+'.setRotationPoint('+','.join(i+'f' for i in nums[:3])+');')
   for a,v in zip('XYZ',nums[3:]):print(name+'.rotateAngle'+a+'='+v+'f;')
print(" } public void render(Entity e,float a,float b,float t,float yaw,float pitch,float scale){")

for nm in roots:
 if nm in ('legL','legR','armL','armR'):print(nm+'.rotateAngleX=' + ('-' if nm in ('legL','armR') else '')+'(float)Math.cos(a*.66)*b;')
 if nm in ('wingL','wingR'):print(nm+'.rotateAngleZ=' + ('-' if nm=='wingL' else '')+'(float)Math.cos(t*.55)*.32f;')
 if nm=='head':print('head.rotateAngleY=yaw*.017453292f;')
 print(nm+'.render(scale);')
print('}}')
