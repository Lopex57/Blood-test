package br.dita;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.widget.ImageView;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

final class Stickers {
 static final String WA=BuildConfig.APPLICATION_ID+".stickercontentprovider", DIRECT=BuildConfig.APPLICATION_ID+".media";
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 final File dir;
 final SharedPreferences data;
 Stickers(Context c){
  dir=new File(c.getFilesDir(),"stickers");
  data=c.getSharedPreferences("stickers",0);
 }
 String name(String id){return data.getString("label."+id,"Figurinha");}
 List<String> list(String key){return StickerRules.ids(data.getString(key,""));}
 boolean star(String id){return data.getBoolean("fav."+id,false);}
 void toggle(String id){data.edit().putBoolean("fav."+id,!star(id)).apply();}
 void recent(String id){data.edit().putLong("time."+id,System.currentTimeMillis()).apply();}
 List<String> filter(int mode,String query){
  List<String> ids=list("all");
  ids.removeIf(id->(mode==1&&!star(id))||(mode==2&&!data.contains("time."+id))||!StickerRules.matches(name(id),query));
  if(mode==2)ids.sort((a,b)->Long.compare(data.getLong("time."+b,0),data.getLong("time."+a,0)));
  return ids;
 }
 static String id(){return UUID.randomUUID().toString().replace("-","");}
 List<String> members(String pack){return list("pack."+pack);}
 String title(String pack){return data.getString("title."+pack,"Tylo");}
 String publish(String title,List<String> selected){
  List<String> packs=list("packs");
  if(!StickerRules.packSize(selected.size())||packs.size()>=10||!list("all").containsAll(selected))return null;
  String key=id();packs.add(key);
  data.edit().putString("packs",String.join(",",packs)).putString("title."+key,title)
   .putString("pack."+key,String.join(",",selected)).apply();
  return key;
 }
 boolean remove(String id){
  for(String pack:list("packs"))if(members(pack).contains(id))return false;
  synchronized(Stickers.class){
  List<String> all=list("all");all.remove(id);
  data.edit().putString("all",String.join(",",all)).remove("fav."+id).remove("label."+id).remove("time."+id).apply();
  }
  new File(dir,id+".webp").delete();new File(dir,id+".png").delete();
  return true;
 }
 void unpublish(String id){
  List<String> packs=list("packs");packs.remove(id);
  data.edit().putString("packs",String.join(",",packs)).remove("pack."+id).remove("title."+id).apply();
 }
 private final android.util.LruCache<String,Bitmap> thumbs=new android.util.LruCache<>(48);
 void thumb(ImageView view,String id){
  view.setTag(id);view.setContentDescription(name(id));view.setImageDrawable(null);
  Bitmap cached=thumbs.get(id);
  if(cached!=null){view.setImageBitmap(cached);return;}
  android.graphics.drawable.Drawable placeholder=view.getContext().getDrawable(R.drawable.sticker).mutate();
  placeholder.setTint(0xff87878c);view.setImageDrawable(placeholder);
  worker.execute(()->{
   Bitmap bitmap=BitmapFactory.decodeFile(new File(dir,id+".png").getPath());
   if(bitmap==null){
    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=4;
    bitmap=BitmapFactory.decodeFile(new File(dir,id+".webp").getPath(),opts);
   }
   if(bitmap==null)return;
   thumbs.put(id,bitmap);
   Bitmap ready=bitmap;
   view.post(()->{if(id.equals(view.getTag()))view.setImageBitmap(ready);});
  });
 }
 static Bitmap read(ContentResolver resolver,Uri uri)throws IOException{
  if(!"content".equals(uri.getScheme()))throw new IOException();
  BitmapFactory.Options opts=new BitmapFactory.Options();
  opts.inJustDecodeBounds=true;
  try(InputStream in=resolver.openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
  if(opts.outWidth<=0||opts.outHeight<=0||opts.outWidth>65535||opts.outHeight>65535)throw new IOException();
  opts.inJustDecodeBounds=false;opts.inSampleSize=1;
  while(Math.max(opts.outWidth,opts.outHeight)/opts.inSampleSize>1600)opts.inSampleSize*=2;
  Bitmap b;
  try(InputStream in=resolver.openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,opts);}
  if(b==null)throw new IOException();
  try(InputStream in=resolver.openInputStream(uri)){
   android.media.ExifInterface exif=new android.media.ExifInterface(in);
   int direction=exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);
   Matrix m=new Matrix();
   switch(direction){
    case 2:m.setScale(-1,1);break;
    case 3:m.setRotate(180);break;
    case 4:m.setScale(1,-1);break;
    case 5:m.setRotate(90);m.postScale(-1,1);break;
    case 6:m.setRotate(90);break;
    case 7:m.setRotate(-90);m.postScale(-1,1);break;
    case 8:m.setRotate(-90);break;
   }
   if(!m.isIdentity())return Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);
  }catch(IOException|RuntimeException ignored){}
  return b;
 }
 static Bitmap draw(Bitmap src,int mode,StickerCrop crop){
  Bitmap output=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);
  render(new Canvas(output),src,mode,crop);
  return output;
 }
 static void render(Canvas canvas,Bitmap src,int mode,StickerCrop crop){
  int width=src.getWidth(),height=src.getHeight();
  int x=Math.min(width-1,crop.pixel(crop.left,width)),y=Math.min(height-1,crop.pixel(crop.top,height));
  Rect region=new Rect(x,y,Math.max(x+1,crop.pixel(crop.right,width)),Math.max(y+1,crop.pixel(crop.bottom,height)));
  float r=crop.edge()/2f;
  float scale=2*r/(mode==0?Math.max(region.width(),region.height()):Math.min(region.width(),region.height()));
  float w=region.width()*scale/2,h=region.height()*scale/2;
  canvas.save();
  if(mode==2){
   Path circle=new Path();circle.addCircle(256,256,r,Path.Direction.CW);canvas.clipPath(circle);
  }else canvas.clipRect(256-r,256-r,256+r,256+r);
  canvas.drawBitmap(src,region,new RectF(256-w,256-h,256+w,256+h),new Paint(Paint.FILTER_BITMAP_FLAG));
  canvas.restore();
 }
 @SuppressWarnings("deprecation")
 void save(Bitmap bitmap,String label)throws IOException{
  String key=id();
  ByteArrayOutputStream webp=new ByteArrayOutputStream();
  for(int q=94;q>=4;q-=10){
   webp.reset();
   if(!bitmap.compress(Bitmap.CompressFormat.WEBP,q,webp))throw new IOException();
   if(StickerRules.accepts(webp.size()))break;
  }
  if(!StickerRules.accepts(webp.size()))throw new IOException();
  dir.mkdirs();
  try(FileOutputStream out=new FileOutputStream(new File(dir,key+".webp"))){webp.writeTo(out);}
  try(FileOutputStream out=new FileOutputStream(new File(dir,key+".png"))){
   if(!Bitmap.createScaledBitmap(bitmap,96,96,true).compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException();
  }
  synchronized(Stickers.class){
   List<String> all=list("all");all.add(0,key);
   data.edit().putString("all",String.join(",",all)).putString("label."+key,label).apply();
  }
 }
}
