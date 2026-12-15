package org.sonicraft.backport;
public class Policy {
 public static void main(String[] args){
  for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){int count=0;for(int u=0;u<16;u++)for(int v=0;v<16;v++)if(P55Town.candidate(44221,x*16+u,z*16+v))count++;assert count==1;}
  System.out.println("PASS one candidate per region across 121 regions");
  String factory="district48_scrap_brain_factory_building_1";
  assert P54Studio.ground(new int[]{64,68,65,66,67,65,66,67,66},factory)==65;
  assert P54Studio.ground(new int[]{52,68,65,66,67,65,66,67,66},factory)==-1;
  assert P54Studio.ground(new int[]{-1,-1,-1,65,66,67,68,69,70},factory)==-1;
  System.out.println("PASS factory terrain level, steep slope and missing samples");
  assert P50Rad.leavePost(0,0,0,true,false);
  assert !P50Rad.leavePost(20,0,600,true,false);
  assert P50Rad.leavePost(20,0,180,true,false);
  assert P50Rad.leavePost(145,1,600,true,false);
  assert P50Rad.leavePost(201,0,300,false,true);
  assert !P50Rad.leavePost(20,0,0,false,false);
  assert !P51Life.timeToRise(500,20);
  assert P51Life.timeToRise(500,40);
  assert P51Life.timeToRise(140,1);
  assert P51Life.timeToRise(0,1);
  assert java.util.Arrays.equals(P51Shop.PRICES,new int[]{35,5,15,15,10,5,5,15,5,45,64,64});
  assert P52Lift.speed(1,-1)==.20;
  assert P52Lift.speed(94,45)==0;
  assert P52Lift.speed(95,45)==-.085;
  assert P53Friends.want(false,3,0) && P53Friends.want(true,1,0) && P53Friends.want(false,1,60) && !P53Friends.want(false,2,59);
  for(String zone:new String[]{"scrap_brain_zone","robotropolis","eggman_land","castle_eggman","chemical_plant_zone","launch_base_zone","green_hill_zone"}){
   java.util.Set<String> ids=new java.util.HashSet<>();
   for(int i=0;i<42;i++)ids.add(P53Robots.choose(zone,i));
   assert ids.contains("swat_bot")==zone.equals("scrap_brain_zone");
   if(P53Robots.factory(zone))assert ids.size()==(zone.equals("scrap_brain_zone")?15:14);
  }
  System.out.println("PASS Shadow conditions, E-series coverage, SWAT restriction");
  System.out.println("PASS lift, hover and descent");
  System.out.println("PASS: dose, Rad-X, surfacing and shop policy");
 }
}
