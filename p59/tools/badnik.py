import re,sys
model=sys.argv[2]
roots=['jaw','bone','bb_main'] if model=='Clamer' else ['tubinaut_spin','orbinaut_spin','head']
if model=="Spike":roots=["orb1"]
data=open(sys.argv[1]).read().split('createBodyLayer();')[1].split('1340: aload_0')[0]
print('''package org.sonicraft.backport;
import net.minecraft.client.model.*;
import net.minecraft.entity.Entity;
public final class P52'''+model+''' extends ModelBase {
 private final ModelRenderer '''+','.join(roots)+''';
 public P52'''+model+'''(){
 textureWidth=64; textureHeight='''+('64' if model=='Clamer' else '32')+''';''')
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
if model=="Spike":print("orb1.rotateAngleX=t*.3f;")
elif model!="Clamer":print("head.rotateAngleY=yaw*.017453292f;head.rotateAngleX=pitch*.017453292f;tubinaut_spin.rotateAngleY=t/5;orbinaut_spin.rotateAngleY=t/20;")
else: print("jaw.rotateAngleX=-.35f+.25f*(float)Math.sin(t*.15f);")
for name in roots:print(name+'.render(scale);')
print('}}')
