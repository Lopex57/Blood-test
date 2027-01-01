package br.dita;
import java.util.Locale;

final class Typing {
 static java.util.Map<String,String> shortcuts(String lines){
  java.util.Map<String,String> result=new java.util.LinkedHashMap<>();
  for(String line:lines.split("\n")){
   int separator=line.indexOf('=');
   if(separator<2)continue;
   String name=line.substring(0,separator).trim(),value=line.substring(separator+1).trim();
   if(name.matches("/[a-zA-Z0-9_]{1,30}")&&!value.isEmpty())result.put(name,value);
  }
  return result;
 }
 static String join(String before,String result){
  if(before.isEmpty()||result.isEmpty())return result;
  char last=before.charAt(before.length()-1);
  return (Character.isLetterOrDigit(last)||".!?,:;".indexOf(last)>=0)&&
    Character.isLetterOrDigit(result.charAt(0))?" "+result:result;
 }
 static final class Context {
  final String left;
  final boolean insideWord;
  Context(String left,CharSequence right){
   this.left=left;
   insideWord=right!=null&&right.length()>0&&Character.isLetterOrDigit(right.charAt(0));
  }
  String word(){return insideWord?"":Typing.word(left);}
 }
 static Context context(CharSequence text,int start,int end){
  if(text==null||start!=end||start<0||start>text.length())return null;
  return new Context(text.subSequence(0,start).toString(),text.subSequence(start,text.length()));
 }
 static String word(String prefix){
  int i=prefix.length();
  while(i>0&&Character.isLetter(prefix.charAt(i-1)))i--;
  if(i>0&&"@./_".indexOf(prefix.charAt(i-1))>=0)return "";
  return prefix.substring(i);
 }
 static final String[] COMMON=("você vocês vou vamos volta voltar verdade vida viagem vale valeu ver vem veio vez vai vídeo "+
  "não nós nosso nossa nome novo nova noite nada nunca agora até amanhã assim aqui ainda alguém algo antes após também tudo todo todos tempo trabalho trabalhar tenho tem tarde terça três talvez telefone "+
  "obrigado obrigada ótimo ótima olá hoje hora horas ontem oi bom boa bem beleza brasil brasileiro buscar buscaram buscará "+
  "com como casa coisa coisas claro certo certeza contato café conversa conversar chegar chegou cidade dia dias depois desculpa dinheiro domingo dois duas deixar "+
  "está estão estou estávamos esse essa isso então ele ela eles elas eu escola encontro enviar fazer faz falar feliz família falaram foi fora final gente grande gosto já junto legal mais muito muita mundo melhor mesmo meu minha mensagem manhã mercado menos mês "+
  "pode podem posso por porque preciso para pela pelo pessoa pessoas primeiro projeto próximo quando quanto quero que quem qual quarta quinta reunião resposta receber sim sobre semana sábado segunda sexta seu sua sem ser só sempre saúde saber sair são se te teclado também um uma último").split(" ");
 private static final java.util.regex.Pattern MARKS=java.util.regex.Pattern.compile("\\p{M}");
 private static final String[] PREFIXES=new String[COMMON.length];
 static {
  for(int i=0;i<COMMON.length;i++)PREFIXES[i]=fold(COMMON[i]);
 }
 static String fold(String s){
  return MARKS.matcher(java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD)).replaceAll("");
 }
 static String casing(String w,String s){
  if(w.isEmpty()||!Character.isUpperCase(w.charAt(0)))return s;
  if(w.length()>1&&w.equals(w.toUpperCase(Locale.ROOT)))return s.toUpperCase(Locale.ROOT);
  return Character.toUpperCase(s.charAt(0))+s.substring(1);
 }
 static String correct(String w,String personal){
  for(String saved:personal.split("[,\\s]+"))if(saved.equalsIgnoreCase(w))return w;
  String replacement;
  if(BloodCore.ENABLED){
   if(w.length()<3||w.length()>7)return w;
   replacement=BloodCore.correct(w.toLowerCase(Locale.ROOT));
   return replacement==null?w:casing(w,replacement);
  }
  switch(w.toLowerCase(Locale.ROOT)){
   case "voce":case "vcoe":replacement="você";break;
   case "voces":replacement="vocês";break;
   case "nao":case "nãp":replacement="não";break;
   case "tambem":replacement="também";break;
   case "amanha":replacement="amanhã";break;
   case "obrigdo":replacement="obrigado";break;
   case "entao":replacement="então";break;
   case "reuniao":replacement="reunião";break;
   case "tecldao":replacement="teclado";break;
   case "poruqe":replacement="porque";break;
   case "agroa":replacement="agora";break;
   case "muuto":replacement="muito";break;
   default:return w;
  }
  return casing(w,replacement);
 }
 static boolean learnable(String typed,Context current){
  if(current==null||typed.length()<3||typed.length()>32||!typed.equals(current.word()))return false;
  int start=current.left.length()-typed.length();
  if(start>0&&!Character.isWhitespace(current.left.charAt(start-1)))return false;
  for(int i=0;i<typed.length();i++)if(!Character.isLetter(typed.charAt(i)))return false;
  return true;
 }
 static String learned(java.util.Map<String,?> counts){
  java.util.List<String> words=new java.util.ArrayList<>();
  for(String w:counts.keySet())if(counts.get(w) instanceof Integer&&(Integer)counts.get(w)>=2)words.add(w);
  words.sort((a,b)->{
   int order=Integer.compare((Integer)counts.get(b),(Integer)counts.get(a));
   return order==0?a.compareTo(b):order;
  });
  return String.join(",",words);
 }
 static java.util.Set<String> suggest(String w,String personal,Lexicon... dictionaries){
  java.util.Set<String> out=new java.util.LinkedHashSet<>();
  if(w.isEmpty())return out;
  String prefix=fold(w),fixed=correct(w,personal);
  if(!fixed.equals(w))out.add(fixed);
  for(String[] source:new String[][]{personal.split("[,\\s]+"),COMMON}){
   if(source==COMMON){
    for(Lexicon dictionary:dictionaries)if(dictionary!=null)dictionary.add(w,out);
    if(out.size()>=3)return out;
   }
   for(int i=0;i<source.length;i++){
    String candidate=source[i];
    if(!candidate.isEmpty()&&!candidate.equalsIgnoreCase(w)&&(source==COMMON?PREFIXES[i]:fold(candidate)).startsWith(prefix))
     out.add(casing(w,candidate));
    if(out.size()==3)return out;
   }
  }
  return out;
 }
 // Layout is in keyboard coordinates. Pointer events stay local to the held key.
 static final class AccentStrip {
  final int start,top,cell,height,anchor,left,count,keyHeight,slop;
  final String choices;
  AccentStrip(String options,int keyboardWidth,int x,int y,int keyWidth,int keyHeight,
              int margin,int preferredCell,int preferredHeight,int slop){
   this.keyHeight=keyHeight;this.slop=slop;
   count=options.length();
   cell=Math.min(preferredCell,(keyboardWidth-2*margin)/count);
   int center=x+keyWidth/2;
   int last=keyboardWidth-margin-cell*count;
   // Move entire slots to the left near the right edge. Keep the default above the key.
   int available=Math.max(0,Math.min(count-1,(center-margin-cell/2)/cell));
   int shift=Math.max(0,(center-cell/2-last+cell-1)/cell);
   start=Math.max(margin,Math.min(last,center-cell/2-Math.min(available,shift)*cell));
   anchor=Math.max(0,Math.min(count-1,(center-start)/cell));
   left=start-x;
   height=Math.min(preferredHeight,y);
   top=y-height;
   choices=options.substring(1,anchor+1)+options.charAt(0)+options.substring(anchor+1);
  }
  int index(float x,float y){
   if(y < -height || y >= keyHeight+slop || x<left-slop || x>=left+cell*count+slop)return -1;
   return Math.max(0,Math.min(count-1,(int)((x-left)/cell)));
  }
 }
 static String accents(String key){
  String choices;
  if(BloodCore.ENABLED){
   if(key.length()!=1)return "";
   choices=BloodCore.accents(Character.toLowerCase(key.charAt(0)));
   if(choices==null)return "";
   return Character.isUpperCase(key.charAt(0))?choices.toUpperCase(Locale.ROOT):choices;
  }
  switch(key.toLowerCase(Locale.ROOT)){
   case "a": choices="áàâã";break;
   case "e": choices="éêè";break;
   case "i": choices="íì";break;
   case "o": choices="óôõò";break;
   case "u": choices="úüù";break;
   case "c": choices="ç";break;
   case "n": choices="ñ";break;
   default:return "";
  }
  return Character.isUpperCase(key.charAt(0))?choices.toUpperCase(Locale.ROOT):choices;
 }
 static boolean period(String before,long elapsed){
  boolean pair=before.length()==2&&before.endsWith(" ")&&Character.isLetterOrDigit(before.charAt(0));
  return BloodCore.ENABLED?BloodCore.period(pair,elapsed):elapsed>=0&&elapsed<=450&&pair;
 }
}
