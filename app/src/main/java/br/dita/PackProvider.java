package br.dita;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
import java.util.*;

public class PackProvider extends ContentProvider {
 Stickers store;
 public boolean onCreate(){store=new Stickers(getContext());return true;}
 public Cursor query(Uri uri,String[] projection,String where,String[] args,String order){
  List<String> path=uri.getPathSegments();
  if(path.isEmpty())return null;
  if(path.get(0).equals("metadata")){
   MatrixCursor rows=new MatrixCursor(new String[]{"sticker_pack_identifier","sticker_pack_name","sticker_pack_publisher","sticker_pack_icon",
    "android_play_store_link","ios_app_download_link","sticker_pack_publisher_email","sticker_pack_publisher_website",
    "sticker_pack_privacy_policy_website","sticker_pack_license_agreement_website","image_data_version","whatsapp_will_not_cache_stickers","animated_sticker_pack"});
   for(String id:store.list("packs"))if(path.size()==1||id.equals(path.get(1)))
    rows.addRow(new Object[]{id,store.title(id),"Tylo","tray.png","","","","","","","1",0,0});
   return rows;
  }
  if(path.size()!=2||!path.get(0).equals("stickers")||!StickerRules.valid(path.get(1)))return null;
  MatrixCursor rows=new MatrixCursor(new String[]{"sticker_file_name","sticker_emoji","sticker_accessibility_text"});
  for(String id:store.members(path.get(1)))rows.addRow(new Object[]{id+".webp","🙂",store.name(id)});
  return rows;
 }
 public String getType(Uri uri){
  List<String> path=uri.getPathSegments();
  if(path.isEmpty())return null;
  String route=path.get(0);
  if(route.equals("stickers_asset"))return "tray.png".equals(uri.getLastPathSegment())?"image/png":"image/webp";
  if(!route.equals("stickers")&&!route.equals("metadata"))return null;
  String kind=route.equals("metadata")&&path.size()==2?"item":"dir";
  return "vnd.android.cursor."+kind+"/vnd."+Stickers.WA+"."+route;
 }
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  List<String> p=uri.getPathSegments();
  if(!mode.equals("r")||p.size()!=3||!p.get(0).equals("stickers_asset")||!StickerRules.valid(p.get(1)))throw new FileNotFoundException();
  String name=StickerRules.asset(store.members(p.get(1)),p.get(2));
  if(name==null)throw new FileNotFoundException();
  return ParcelFileDescriptor.open(new File(store.dir,name),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
