package br.dita;

// Normalized coordinates keep the same framing across source resolutions.
final class StickerCrop {
 float left,top,right=1,bottom=1;
 int size=100;
 StickerCrop(){}
 StickerCrop(StickerCrop c){
  left=c.left;top=c.top;right=c.right;bottom=c.bottom;size=c.size;
 }
 static float limit(float n,float min,float max){return Math.min(max,Math.max(min,n));}
 void corner(boolean startX,boolean startY,float x,float y){
  if(startX)left=limit(x,0,right-.1f);else right=limit(x,left+.1f,1);
  if(startY)top=limit(y,0,bottom-.1f);else bottom=limit(y,top+.1f,1);
 }
 void move(float dx,float dy){
  dx=limit(dx,-left,1-right);dy=limit(dy,-top,1-bottom);
  left+=dx;right+=dx;top+=dy;bottom+=dy;
 }
 void zoom(float factor){
  if(factor<=0)return;
  float w=right-left,h=bottom-top;
  float scale=limit(1/factor,.1f/Math.min(w,h),1/Math.max(w,h));
  left=limit(left+w*(1-scale)/2,0,1-w*scale);
  top=limit(top+h*(1-scale)/2,0,1-h*scale);
  right=left+w*scale;bottom=top+h*scale;
 }
 int edge(){return Math.round(480*limit(size,20,100)/100);}
 int pixel(float v,int length){return Math.round(limit(v,0,1)*length);}
}
