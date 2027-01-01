package br.dita;

import android.app.Activity;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

public class Setup extends Activity {
 Appearance colors;
 LinearLayout root,box;
 KeyPreview sample;
 String screen,theme;
 TextView mic,status,lookSummary,buzzSummary,voiceSummary;
 View activation;
 int muted,canvas;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 SharedPreferences prefs(){return getSharedPreferences("dita",MODE_PRIVATE);}
 GradientDrawable shape(int fill,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));return d;
 }
 Drawable ripple(int fill,int radius){
  return new RippleDrawable(ColorStateList.valueOf(0x25888888),shape(fill,radius),shape(0xffffffff,radius));
 }
 LinearLayout column(){
  LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);return layout;
 }
 TextView text(String value,int size,int ink){
  TextView t=new TextView(this);t.setText(value);t.setTextSize(size);TyloStyle.type(t,size);t.setTextColor(ink);
  t.setIncludeFontPadding(false);return t;
 }
 TextView label(String value,int size,int ink){
  TextView t=text(value,size,ink);box.addView(t);return t;
 }
 void sectionTitle(String name){
  box=root;
  TextView heading=label(name,14,muted);
  heading.setPadding(dp(10),dp(22),0,dp(8));
  if(android.os.Build.VERSION.SDK_INT>=28)heading.setAccessibilityHeading(true);
 }
 void section(String name){
  sectionTitle(name);
  box=column();box.setBackground(shape(colors.normal,20));
  box.setPadding(dp(16),dp(3),dp(16),dp(3));root.addView(box,-1,-2);
 }
 void note(String s){
  TextView t=text(s,13,muted);t.setLineSpacing(dp(2),1);
  t.setPadding(dp(10),dp(9),dp(10),dp(4));root.addView(t);
 }
 ImageView icon(int id,int color){
  ImageView v=new ImageView(this);v.setImageResource(id);v.setColorFilter(color);return v;
 }
 TextView entry(int id,String title,String summary,Runnable action){
  if(box.getChildCount()>0){
   View rule=new View(this);rule.setBackgroundColor(colors.light?0xffe7e7ea:0xff323235);
   LinearLayout.LayoutParams margins=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)/2));
   margins.leftMargin=dp(36);box.addView(rule,margins);
  }
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(56));
  row.setPadding(0,dp(10),0,dp(10));row.setBackground(ripple(0,12));
  row.addView(icon(id,colors.text),dp(23),dp(23));
  TextView titleView=text(title,16,colors.text);titleView.setPadding(dp(13),0,dp(4),0);
  row.addView(titleView,new LinearLayout.LayoutParams(0,-2,1));
  TextView detail=text(summary,14,muted);detail.setMaxWidth(dp(92));detail.setMaxLines(2);
  detail.setGravity(Gravity.END);row.addView(detail);
  row.addView(icon(R.drawable.next,muted),dp(18),dp(17));
  row.setOnClickListener(v->action.run());box.addView(row,-1,-2);return detail;
 }
 TextView button(String s,boolean main,Runnable action){
  TextView t=text(s,16,main?colors.onAccent:colors.text);
  t.setBackground(ripple(main?colors.accent:colors.normal,16));
  t.setGravity(17);t.setMinHeight(dp(50));t.setPadding(dp(10),dp(8),dp(10),dp(8));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);
  box.addView(t,lp);t.setOnClickListener(v->action.run());return t;
 }
 void go(String name){startActivity(new Intent(this,Setup.class).putExtra("screen",name));}
 void heading(String title){
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
  boolean home=screen.equals("home");
  if(!home){
   ImageView back=icon(R.drawable.back,colors.text);
   back.setBackground(ripple(colors.normal,16));
   back.setContentDescription("Voltar");back.setOnClickListener(v->finish());
   bar.addView(back,dp(46),dp(46));
   TextView h=text(title,26,colors.text);
   h.setPadding(dp(14),0,0,0);bar.addView(h,new LinearLayout.LayoutParams(0,-2,1));
  }else{
   ImageView mark=icon(R.drawable.wave,colors.text);
   mark.setBackground(TyloStyle.tile(colors.light,dp(48)));
   mark.setElevation(dp(3));bar.addView(mark,dp(48),dp(48));
   ImageView word=icon(R.drawable.tylo_wordmark,colors.text);
   word.setContentDescription(title);word.setScaleType(ImageView.ScaleType.FIT_START);
   word.setPadding(dp(12),dp(2),dp(8),dp(2));
   bar.addView(word,new LinearLayout.LayoutParams(0,dp(48),1));
   status=text("",13,colors.text);status.setBackground(shape(colors.normal,24));
   status.setPadding(dp(12),dp(8),dp(12),dp(8));bar.addView(status);
  }
  root.addView(bar,-1,-2);
 }
 void systemSettings(){
  section("Sistema");
  entry(R.drawable.swap,"Trocar teclado","",()->getSystemService(InputMethodManager.class).showInputMethodPicker());
  entry(R.drawable.keys,"Teclados do Android","",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  entry(R.drawable.privacy,"Privacidade","",()->go("privacy"));
 }
 void home(){
  heading("tylo");
  activation=button("Ativar o Tylo",true,()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  EditText test=new EditText(this);
  test.setHint("Teste o teclado aqui");test.setHintTextColor(muted);test.setTextColor(colors.text);test.setTextSize(16);
  test.setBackground(shape(colors.normal,18));test.setSingleLine();test.setSaveEnabled(false);
  test.setPadding(dp(16),0,dp(16),0);
  Drawable keys=getDrawable(R.drawable.keys).mutate();keys.setTint(muted);
  test.setCompoundDrawablesWithIntrinsicBounds(keys,null,null,null);test.setCompoundDrawablePadding(dp(12));
  LinearLayout.LayoutParams field=new LinearLayout.LayoutParams(-1,dp(54));field.topMargin=dp(22);
  root.addView(test,field);
  section("Teclado");
  lookSummary=entry(R.drawable.look,"Aparência","",()->go("look"));
  buzzSummary=entry(R.drawable.touch,"Toque e gestos","",()->go("touch"));
  entry(R.drawable.write,"Digitação","",()->go("typing"));
  voiceSummary=entry(R.drawable.mic,"Ditado","",()->go("voice"));
  section("Biblioteca");
  entry(R.drawable.sticker,"Minhas figurinhas","",()->startActivity(new Intent(this,StickerActivity.class)));
  entry(R.drawable.book,"Dicionário pessoal","",()->go("words"));
  entry(R.drawable.bolt,"Atalhos de texto","",()->go("shortcuts"));
  systemSettings();
  TextView version=text(BuildConfig.TYLO_BLOOD?
    "Tylo Blood 2.15  ·  "+(BloodCore.ENABLED?"Blood ativo":"Modo Java"):
    "Tylo 2.15  ·  Digite no seu ritmo.",13,muted);
  version.setGravity(Gravity.CENTER);version.setPadding(0,dp(20),0,dp(8));root.addView(version);
 }
 void testField(){
  section("Teste o teclado");
  EditText edit=new EditText(this);edit.setHint("Toque aqui para digitar");edit.setTextSize(16);
  edit.setHintTextColor(muted);edit.setTextColor(colors.text);edit.setMinLines(2);edit.setSaveEnabled(false);
  edit.setBackground(null);edit.setPadding(0,dp(12),0,dp(12));
  edit.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
  box.addView(edit,-1,-2);
 }
 void preview(){if(sample!=null)sample.invalidate();}
 void look(){
  heading("Aparência");
  sample=new KeyPreview(this);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(206));lp.topMargin=dp(14);
  root.addView(sample,lp);
  themes();
  section("Tamanho do teclado");
  slider("height","Altura",40,72,52);
  slider("width","Largura",80,100,100);
  box=root;
  button("Restaurar tamanho padrão",false,()->{prefs().edit().remove("height").remove("width").apply();recreate();});
  section("Teclas");
  toggle(Appearance.NUMBER_ROW,"Linha numérica");
  slider("size","Tamanho das letras",16,26,21);
  slider("radius","Cantos arredondados",0,22,10);
  toggle("contrast","Alto contraste");
  note("A prévia é ilustrativa. Reabra o teclado para aplicar os ajustes.");
  testField();
 }
 void voice(){
  heading("Ditado");
  sectionTitle("Microfone");
  mic=button("Permitir microfone",true,()->{
   if(prefs().getBoolean("asked_audio",false)&&!shouldShowRequestPermissionRationale("android.permission.RECORD_AUDIO"))
    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName())));
   else{
    prefs().edit().putBoolean("asked_audio",true).apply();
    requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);
   }
  });
  note("O microfone é opcional. O serviço de voz do Android pode processar o áudio online.");
  section("Reconhecimento");
  toggle("continuous","Ditado contínuo");
  note("Após cada frase, o microfone recomeça a ouvir até você parar, sair do campo ou ocorrer um erro.");
  testField();
 }
 void touch(){
  heading("Toque e gestos");
  section("Vibração");touchSettings();
  section("Barra de espaço");
  toggle("slide","Deslizar para mover o cursor");
  slider("step","Distância por caractere",8,28,14);
  note("Quanto menor a distância, mais rápido o cursor se move.");
  section("Pressão longa");
  toggle("hold","Acentos ao segurar");
  slider("accent_ms","Tempo de ativação",150,600,300);
  toggle("accent_buzz","Vibrar ao selecionar");
  toggle("dedicated_c","Exibir tecla Ç dedicada");
  note("Segure C e solte para escrever ç. Os acentos aparecem acima da tecla. Deslize para o lado e solte na opção desejada. Arraste para fora para cancelar.");
  testField();
 }
 void precision(){
  heading("Precisão do toque");
  section("Reconhecimento");
  toggle("precise","Reconhecimento inteligente");
  toggle("motion","Compensação de movimento");
  slider("sensitivity","Sensibilidade",0,2,1);
  toggle("context_touch","Correção contextual");
  note("Em toques ambíguos, usa o início da palavra e o dicionário local para escolher entre letras vizinhas.");
  section("Aprendizado local");
  toggle("adaptive","Adaptação à digitação");
  button("Redefinir aprendizado",false,()->{
   getSharedPreferences("touch_offsets",0).edit().clear().apply();
   Toast.makeText(this,"Aprendizado redefinido",Toast.LENGTH_SHORT).show();
  });
  note("Correções rápidas e repetidas ajustam o toque. Só são salvos deslocamentos médios e contagens neste aparelho.");
  note("O reconhecimento compara letras vizinhas nos toques de borda. Desative para usar as áreas fixas. Os demais ajustes dependem dele.");
  testField();
 }
 void typing(){
  heading("Digitação");
  section("Ao escrever");
  toggle("auto","Correção automática");
  toggle("suggest","Sugestões de palavras");
  toggle("predict","Prever próxima palavra");
  toggle("period","Ponto com dois espaços");
  section("Vocabulário local");
  toggle("learn_words","Aprender palavras");
  note("Ao ativar, o Tylo guarda até 256 palavras digitadas e suas contagens neste aparelho. Sugere cada palavra após duas ocorrências. Desativar interrompe o uso e preserva os dados.");
  button("Apagar palavras aprendidas",false,()->{
   getSharedPreferences("vocabulary",0).edit().clear().apply();
   Toast.makeText(this,"Palavras aprendidas apagadas",Toast.LENGTH_SHORT).show();
  });
  section("Precisão");
  entry(R.drawable.touch,"Precisão do toque","",()->go("precision"));
  section("Personalização");
  entry(R.drawable.book,"Dicionário pessoal","",()->go("words"));
  entry(R.drawable.bolt,"Atalhos de texto","",()->go("shortcuts"));
  testField();
 }
 void privacy(){
  heading("Privacidade");
  section("Neste aparelho");
  label("Se você ativar Aprender palavras, o Tylo salva palavras individuais e contagens locais. Apague-as em Digitação. Dicionário, atalhos e figurinhas são salvos no aparelho.",15,colors.text).setPadding(0,dp(16),0,dp(16));
  note("O histórico da área de transferência guarda apenas itens importados. Eles expiram após uma hora. Favoritos ficam até encerrar o serviço ou apagar.");
  section("Dicionários offline");
  try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(getResources().openRawResource(R.raw.credits),"UTF-8"))){
   StringBuilder credits=new StringBuilder();
   for(String line;(line=reader.readLine())!=null;)credits.append(line).append("\n");
   label(credits.toString().trim(),14,colors.text).setPadding(0,dp(14),0,dp(14));
  }catch(java.io.IOException ignored){}
  section("Compartilhamento");
  label("O serviço de ditado pode enviar áudio para processamento online. O WhatsApp pode consultar os pacotes de figurinhas que você criar para ele.",15,colors.text).setPadding(0,dp(16),0,dp(16));
 }
 void style(Switch control){
  control.setTextColor(colors.text);control.setSwitchPadding(dp(8));
  control.setThumbTintList(ColorStateList.valueOf(0xffffffff));
  control.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},
    new int[]{colors.light?0xff242426:0xff77777e,colors.light?0xffbebec4:0xff404046}));
 }
 void toggle(String id,String text){
  Switch option=new Switch(this);
  option.setText(text);option.setTextSize(16);option.setMinHeight(dp(50));
  option.setChecked(prefs().getBoolean(id,!id.equals("continuous")&&!id.equals("contrast")&&!id.equals("context_touch")&&!id.equals("dedicated_c")&&!id.equals("learn_words")));
  option.setOnCheckedChangeListener((button,value)->{
   prefs().edit().putBoolean(id,value).apply();preview();
  });
  style(option);
  box.addView(option);
 }
 void field(String id,String hint){
  EditText edit=new EditText(this);edit.setId(id.equals("words")?111:112);edit.setHint(hint);edit.setText(prefs().getString(id,id.equals("shortcuts")?"/oi=Olá, tudo bem?":""));
  edit.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  edit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(3000)});
  edit.setMinLines(4);edit.setGravity(Gravity.TOP);edit.setTextSize(16);
  edit.setTextColor(colors.text);edit.setHintTextColor(muted);
  edit.setBackground(null);edit.setPadding(0,dp(14),0,dp(14));
  box.addView(edit,-1,-2);
  box=root;
  button("Salvar",true,()->{
   String value=edit.getText().toString().trim();
   if(id.equals("shortcuts")&&!value.isEmpty()){
    java.util.Map<String,String> parsed=Typing.shortcuts(value);
    int count=0;
    for(String line:value.split("\n"))if(!line.trim().isEmpty())count++;
    if(parsed.size()!=count){
     edit.setError("Use /nome=texto em cada linha, sem repetir atalhos.");return;
    }
   }
   prefs().edit().putString(id,value).apply();
   Toast.makeText(this,"Salvo neste aparelho",Toast.LENGTH_SHORT).show();
  });
 }
 void slider(String id,String title,int min,int max,int initial){
  int value=prefs().getInt(id,initial);
  LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
  box.addView(line,-1,-2);
  TextView name=text(title,16,colors.text);
  name.setPadding(0,dp(16),0,dp(4));line.addView(name,new LinearLayout.LayoutParams(0,-2,1));
  TextView caption=text(caption(id,value),14,muted);
  line.addView(caption);
  caption.setPadding(0,dp(16),0,dp(4));
  SeekBar slider=new SeekBar(this);
  slider.setProgressTintList(ColorStateList.valueOf(colors.text));slider.setThumbTintList(ColorStateList.valueOf(colors.text));
  slider.setContentDescription(title);
  slider.setMax(max-min);slider.setProgress(value-min);
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){}
   public void onProgressChanged(SeekBar bar,int progress,boolean user){
    caption.setText(caption(id,progress+min));
    if(user){prefs().edit().putInt(id,progress+min).apply();preview();}
   }
  });
  box.addView(slider,-1,dp(44));
 }
 void themes(){
  sectionTitle("Tema");
  RadioGroup group=new RadioGroup(this);
  group.setOrientation(LinearLayout.HORIZONTAL);group.setBackground(shape(colors.normal,18));group.setPadding(dp(3),dp(3),dp(3),dp(3));
  String[] names={"Sistema","Claro","Escuro"};
  String[] modes={"system","light","dark"};
  String current=prefs().getString("theme","dark");
  for(int i=0;i<names.length;i++){
   RadioButton tab=new RadioButton(this);
   tab.setId(120+i);
   tab.setButtonDrawable((android.graphics.drawable.Drawable)null);
   tab.setGravity(17);tab.setText(names[i]);tab.setTextSize(15);
   tab.setPadding(dp(2),0,dp(2),0);
   boolean selected=current.equals(modes[i]);
   GradientDrawable bg=new GradientDrawable();
   bg.setCornerRadius(dp(14));bg.setColor(selected?(colors.light?0xffe4e4e9:0xff414144):colors.normal);
   tab.setBackground(bg);tab.setTextColor(selected?colors.text:muted);
   RadioGroup.LayoutParams params=new RadioGroup.LayoutParams(0,dp(46),1);
   params.setMargins(dp(2),0,dp(2),0);group.addView(tab,params);
   if(selected)group.check(tab.getId());
  }
  group.setOnCheckedChangeListener((g,id)->{
   if(id<120||id>122||modes[id-120].equals(current))return;
   prefs().edit().putString("theme",modes[id-120]).apply();
   recreate();
  });
  box.addView(group,-1,-2);
  if(current.equals("system"))note("Acompanha o tema do Android.");
 }
 String caption(String id,int n){
  if(id.equals("accent_ms"))return n+" ms";
  if(id.equals("sensitivity"))return new String[]{"Baixa","Equilibrada","Alta"}[n];
  if(id.equals("height"))return Math.round(n*100f/52)+"%";
  return n+(id.equals("width")?"%":" dp");
 }
 Switch pulseSwitch(String title,String key){
  Switch toggle=new Switch(this);
  toggle.setText(title);toggle.setTextSize(16);toggle.setMinHeight(dp(48));
  toggle.setChecked(prefs().getBoolean(key,false));toggle.setHapticFeedbackEnabled(false);
  style(toggle);box.addView(toggle);return toggle;
 }
 SeekBar pulseBar(int max,int value){
  SeekBar bar=new SeekBar(this);
  bar.setProgressTintList(ColorStateList.valueOf(colors.text));
  bar.setThumbTintList(ColorStateList.valueOf(colors.text));
  bar.setMax(max);bar.setProgress(value);bar.setHapticFeedbackEnabled(false);
  box.addView(bar,-1,dp(48));return bar;
 }
 void touchSettings(){
  Switch vibration=new Switch(this);
  vibration.setText("Vibrar ao tocar");vibration.setTextSize(16);vibration.setMinHeight(dp(50));
  vibration.setChecked(prefs().getBoolean("buzz",true));
  style(vibration);box.addView(vibration);
  boolean supported=TouchPulse.supportsStrength(this);
  Switch manual=pulseSwitch("Personalizar intensidade",TouchSpeed.CUSTOM_STRENGTH);
  int initial=TouchSpeed.strength(true,prefs().getInt(TouchSpeed.STRENGTH,TouchSpeed.MEDIUM));
  TextView force=label(TouchSpeed.strengthLabel(initial),15,muted);
  SeekBar intensity=pulseBar(TouchSpeed.strengthMax(),initial);
  Switch custom=pulseSwitch("Personalizar duração",TouchSpeed.CUSTOM);
  int current=TouchSpeed.clamp(prefs().getInt(TouchSpeed.KEY,TouchSpeed.DEFAULT));
  TextView level=label("Velocidade tátil · "+TouchSpeed.label(current),15,muted);
  SeekBar slider=pulseBar(TouchSpeed.max(),current);
  TextView hint=label("",14,muted);
  hint.setPadding(0,dp(10),0,dp(12));
  box=root;
  Runnable update=()->{
   boolean on=vibration.isChecked();
   manual.setVisibility(on?View.VISIBLE:View.GONE);
   custom.setVisibility(manual.getVisibility());
   hint.setVisibility(manual.getVisibility());
   force.setVisibility(on&&manual.isChecked()?View.VISIBLE:View.GONE);
   intensity.setVisibility(force.getVisibility());
   level.setVisibility(on&&custom.isChecked()?View.VISIBLE:View.GONE);
   slider.setVisibility(level.getVisibility());
   int value=TouchSpeed.strength(manual.isChecked(),intensity.getProgress());
   int speed=TouchSpeed.mode(custom.isChecked(),slider.getProgress());
   force.setText(TouchSpeed.strengthLabel(intensity.getProgress()));
   intensity.setContentDescription("Intensidade · "+force.getText());
   level.setText("Velocidade tátil · "+TouchSpeed.label(slider.getProgress()));
   slider.setContentDescription(level.getText());
   if(!manual.isChecked()&&!custom.isChecked())hint.setText("Usando a vibração nativa do Android.");
   else if(manual.isChecked()&&!supported)
    hint.setText("Este aparelho não controla a força do motor. O Tylo ajusta a duração para simular a intensidade. Pulso final de "+TouchSpeed.pulseMillis(speed,value,false)+" ms.");
   else hint.setText(custom.isChecked()?"Deslize a velocidade para a direita para encurtar o pulso.":"Pulso de 22 ms. Ative Personalizar duração para mudar a velocidade.");
  };
  Runnable preview=()->{
   if(!vibration.isChecked())return;
   int speed=TouchSpeed.mode(custom.isChecked(),slider.getProgress());
   int value=TouchSpeed.strength(manual.isChecked(),intensity.getProgress());
   if(!new TouchPulse(this,speed,value).play(vibration))
    hint.setText("Confira a vibração de toque e do teclado nos ajustes do Android.");
  };
  TextView test=button("Testar vibração",false,preview);
  test.setVisibility(vibration.isChecked()?View.VISIBLE:View.GONE);
  SeekBar.OnSeekBarChangeListener change=new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){}
   public void onProgressChanged(SeekBar bar,int value,boolean user){
    if(!user)return;
    prefs().edit().putInt(bar==slider?TouchSpeed.KEY:TouchSpeed.STRENGTH,value).apply();
    update.run();preview.run();
   }
  };
  intensity.setOnSeekBarChangeListener(change);
  slider.setOnSeekBarChangeListener(change);
  manual.setOnCheckedChangeListener((button,on)->{
   prefs().edit().putBoolean(TouchSpeed.CUSTOM_STRENGTH,on).apply();update.run();preview.run();
  });
  custom.setOnCheckedChangeListener((button,on)->{
   prefs().edit().putBoolean(TouchSpeed.CUSTOM,on).apply();update.run();preview.run();
  });
  vibration.setOnCheckedChangeListener((button,on)->{
   prefs().edit().putBoolean("buzz",on).apply();test.setVisibility(on?View.VISIBLE:View.GONE);update.run();preview.run();
  });
  update.run();
 }
 void editor(boolean shortcuts){
  heading(shortcuts?"Atalhos de texto":"Dicionário pessoal");
  note(shortcuts?"Um atalho por linha. Digite o atalho e toque em espaço para expandir.":"Separe as palavras por vírgula. O teclado vai sugeri-las e preservar a grafia.");
  section(shortcuts?"Meus atalhos":"Minhas palavras");
  field(shortcuts?"shortcuts":"words",shortcuts?"/oi=Olá, tudo bem?":"Tylo, Lucas, Android");
  testField();
 }
 @SuppressWarnings("deprecation")
 public void onCreate(Bundle state){
  boolean night=(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
  theme=prefs().getString("theme","dark");colors=new Appearance(theme,night);
  setTheme(colors.light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar);
  super.onCreate(state);
  screen=getIntent().getStringExtra("screen");
  if(screen==null)screen="home";
  canvas=colors.light?Appearance.GLASS:colors.background;
  muted=colors.light?0xff606068:0xffb2b2ba;
  ScrollView page=new ScrollView(this);page.setId(115);page.setBackgroundColor(canvas);
  page.setVerticalScrollBarEnabled(false);page.setClipToPadding(false);
  root=column();box=root;root.setFocusableInTouchMode(true);
  page.addView(root);
  LinearLayout surface=column();surface.setBackgroundColor(canvas);
  surface.addView(page,new LinearLayout.LayoutParams(-1,0,1));setContentView(surface);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
  getWindow().setStatusBarColor(canvas);getWindow().setNavigationBarColor(canvas);
  if(colors.light)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  int side=Math.max(dp(18),(getResources().getDisplayMetrics().widthPixels-dp(560))/2);
  root.setPadding(side,dp(22),side,dp(24));
  if(android.os.Build.VERSION.SDK_INT>=30){
   surface.setOnApplyWindowInsetsListener((v,insets)->{
    android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(safe.left,safe.top,safe.right,safe.bottom);
    return insets;
   });
   getWindow().setDecorFitsSystemWindows(false);
   surface.requestApplyInsets();
  }
  switch(screen){
   case "system":heading("Ajustes do Tylo");systemSettings();break;
   case "look":look();break;
   case "voice":voice();break;
   case "touch":touch();break;
   case "precision":precision();break;
   case "typing":typing();break;
   case "privacy":privacy();break;
   case "words":case "shortcuts":editor(screen.equals("shortcuts"));break;
   default:home();
  }
  if(sample!=null&&getResources().getConfiguration().screenHeightDp>=600){
   // Keep the preview visible while allowing the controls below it to scroll.
   LinearLayout pinned=column();
   View bar=root.getChildAt(0);
   root.removeView(bar);root.removeView(sample);
   pinned.setPadding(side,dp(16),side,0);
   pinned.addView(bar);pinned.addView(sample);
   surface.addView(pinned,0,new LinearLayout.LayoutParams(-1,-2));
   root.setPadding(side,0,side,dp(24));
   surface.addOnLayoutChangeListener((v,l,t,r,b,a,c,d,e)->{
    boolean enough=b-t-v.getPaddingTop()-v.getPaddingBottom()>=dp(520);
    int visibility=enough?View.VISIBLE:View.GONE;
    if(sample.getVisibility()!=visibility)sample.setVisibility(visibility);
   });
  }
 }
 void refreshStatus(){
  boolean audio=checkSelfPermission("android.permission.RECORD_AUDIO")==0;
  if(mic!=null){
   mic.setEnabled(!audio);
   mic.setText(audio?"Microfone autorizado":"Permitir microfone");
  }
  if(status==null)return;
  boolean enabled=false,active=false;
  String current=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
  for(InputMethodInfo info:getSystemService(InputMethodManager.class).getEnabledInputMethodList()){
   if(info.getPackageName().equals(getPackageName())){enabled=true;active=info.getId().equals(current);break;}
  }
  activation.setVisibility(enabled?View.GONE:View.VISIBLE);
  status.setText(active?"Em uso":enabled?"Ativado":"Desativado");
  lookSummary.setText(theme.equals("system")?"Sistema":colors.light?"Claro":"Escuro");
  voiceSummary.setText(audio?"Permitido":"Configurar");
  buzzSummary.setText(!prefs().getBoolean("buzz",true)?"Sem vibração":
    prefs().getBoolean(TouchSpeed.CUSTOM_STRENGTH,false)?TouchSpeed.strengthLabel(prefs().getInt(TouchSpeed.STRENGTH,TouchSpeed.MEDIUM)):
    prefs().getBoolean(TouchSpeed.CUSTOM,false)?"Manual":"Sistema");
 }
 public void onResume(){
  super.onResume();
  if(!prefs().getString("theme","dark").equals(theme)){recreate();return;}
  refreshStatus();
 }
 public void onWindowFocusChanged(boolean focus){
  super.onWindowFocusChanged(focus);
  if(focus)refreshStatus();
 }
}
