package br.dita;

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

class Icons {
 public static void main(String[] args) throws Exception {
  for(String name : new String[]{"back","next","wave","look","touch","write","book","bolt","keys","swap","privacy","add","smile","search","sticker","mic","shift","caps","erase","enter"}){
   File file=new File("app/src/main/res/drawable",name+".xml");
   Element vector=DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getDocumentElement();
   assert vector.getAttribute("android:width").equals("22dp"):name;
   assert vector.getAttribute("android:height").equals("22dp"):name;
   Element path=(Element) vector.getElementsByTagName("path").item(0);
   assert path.getAttribute("android:pathData").startsWith("M"):name;
   assert Float.parseFloat(path.getAttribute("android:strokeWidth"))>0:name;
   assert path.getAttribute("android:strokeColor").equals("#FFFFFF"):name;
  }
  String res="app/src/main/res/";
  javax.xml.parsers.DocumentBuilder parser=DocumentBuilderFactory.newInstance().newDocumentBuilder();
  Element adaptive=parser.parse(new File(res+"drawable-v33/logo.xml")).getDocumentElement();
  assert adaptive.getElementsByTagName("monochrome").getLength()==1;
  Element word=parser.parse(new File(res+"drawable/tylo_wordmark.xml")).getDocumentElement();
  assert word.getElementsByTagName("path").getLength()==4;
  Element symbol=(Element)parser.parse(new File(res+"drawable/wave.xml")).getElementsByTagName("path").item(0);
  Element foreground=(Element)parser.parse(new File(res+"drawable/tylo_foreground.xml")).getElementsByTagName("path").item(0);
  assert symbol.getAttribute("android:pathData").equals(foreground.getAttribute("android:pathData"));
  System.out.println("20 ícones, logotipo e símbolo adaptativo validados");
 }
}
