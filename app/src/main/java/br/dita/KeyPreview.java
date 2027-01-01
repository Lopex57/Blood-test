package br.dita;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

final class KeyPreview extends View {
 private final Setup owner;
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Appearance colors;
 private final Drawable smile,mic,shift,erase,enter;
 private final String[] digits=new String[Appearance.DIGITS.length()];
 private final String[][] lines={
  {"q","w","e","r","t","y","u","i","o","p"},
  {"a","s","d","f","g","h","j","k","l","ç"},
  {"shift","z","x","c","v","b","n","m","erase"},
  {"?123",",","espaço",".","enter"}
 };
 KeyPreview(Setup activity){
  super(activity);
  for(int i=0;i<digits.length;i++)digits[i]=String.valueOf(Appearance.DIGITS.charAt(i));
  owner=activity;colors=activity.colors;
  smile=icon(R.drawable.smile,colors.text);mic=icon(R.drawable.mic,colors.onAccent);
  shift=icon(R.drawable.shift,colors.text);erase=icon(R.drawable.erase,colors.text);enter=icon(R.drawable.enter,colors.text);
  paint.setTextAlign(Paint.Align.CENTER);
  setContentDescription("Prévia do teclado");
  setBackground(activity.shape(colors.background,18));
 }
 Drawable icon(int id,int color){
  Drawable d=getContext().getDrawable(id).mutate();d.setTint(color);return d;
 }
 void drawIcon(Canvas c,Drawable d,float x,float y){
  d.setBounds((int)x-10,(int)y-10,(int)x+10,(int)y+10);d.draw(c);
 }
 void label(Canvas c,String text,float x,float y,float size,int color){
  paint.setTypeface(text.length()==1?TyloStyle.MEDIUM:TyloStyle.BODY);
  paint.setColor(color);paint.setTextSize(size);
  c.drawText(text,x,y-(paint.ascent()+paint.descent())/2,paint);
 }
 protected void onDraw(Canvas c){
  super.onDraw(c);
  int h=Appearance.row(owner.prefs().getInt("height",52),getResources().getConfiguration().orientation==2);
  int radius=owner.prefs().getInt("radius",10),size=owner.prefs().getInt("size",21);
  boolean contrast=owner.prefs().getBoolean("contrast",false);
  int device=getResources().getDisplayMetrics().widthPixels;
  int inset=Appearance.inset(device,owner.prefs().getInt("width",100),owner.dp(300));
  float width=400f*(1-2f*inset/device);
  boolean numbers=owner.prefs().getBoolean(Appearance.NUMBER_ROW,true);
  boolean dedicated=owner.prefs().getBoolean("dedicated_c",false);
  int rows=numbers?6:5;
  float scale=Math.min(getWidth()/420f,getHeight()/Math.max(376f,rows*h+16f));
  c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(scale,scale);
  float top=-rows*h/2f;
  for(int index=0;index<rows;index++){
   // Keep the indices used for the toolbar, shift and space independent of the extra row.
   int i=numbers&&index>0?index-1:index;
   boolean digitRow=numbers&&index==1;
   float x=-width/2;
   String[] row=digitRow?digits:i==0?new String[]{"smile","Português (BR)","mic"}:lines[i-1];
   int count=i==2&&!dedicated?9:row.length;
   for(int j=0;j<count;j++){
    String key=row[j];
    float weight=digitRow?1f:i==0?(j==0?1.5f:j==1?6.7f:1.8f):i==3&&(j==0||j==8)?1.5f:
      i==4?(j==0||j==4?Appearance.EDGE:j==2?Appearance.SPACE:1f):1f;
    float w=weight*width/(i==2?count:10),mid=x+w/2,y=top+h/2f;
    boolean space=key.equals("espaço");
    if(index!=0||j!=1){
     int color=key.equals("mic")?colors.accent:contrast?(colors.light?colors.normal:colors.utility):key.length()>1?colors.utility:colors.normal;
     paint.setColor(color);
     float r=space||key.equals("smile")?h/2f:index==0?10:radius;
     c.drawRoundRect(x+2,top+3,x+w-2,top+h-3,r,r,paint);
     if(contrast){
      paint.setColor(colors.outline);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1);
      c.drawRoundRect(x+2,top+3,x+w-2,top+h-3,r,r,paint);paint.setStyle(Paint.Style.FILL);
     }
    }
    switch(key){
     case "smile":drawIcon(c,smile,mid,y);break;
     case "mic":drawIcon(c,mic,mid,y);break;
     case "erase":drawIcon(c,erase,mid,y);break;
     case "enter":drawIcon(c,enter,mid,y);break;
     case "shift":drawIcon(c,shift,mid,y);break;
     default:label(c,key,mid,y,key.length()==1?size:15,space||index==0?colors.muted:colors.text);
    }
    x+=w;
   }
   top+=h;
  }
  c.restore();
 }
}
