package br.dita;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;

public class MediaProvider extends PackProvider {
 public String getType(Uri uri){return "image/webp";}
 public Cursor query(Uri u,String[] projection,String where,String[] args,String order){
  String id=u.getLastPathSegment();
  if(!StickerRules.valid(id))return null;
  MatrixCursor rows=new MatrixCursor(new String[]{"_display_name","_size"});
  rows.addRow(new Object[]{"dita.webp",new File(store.dir,id+".webp").length()});
  return rows;
 }
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  String id=uri.getLastPathSegment();
  if(!mode.equals("r")||!StickerRules.valid(id)||uri.getPathSegments().size()!=1)throw new FileNotFoundException();
  return ParcelFileDescriptor.open(new File(store.dir,id+".webp"),ParcelFileDescriptor.MODE_READ_ONLY);
 }
}
