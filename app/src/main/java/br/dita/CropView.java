package br.dita;

import android.content.Context;
import android.graphics.*;
import android.view.*;

final class CropView extends View {
 final Bitmap source;
 final StickerCrop crop;
 final Runnable changed;
 final RectF photo=new RectF(),frame=new RectF();
 final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 final float unit;
 final ScaleGestureDetector pinch;
 float lastX,lastY;
 boolean corner,startX,startY,scaling;
 CropView(Context context,Bitmap source,StickerCrop crop,Runnable changed){
  super(context);this.source=source;this.crop=crop;this.changed=changed;
  unit=getResources().getDisplayMetrics().density;
  setContentDescription("Área de corte. Arraste os cantos ou mova a seleção.");
  pinch=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
   public boolean onScale(ScaleGestureDetector detector){
    crop.zoom(detector.getScaleFactor());update();return true;
   }
  });
  pinch.setQuickScaleEnabled(false);
 }
 void update(){invalidate();changed.run();}
 protected void onDraw(Canvas c){
  float x=getWidth()/2f,y=getHeight()/2f;
  float s=Math.min((x-14*unit)/source.getWidth(),(y-14*unit)/source.getHeight());
  if(s<=0)return;
  float w=s*source.getWidth(),h=s*source.getHeight();
  photo.set(x-w,y-h,x+w,y+h);
  ink.setColor(Color.WHITE);ink.setStyle(Paint.Style.FILL);
  c.drawBitmap(source,null,photo,ink);
  frame.set(photo.left+crop.left*photo.width(),photo.top+crop.top*photo.height(),
    photo.left+crop.right*photo.width(),photo.top+crop.bottom*photo.height());
  c.save();c.clipOutRect(frame);c.drawColor(0x92000000);c.restore();
  ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(unit);ink.setColor(0x80ffffff);
  for(int i=1;i<3;i++){
   float a=frame.left+i*frame.width()/3,b=frame.top+i*frame.height()/3;
   c.drawLine(a,frame.top,a,frame.bottom,ink);c.drawLine(frame.left,b,frame.right,b,ink);
  }
  ink.setColor(Color.WHITE);ink.setStrokeWidth(2*unit);c.drawRect(frame,ink);
  ink.setStyle(Paint.Style.FILL);
  for(int i=0;i<4;i++){
   float a=i%2==0?frame.left:frame.right,b=i<2?frame.top:frame.bottom;
   ink.setColor(0xff222222);c.drawCircle(a,b,7*unit,ink);
   ink.setColor(Color.WHITE);c.drawCircle(a,b,5.5f*unit,ink);
  }
 }
 public boolean onTouchEvent(MotionEvent e){
  if(photo.isEmpty())return false;
  float x=e.getX(),y=e.getY();
  pinch.onTouchEvent(e);
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    getParent().requestDisallowInterceptTouchEvent(true);
    startX=x<frame.centerX();startY=y<frame.centerY();
    corner=Math.abs(x-(startX?frame.left:frame.right))<Math.min(26*unit,frame.width()*.42f)
      &&Math.abs(y-(startY?frame.top:frame.bottom))<Math.min(26*unit,frame.height()*.42f);
    scaling=false;break;
   case MotionEvent.ACTION_POINTER_DOWN:scaling=true;break;
   case MotionEvent.ACTION_MOVE:
    if(!scaling){
     float dx=(x-lastX)/photo.width(),dy=(y-lastY)/photo.height();
     if(corner)crop.corner(startX,startY,(startX?crop.left:crop.right)+dx,(startY?crop.top:crop.bottom)+dy);
     else crop.move(dx,dy);
     update();
    }
    break;
   case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_UP:
    getParent().requestDisallowInterceptTouchEvent(false);break;
  }
  lastX=x;lastY=y;return true;
 }
}
