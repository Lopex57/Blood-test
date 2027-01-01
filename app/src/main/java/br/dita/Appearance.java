package br.dita;

final class Appearance {
 static final int ONYX=0xff0b0b0e,FROST=0xffffffff,GLASS=0xfff2f2f7,SLATE=0xff1c1c1e;
 static final String NUMBER_ROW="number_row", DIGITS="1234567890";
 static boolean extraNumbers(int page,boolean enabled){return page==0&&enabled;}
 final boolean light;
 final int background, normal, utility, text, muted, accent, onAccent, pressed, activePressed, outline;
 Appearance(String mode,boolean night){
  light="light".equals(mode)||("system".equals(mode)&&!night);
  background=light?0xffe5e6ea:ONYX;
  normal=light?FROST:SLATE;
  utility=light?0xffc8cad0:0xff303032;
  text=light?ONYX:FROST;
  muted=light?0xff393940:0xffc2c2c6;
  accent=light?ONYX:FROST;
  onAccent=light?FROST:ONYX;
  pressed=light?0xffa7aab2:0xff59595f;
  activePressed=light?0xff45454a:0xffbdbdbd;
  outline=light?0xff424249:0xffbbbbbb;
 }
 static final float EDGE=1.65f, SPACE=4.7f;
 static int bottomPadding(int gap,int inset){
  return gap+Math.max(0,inset);
 }
 static int cursorSteps(float dx,float dy,int step,int slop,boolean sliding){
  if(BloodCore.ENABLED)return BloodCore.cursor(dx,dy,step,slop,sliding);
  if(!sliding&&(Math.abs(dx)<slop||Math.abs(dx)<=Math.abs(dy)))return 0;
  return (int)(dx/step);
 }
 static int cell(int height,int minSize){
  int rows=Math.max(1,height/Math.max(1,minSize));
  return Math.max(1,height/rows);
 }
 static int row(int height,boolean landscape){
  int h=Math.max(40,Math.min(72,height));
  return landscape?Math.round(32+(h-40)*0.5f):h;
 }
 static int inset(int width,int percent,int minWidth){
  int bounded=Math.max(80,Math.min(100,percent));
  int target=Math.max(minWidth,Math.round(width*bounded/100f));
  return Math.max(0,(width-target)/2);
 }
}
