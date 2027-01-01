package br.dita;
import java.io.*;
import java.util.*;

final class NextWords {
 private final Map<String,String[]> table=new HashMap<>();
 private static final String[] NONE={};
 NextWords(InputStream data)throws IOException{
  try(BufferedReader in=new BufferedReader(new InputStreamReader(data,"UTF-8"))){
   for(String line;(line=in.readLine())!=null;){
    int split=line.indexOf('\t');
    if(split>0)table.put(line.substring(0,split),line.substring(split+1).split(" "));
   }
  }
 }
 static String prefix(Typing.Context current){
  if(current==null||current.insideWord||!current.left.endsWith(" "))return "";
  String left=current.left;
  int end=left.length()-1,start=end,words=0;
  while(start>0&&words<2){
   int prior=start;
   while(start>0&&Character.isLetter(left.charAt(start-1)))start--;
   if(prior==start)return "";
   if(start>0&&left.charAt(start-1)!=' ')return "";
   words++;
   if(start<2||words==2||!Character.isLetter(left.charAt(start-2)))break;
   start--;
  }
  return left.substring(start,end).toLowerCase(Locale.ROOT);
 }
 String[] lookup(String prefix){
  String[] pair=table.get(prefix);
  if(pair!=null)return pair;
  return table.getOrDefault(prefix.substring(prefix.lastIndexOf(' ')+1),NONE);
 }
}
