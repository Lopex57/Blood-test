package br.dita;
class Checks {
 public static void main(String[] args)throws Exception{
  if(BuildConfig.TYLO_BLOOD!=BloodCore.ENABLED)throw new AssertionError("Blood indisponível");
  for(boolean automatic:new boolean[]{false,true}){
   ShiftState shift=new ShiftState();
   shift.start(automatic,false);
   shift.tap(100,300);
   assert shift.upper!=automatic&&!shift.locked;
   shift.tap(250,300);
   assert shift.upper&&shift.locked;
   for(int n=0;n<20;n++){shift.afterInput();assert shift.upper&&shift.locked;}
   shift.start(false,true);
   assert shift.upper&&shift.locked;
   shift.tap(350,300);
   assert !shift.upper&&!shift.locked;
   shift.tap(380,300);
   assert shift.upper&&!shift.locked;
   shift.afterInput();
   assert !shift.upper;
   shift.tap(400,300);
   assert shift.upper&&!shift.locked;
   shift.tap(701,300);
   assert !shift.upper&&!shift.locked;
   shift.interrupt();
   shift.tap(710,300);
   assert shift.upper&&!shift.locked;
   shift.lock();shift.afterInput();
   assert shift.locked&&shift.upper;
   shift.start(false,false);
   assert !shift.locked&&!shift.upper;
  }
  NextWords next=new NextWords(new java.io.FileInputStream("app/src/main/res/raw/phrases.txt"));
  assert next.lookup(NextWords.prefix(new Typing.Context("Bom ","")))[0].equals("dia");
  assert next.lookup(NextWords.prefix(new Typing.Context("Hoje vou para ","")))[0].equals("casa");
  assert next.lookup("como você")[0].equals("está");
  assert next.lookup("muito")[0].equals("obrigado");
  assert NextWords.prefix(null).isEmpty();
  assert NextWords.prefix(new Typing.Context("bom ","a")).isEmpty();
  assert NextWords.prefix(new Typing.Context("bom","")).isEmpty();
  assert NextWords.prefix(new Typing.Context("x@y.com ","")).isEmpty();
  assert next.lookup("xyzzy").length==0;
  assert Typing.learnable("Azure",new Typing.Context("usar Azure",""));
  assert !Typing.learnable("Azure",new Typing.Context("user@Azure",""));
  assert !Typing.learnable("abc",new Typing.Context("abc","d"));
  assert !Typing.learnable("abc",null);
  assert !Typing.learnable("abc123",new Typing.Context("abc123",""));
  java.util.Map<String,Integer> counts=new java.util.HashMap<>();
  counts.put("Azure",4);counts.put("Azul",2);counts.put("Azuis",1);
  assert Typing.learned(counts).equals("Azure,Azul");
  Lexicon freq=new Lexicon(new java.io.FileInputStream("app/src/main/res/raw/frequency.gz"));
  Lexicon expanded=new Lexicon(new java.io.FileInputStream("app/src/main/res/raw/expanded.gz"));
  assert Typing.suggest("fotossint","",freq,expanded).contains("fotossíntese");
  assert Typing.suggest("paralelepip","",freq,expanded).contains("paralelepípedo");
  assert Typing.suggest("tra","",freq,expanded).equals(Typing.suggest("tra","",freq));
  assert Typing.suggest("Az",Typing.learned(counts),freq).iterator().next().equals("Azure");
  assert !Typing.suggest("nao","",freq,expanded).contains("nâo");
  assert !Typing.suggest("voc","",freq,expanded).contains("voce");
  assert Typing.suggest("computad","",freq).contains("computador");
  assert Typing.suggest("tra","",freq).size()==3;
  assert Typing.suggest("nao","",freq).iterator().next().equals("não");
  assert Typing.suggest("Ty","Tylo",freq).iterator().next().equals("Tylo");
  assert Typing.suggest("","",freq).isEmpty();
  String[] variants={"áàâã","éêè","íì","óôõò","úüù","ç","ñ"};
  for(int i=0;i<variants.length;i++){
   String key="aeioucn".substring(i,i+1);
   assert Typing.accents(key).equals(variants[i]);
   assert Typing.accents(key.toUpperCase(java.util.Locale.ROOT)).equals(variants[i].toUpperCase(java.util.Locale.ROOT));
   for(int width:new int[]{160,200,210,240,320,411,720,1080})for(int height:new int[]{32,40,52,72}){
    for(int x=0;x<=width-width/10;x++){
     Typing.AccentStrip strip=new Typing.AccentStrip(variants[i],width,x,height,width/10,height,4,50,56,8);
     assert strip.top>=0&&strip.top+strip.height==height;
     assert strip.start>=4&&strip.start+strip.cell*strip.count<=width-4;
     assert strip.choices.charAt(strip.anchor)==variants[i].charAt(0);
     assert strip.index(width/20,height/2)==strip.anchor;
     for(int j=0;j<strip.count;j++){
      int mid=strip.left+j*strip.cell+strip.cell/2;
      assert strip.index(mid,height/2)==j;
      assert strip.index(mid,-strip.height/2)==j;
      assert strip.choices.indexOf(variants[i].charAt(j))>=0;
     }
     assert strip.index(10,height+10)==-1;
     assert strip.index(strip.left-12,height/2)==-1;
     assert strip.index(strip.left+strip.cell*strip.count+12,height/2)==-1;
    }
   }
  }
  for(int i=0;i<50;i++)assert Precision.choose('l',i*.01f,0,1,1,2,Precision.bit('ç'),false)!='ç';
  assert Precision.middle(false).equals("asdfghjkl")&&Precision.middle(true).endsWith("ç");
  assert Precision.x('g',false)==4.5f;
  for(boolean full:new boolean[]{true,false}){
   String line=Precision.middle(full);
   for(char letter:line.toCharArray()){
    assert Precision.choose(letter,0,0,1,1,1,0,full)==letter;
    assert Precision.choose(letter,.49f,0,1,1,1,0,full)==letter;
   }
   assert Precision.choose('s',-.59f,0,1,1,1,0,full)=='a';
  }
  assert Typing.accents("c").equals("ç")&&Typing.accents("C").equals("Ç");
  assert Typing.accents("a").equals("áàâã");
  for(String row:Precision.ROWS)for(char c:row.toCharArray())assert Precision.choose(c,0,0,1,1,2)==c;
  assert Precision.choose('a',.49f+Precision.motion(.21f),0,1,1,1)=='s';
  assert Precision.choose('a',.49f,0,1,1,1)=='a';
  assert Precision.choose('a',.525f,0,1,1,0)=='a';
  assert Precision.choose('a',.525f,0,1,1,2)=='s';
  StickerCrop crop=new StickerCrop();
  assert crop.edge()==480;
  crop.corner(true,true,.2f,.3f);crop.corner(false,false,.9f,.8f);
  assert crop.pixel(crop.left,800)==160 && crop.pixel(crop.bottom,1000)==800;
  StickerCrop copy=new StickerCrop(crop);copy.move(1,-1);
  assert copy.right==1 && copy.top==0 && crop.left==.2f;
  copy.zoom(2);assert Math.abs(copy.right-copy.left-.35f)<.001f;
  copy.zoom(.01f);assert copy.left>=0 && copy.right<=1 && copy.top>=0 && copy.bottom<=1;
  copy.corner(false,false,-5,-5);assert copy.right-copy.left>.099f;
  copy.size=20;assert copy.edge()==96;copy.size=50;assert copy.edge()==240;
  copy.size=200;assert copy.edge()==480;
  int mask=Precision.nextLetters("Cas","");
  assert (mask&Precision.bit('a'))!=0;
  assert Precision.choose('s',-.48f,0,1,1,1,mask)=='a';
  assert Precision.choose('s',-.48f,0,1,1,1,0)=='s';
  assert Precision.choose('s',0,0,1,1,1,mask)=='s';
  assert Precision.nextLetters("c","")==0;
  assert Precision.nextLetters("xy","xylo")==Precision.bit('l');
  Precision.Sample tap=new Precision.Sample('s',-.4f,0,'s',100);
  assert !tap.replacement('a',300);
  tap.deleted=true;
  assert tap.replacement('a',400)&&!tap.replacement('a',1800);
  assert !tap.replacement('s',400)&&!tap.replacement('p',400);
  float bias=0;
  for(int n=0;n<100;n++)bias=Precision.adapt(bias,.6f);
  assert bias>0&&bias<=.13f;
  assert Precision.choose('s',-.45f-bias,0,1,1,1)=='a';
  assert Typing.accents("A").contains("Ã");
  assert Typing.accents("e").contains("ê");
  assert Typing.accents("z").isEmpty();
  assert Typing.period("á ",310);
  assert !Typing.period("! ",100);
  assert !Typing.period("a ",600);
  assert Typing.correct("Voce","").equals("Você");
  assert Typing.correct("nao","nao").equals("nao");
  assert Typing.word("oi, amanhã").equals("amanhã");
  assert Typing.word("eu@site").isEmpty();
  assert Typing.suggest("Di","Dita").contains("Dita");
  assert Typing.suggest("v","").size()==3;
  assert Typing.shortcuts("/ola=Bom dia\nruim\n/a=a=b").get("/a").equals("a=b");
  assert Typing.shortcuts("/oi=\nsem=valor").isEmpty();
  assert Typing.join("!","Oi").equals(" Oi");
  assert Typing.join(" ","Olá").equals("Olá");
  assert Typing.join("a",",").equals(",");
  assert Appearance.DIGITS.equals("1234567890");
  assert Appearance.extraNumbers(0,true);
  assert !Appearance.extraNumbers(0,false);
  assert !Appearance.extraNumbers(1,true);
  assert !Appearance.extraNumbers(2,true);
  assert Appearance.row(52,false)==52;
  assert Appearance.row(52,true)==38;
  assert Appearance.row(100,false)==72;
  assert Appearance.row(0,false)==40;
  assert Appearance.row(64,true)==44;
  assert Appearance.inset(400,80,300)==40;
  assert Appearance.inset(320,80,300)==10;
  assert Appearance.inset(260,80,300)==0;
  assert Appearance.inset(500,100,300)==0;
  for(boolean night:new boolean[]{false,true}){
   Appearance palette=new Appearance("system",night);
   assert palette.light!=night;
   assert Math.abs((palette.text&255)-(palette.normal&255))>180;
   assert Math.abs((palette.accent&255)-(palette.onAccent&255))>180;
   assert new Appearance("light",night).light;
   assert !new Appearance("dark",night).light;
  }
  assert Typing.context("oi voce",7,7).word().equals("voce");
  assert Typing.context("café",2,2).word().isEmpty();
  assert Typing.context("teste",0,5)==null;
  assert Typing.context("abc",-1,-1)==null;
  assert Typing.context("abc",4,4)==null;
  assert Typing.context("abc!",3,3).word().equals("abc");
  assert Typing.context("",0,0).word().isEmpty();
  assert Typing.suggest("na","").contains("não");
  assert Typing.suggest("Voce","").iterator().next().equals("Você");
  String a="0123456789abcdef0123456789abcdef",b="abcde0123456789fabcde0123456789f";
  java.util.List<String> pack=StickerRules.ids(a+","+a+",../private");
  assert pack.size()==1;
  assert StickerRules.packSize(3)&&StickerRules.packSize(30);
  assert !StickerRules.packSize(2)&&!StickerRules.packSize(31);
  assert StickerRules.accepts(100000)&&!StickerRules.accepts(100001)&&!StickerRules.accepts(0);
  assert StickerRules.asset(pack,"tray.png").equals(a+".png");
  assert StickerRules.asset(pack,a+".webp").equals(a+".webp");
  assert StickerRules.asset(pack,b+".webp")==null;
  assert StickerRules.asset(pack,"../"+a+".webp")==null;
  assert StickerRules.asset(StickerRules.ids(""),"tray.png")==null;
  assert StickerRules.matches("Coração","coracao");
  assert !StickerRules.matches("Festa","gato");
  assert TouchSpeed.strength(false,4)==TouchSpeed.SYSTEM;
  assert TouchSpeed.strength(true,-1)==0 && TouchSpeed.strength(true,9)==4;
  assert TouchSpeed.amplitude(4,true)==255;
  assert TouchSpeed.amplitude(TouchSpeed.SYSTEM,true)==-1;
  for(int speed=-1;speed<=TouchSpeed.max();speed++){
   int base=speed==-1?22:TouchSpeed.duration(speed);
   assert TouchSpeed.pulseMillis(speed,-1,false)==base;
   int last=0,previous=0;
   for(int strength=0;strength<=4;strength++){
    int amplitude=TouchSpeed.amplitude(strength,true);
    assert amplitude>last && amplitude<=255;
    assert TouchSpeed.amplitude(strength,false)==-1;
    assert TouchSpeed.pulseMillis(speed,strength,true)==base;
    int fallback=TouchSpeed.pulseMillis(speed,strength,false);
    assert fallback>previous && fallback<=48;
    last=amplitude;previous=fallback;
   }
  }
  assert TouchSpeed.duration(TouchSpeed.DEFAULT)==22;
  for(int n=0;n<=TouchSpeed.max();n++){
   assert TouchSpeed.mode(false,n)==TouchSpeed.SYSTEM;
   assert TouchSpeed.mode(true,n)==n;
  }
  assert TouchSpeed.duration(-10)==32;
  assert TouchSpeed.duration(10)==5;
  for(int n=0;n<=TouchSpeed.max();n++){
   assert TouchSpeed.duration(n)>0;
   assert TouchSpeed.label(n).endsWith(TouchSpeed.duration(n)+" ms");
   if(n>0)assert TouchSpeed.duration(n)<TouchSpeed.duration(n-1);
  }
  assert Appearance.bottomPadding(9,0)==9;
  assert Appearance.bottomPadding(9,48)==57;
  assert Appearance.bottomPadding(9,24)==33;
  assert Appearance.cursorSteps(10,0,14,8,false)==0;
  assert Appearance.cursorSteps(15,23,14,8,false)==0;
  assert Appearance.cursorSteps(-28,2,14,8,false)==-2;
  assert Appearance.cursorSteps(14,22,14,8,true)==1;
  assert Math.abs(2*Appearance.EDGE+2+Appearance.SPACE-10)<0.001;
  assert EmojiCatalog.find("").size()==80;
  assert EmojiCatalog.find(" CORACAO ").size()>=6;
  assert EmojiCatalog.find("cafe").get(0).symbol.equals("☕");
  assert EmojiCatalog.find("foguete").get(0).symbol.equals("🚀");
  assert EmojiCatalog.find("zzzz").isEmpty();
  assert Appearance.cell(166,40)==41;
  assert Appearance.cell(130,64)==65;
  assert Appearance.cell(60,64)==60;
  for(int h=32;h<=72;h++){
   int available=5*h-Math.min(46,h)-Math.min(48,h);
   int cell=Appearance.cell(available,40);
   assert cell>=40&&cell<=available;
   assert available-(available/cell)*cell<7;
  }
  System.out.println("OK");
 }
}
