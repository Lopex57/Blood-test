package br.dita;
import java.util.*;

final class StickerRules {
 static boolean valid(String id){return id!=null&&id.matches("[0-9a-f]{32}");}
 static boolean packSize(int count){return count>=3&&count<=30;}
 static boolean accepts(int bytes){return bytes>0&&bytes<=100000;}
 static List<String> ids(String csv){
  List<String> out=new ArrayList<>();
  for(String id:csv.split(","))if(valid(id)&&!out.contains(id))out.add(id);
  return out;
 }
 static String asset(List<String> members,String name){
  if(members.isEmpty())return null;
  if("tray.png".equals(name))return members.get(0)+".png";
  for(String id:members)if(valid(id)&&(id+".webp").equals(name))return name;
  return null;
 }
 static boolean matches(String label,String query){
  return query.trim().isEmpty()||Typing.fold(label).contains(Typing.fold(query.trim()));
 }
}
