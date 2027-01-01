package br.dita;

// Coordinates use one letter width and one row height as units.
final class Precision {
 static final String[] ROWS={"qwertyuiop","asdfghjklç","zxcvbnm"};
 static String middle(boolean dedicated){return dedicated?ROWS[1]:"asdfghjkl";}
 static float center(int row,int j,boolean dedicated){
  if(row==1&&!dedicated)return (j+.5f)*10/9-.5f;
  return j+(row==2?1.5f:0);
 }
 static float width(char c,boolean dedicated){return !dedicated&&y(c)==1?10f/9:1f;}
 static float x(char c,boolean dedicated){
  for(int i=0;i<3;i++){
   int j=ROWS[i].indexOf(c);
   if(j>=0)return center(i,j,dedicated);
  }
  return -1;
 }
 static int y(char c){
  for(int i=0;i<3;i++)if(ROWS[i].indexOf(c)>=0)return i;
  return -1;
 }
 static float clamp(float n,float max){return Math.max(-max,Math.min(max,n));}
 static float motion(float delta){return BloodCore.ENABLED?BloodCore.motion(delta):clamp(delta,.32f)*.32f;}
 static float spread(float contact){return .26f+.07f*Math.max(0,Math.min(1,contact));}
 // Negative Gaussian log likelihood. Equal priors cancel in the comparison.
 static double cost(float dx,float dy,float sx,float sy){
  return .5*(dx*dx/(sx*sx)+dy*dy/(sy*sy));
 }
 static char choose(char raw,float dx,float dy,float contactX,float contactY,int level){
  return choose(raw,dx,dy,contactX,contactY,level,0);
 }
 static int bit(char c){
  return c=='ç'?1<<26:c>='a'&&c<='z'?1<<(c-'a'):0;
 }
 static int nextLetters(String prefix,String personal){
  if(prefix.length()<2||prefix.length()>32)return 0;
  String start=prefix.toLowerCase(java.util.Locale.ROOT);
  int mask=0;
  for(String word:Typing.COMMON)mask|=continuation(start,word);
  if(!personal.isEmpty())for(String word:personal.toLowerCase(java.util.Locale.ROOT).split("[,\\s]+"))
   mask|=continuation(start,word);
  return mask;
 }
 static int continuation(String start,String word){
  return word.length()>start.length()&&word.startsWith(start)?bit(word.charAt(start.length())):0;
 }
 static char choose(char raw,float dx,float dy,float contactX,float contactY,int level,int mask){
  return choose(raw,dx,dy,contactX,contactY,level,mask,true);
 }
 static char choose(char raw,float dx,float dy,float contactX,float contactY,int level,int mask,boolean dedicated){
  if(Math.max(Math.abs(dx),Math.abs(dy))<.31f)return raw;
  if(BloodCore.ENABLED)return (char)BloodCore.choose(raw,dx,dy,contactX,contactY,level,mask,dedicated);
  float px=x(raw,dedicated)+dx*width(raw,dedicated),py=y(raw)+dy,sx=spread(contactX),sy=spread(contactY);
  double best=cost(dx,dy,sx,sy)-(level==0?.46:level==2?.03:.20);
  if((mask&bit(raw))!=0)best-=.72;
  char result=raw;
  for(int i=0;i<3;i++){
   if(Math.abs(i-py)>.85f)continue;
   String line=i==1?middle(dedicated):ROWS[i];
   for(int j=0;j<line.length();j++){
    char c=line.charAt(j);
    float gap=(px-center(i,j,dedicated))/width(c,dedicated);
    if(c==raw||Math.abs(gap)>.85f)continue;
    double score=cost(gap,py-i,sx,sy);
    if((mask&bit(c))!=0)score-=.72;
    if(score<best){best=score;result=c;}
   }
  }
  return result;
 }
 // A short-lived sample contains coordinates only. Persist aggregate offsets per half.
 static final class Sample {
  final float px,py;
  final float col,row;
  final boolean dedicated;
  final long time;
  boolean deleted;
  Sample(char raw,float dx,float dy,char chosen,long time){
   this(raw,dx,dy,chosen,time,true);
  }
  Sample(char raw,float dx,float dy,char chosen,long time,boolean dedicated){
   this.dedicated=dedicated;
   px=x(raw,dedicated)+dx*width(raw,dedicated);py=y(raw)+dy;
   col=x(chosen,dedicated);row=y(chosen);this.time=time;
  }
  boolean replacement(char next,long now){
   float tx=x(next,dedicated),ty=y(next);
   return deleted&&now>=time&&now-time<=1500&&(col!=tx||row!=ty)
     &&Math.abs(col-tx)<=1.112f&&Math.abs(row-ty)<=1&&Math.hypot(px-tx,py-ty)<.85;
  }
 }
 static float adapt(float old,float error){
  if(BloodCore.ENABLED)return BloodCore.adapt(old,error);
  return clamp(.82f*old+.18f*clamp(error,.24f),.13f);
 }
}
