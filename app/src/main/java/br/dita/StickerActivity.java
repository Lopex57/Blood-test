package br.dita;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class StickerActivity extends Activity {
 Stickers store;
 Appearance colors;
 int canvas,muted,tab;
 LinearLayout grid,filters;
 EditText search;
 TextView publish,choose,summary;
 boolean selecting;
 final ArrayList<String> selected=new ArrayList<>();
 boolean alive(){return !isFinishing()&&!isDestroyed();}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void notice(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 GradientDrawable shape(int fill,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));return d;
 }
 Drawable ripple(int fill,int radius){
  return new RippleDrawable(ColorStateList.valueOf(0x25888888),shape(fill,radius),shape(0xffffffff,radius));
 }
 LinearLayout layout(boolean vertical){
  LinearLayout v=new LinearLayout(this);v.setOrientation(vertical?1:0);
  if(!vertical)v.setGravity(Gravity.CENTER_VERTICAL);
  return v;
 }
 LinearLayout.LayoutParams flex(){return new LinearLayout.LayoutParams(0,-2,1);}
 void add(LinearLayout parent,View child,int gap){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(gap);parent.addView(child,p);
 }
 TextView text(String value,int size,int ink){
  TextView v=new TextView(this);v.setText(value);v.setTextSize(size);TyloStyle.type(v,size);v.setTextColor(ink);
  v.setIncludeFontPadding(false);return v;
 }
 TextView action(String value,boolean primary,Runnable task){
  TextView v=text(value,16,primary?colors.onAccent:colors.text);
  v.setGravity(17);v.setMinHeight(dp(48));v.setPadding(dp(8),dp(8),dp(8),dp(8));
  v.setBackground(ripple(primary?colors.accent:colors.normal,16));
  v.setOnClickListener(x->task.run());return v;
 }
 ImageView icon(int res,String name,Runnable task){
  ImageView v=new ImageView(this);v.setImageResource(res);v.setColorFilter(colors.text);
  if(task!=null){
   v.setContentDescription(name);v.setPadding(dp(11),dp(11),dp(11),dp(11));
   v.setBackground(ripple(colors.normal,16));v.setOnClickListener(x->task.run());
  }
  return v;
 }
 EditText field(String hint,String content){
  EditText v=new EditText(this);v.setSingleLine();v.setHint(hint);v.setTextColor(colors.text);
  v.setTextSize(16);v.setHintTextColor(muted);v.setMinHeight(dp(48));
  v.setBackground(shape(colors.normal,15));v.setPadding(dp(14),dp(8),dp(14),dp(8));
  v.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});v.setText(content);
  v.setSelection(v.length());return v;
 }
 interface Choice {void pick(int index);}
 LinearLayout segments(String[] names,int initial,Choice change){
  LinearLayout track=layout(false);track.setBackground(shape(colors.light?0xffe4e4ea:0xff242427,15));
  track.setPadding(dp(3),dp(3),dp(3),dp(3));
  for(int i=0;i<names.length;i++){
   final int index=i;
   TextView item=text(names[i],14,colors.text);item.setGravity(17);item.setMinHeight(dp(42));
   item.setOnClickListener(v->{highlight(track,index);change.pick(index);});
   track.addView(item,flex());
  }
  highlight(track,initial);return track;
 }
 void highlight(LinearLayout track,int index){
  for(int i=0;i<track.getChildCount();i++){
   TextView v=(TextView)track.getChildAt(i);boolean active=i==index;
   v.setSelected(active);v.setTextColor(active?colors.text:muted);
   v.setBackground(ripple(active?(colors.light?0xffffffff:0xff414145):0,12));
  }
 }
 void bars(Window w,View root){
  w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
  w.setStatusBarColor(canvas);w.setNavigationBarColor(canvas);
  if(colors.light)w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  if(android.os.Build.VERSION.SDK_INT>=30){
   w.setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,insets)->{
    android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(safe.left,safe.top,safe.right,safe.bottom);return insets;
   });
   root.requestApplyInsets();
  }
 }
 protected void onCreate(Bundle state){
  colors=new Appearance(getSharedPreferences("dita",0).getString("theme","dark"),(getResources().getConfiguration().uiMode&48)==32);
  setTheme(colors.light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar);
  super.onCreate(state);store=new Stickers(this);
  canvas=colors.light?Appearance.GLASS:colors.background;muted=colors.light?0xff606068:0xffb2b2ba;
  LinearLayout root=layout(true);root.setBackgroundColor(canvas);
  ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  int side=Math.max(dp(18),(getResources().getDisplayMetrics().widthPixels-dp(560))/2);
  LinearLayout box=layout(true);box.setFocusableInTouchMode(true);scroll.addView(box);
  box.setPadding(side,dp(18),side,dp(20));
  LinearLayout bar=layout(false);add(box,bar,0);
  bar.addView(icon(R.drawable.back,"Voltar",this::finish),dp(46),dp(46));
  TextView title=text("Minhas figurinhas",25,colors.text);title.setTypeface(TyloStyle.TITLE);
  title.setLetterSpacing(-.03f);title.setPadding(dp(12),0,dp(4),0);bar.addView(title,flex());
  bar.addView(icon(R.drawable.add,"Criar da galeria",this::pick),dp(46),dp(46));
  search=field("Buscar figurinhas","");
  Drawable glass=getDrawable(R.drawable.search).mutate();glass.setTint(muted);
  search.setCompoundDrawablesRelativeWithIntrinsicBounds(glass,null,null,null);search.setCompoundDrawablePadding(dp(9));
  add(box,search,18);
  filters=segments(new String[]{"Todas","Favoritas","Pacotes"},0,this::showTab);add(box,filters,12);
  choose=action("Selecionar",false,()->{selecting=!selecting;selected.clear();refresh();});
  choose.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);choose.setBackground(ripple(0,14));LinearLayout tools=layout(false);add(box,tools,4);
  summary=text("",14,muted);summary.setPadding(dp(6),0,0,0);tools.addView(summary,flex());tools.addView(choose);
  grid=layout(true);add(box,grid,4);
  LinearLayout footer=layout(true);footer.setPadding(side,dp(6),side,dp(12));root.addView(footer,-1,-2);
  publish=action("",true,this::createPack);add(footer,publish,0);
  setContentView(root);bars(getWindow(),root);
  search.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable e){refresh();}
  });
  if(state!=null){
   selecting=state.getBoolean("selecting");
   ArrayList<String> saved=state.getStringArrayList("selected");
   if(saved!=null){selected.addAll(saved);selected.retainAll(store.list("all"));}
   showTab(state.getInt("tab"));search.setText(state.getString("query",""));
  }else refresh();
  if(state==null&&getIntent().getBooleanExtra("pick",false))pick();
 }
 protected void onSaveInstanceState(Bundle out){
  out.putInt("tab",tab);out.putString("query",search.getText().toString());
  out.putBoolean("selecting",selecting);out.putStringArrayList("selected",new ArrayList<>(selected));
  super.onSaveInstanceState(out);
 }
 void showTab(int value){
  tab=value;highlight(filters,tab);search.setHint(tab==2?"Buscar pacotes":"Buscar figurinhas");
  search.setText("");
 }
 void refresh(){
  grid.removeAllViews();
  String query=search.getText().toString().trim();
  int n=selected.size();
  publish.setVisibility(selecting?View.VISIBLE:View.GONE);
  publish.setEnabled(StickerRules.packSize(n));
  publish.setText(n<3?"Selecione de 3 a 30 · "+n+"/30":"Adicionar ao WhatsApp · "+n+"/30");
  publish.setAlpha(n<3?.55f:1f);
  choose.setText(selecting?"Cancelar seleção":"Selecionar");
  choose.setVisibility(selecting||(tab!=2&&!store.list("all").isEmpty())?View.VISIBLE:View.GONE);
  summary.setText("");
  if(tab==2){
   for(String id:store.list("packs"))if(StickerRules.matches(store.title(id),query))packRow(id);
   int count=grid.getChildCount();
   if(count==0)empty(query);else summary.setText(count==1?"1 pacote":count+" pacotes");
   return;
  }
  List<String> ids=store.filter(tab,query);
  if(ids.isEmpty()){empty(query);return;}
  summary.setText(ids.size()==1?"1 figurinha":ids.size()+" figurinhas");
  int columns=Math.max(2,Math.min(5,(getResources().getConfiguration().screenWidthDp-36)/100));
  int count=0;LinearLayout row=null;
  for(String id:ids){
   if(count++%columns==0){row=layout(false);row.setWeightSum(columns);add(grid,row,0);}
   LinearLayout tile=layout(true);
   LinearLayout.LayoutParams p=flex();p.setMargins(dp(4),dp(4),dp(4),dp(4));row.addView(tile,p);
   boolean checked=selected.contains(id);
   tile.setBackground(ripple(checked?colors.accent:colors.normal,18));tile.setSelected(checked);
   tile.setPadding(dp(6),dp(8),dp(6),dp(10));
   ImageView image=new ImageView(this);tile.addView(image,-1,dp(86));store.thumb(image,id);
   image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   TextView name=text((checked?"✓ ":store.star(id)?"★ ":"")+store.name(id),13,checked?colors.onAccent:colors.text);
   name.setGravity(17);name.setSingleLine();name.setEllipsize(TextUtils.TruncateAt.END);add(tile,name,5);
   tile.setOnClickListener(v->{if(selecting)toggle(id);else edit(id);});
   tile.setOnLongClickListener(v->{edit(id);return true;});
  }
  while(count%columns!=0){
   View spacer=new View(this);LinearLayout.LayoutParams gap=flex();
   gap.setMargins(dp(4),0,dp(4),0);row.addView(spacer,gap);count++;
  }
 }
 void toggle(String id){
  if(!selected.remove(id)){if(selected.size()==30){notice("Máximo de 30 por pacote");return;}selected.add(id);}
  refresh();
 }
 void empty(String query){
  LinearLayout card=layout(true);card.setGravity(17);card.setPadding(dp(18),dp(28),dp(18),dp(26));
  card.setBackground(shape(colors.normal,22));add(grid,card,14);
  card.addView(icon(query.isEmpty()?R.drawable.sticker:R.drawable.search,null,null),dp(40),dp(40));
  String[] titles={"Sua coleção começa aqui","Sem favoritas","Nenhum pacote"};
  String[] hints={"Escolha até 30 imagens da galeria.","Abra uma figurinha e toque em Favoritar e salve.","Selecione de 3 a 30 figurinhas para criar um pacote do WhatsApp."};
  TextView title=text(query.isEmpty()?titles[tab]:"Nenhum resultado",19,colors.text);title.setGravity(17);add(card,title,15);
  TextView hint=text(query.isEmpty()?hints[tab]:"Tente outro nome.",15,muted);hint.setGravity(17);add(card,hint,8);
  if(!query.isEmpty())add(card,action("Limpar busca",true,()->search.setText("")),20);
  else if(tab==0)add(card,action("Criar da galeria",true,this::pick),20);
  else add(card,action(tab==1?"Ver todas":"Escolher figurinhas",true,()->{if(tab==2)selecting=true;showTab(0);}),20);
 }
 // Use a scrollable panel so fields and actions remain reachable with the IME open.
 class Panel {
  final Dialog dialog=new Dialog(StickerActivity.this);
  final LinearLayout body=layout(true);
  final ScrollView scroll=new ScrollView(StickerActivity.this);
  Panel(String title){
   dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
   dialog.setTitle(title);
   scroll.setVerticalScrollBarEnabled(false);scroll.setBackground(shape(colors.light?canvas:0xff101012,26));
   body.setFocusableInTouchMode(true);body.setPadding(dp(18),dp(12),dp(18),dp(20));scroll.addView(body);
   LinearLayout bar=layout(false);add(body,bar,0);
   TextView heading=text(title,21,colors.text);heading.setTypeface(TyloStyle.TITLE);
   bar.addView(heading,flex());
   TextView close=action("Cancelar",false,dialog::dismiss);close.setBackground(ripple(0,12));close.setTextColor(muted);
   bar.addView(close);
  }
  void note(String message){add(body,text(message,14,muted),12);}
  void picture(ImageView image){image.setBackground(shape(colors.normal,19));image.setPadding(dp(8),dp(8),dp(8),dp(8));body.addView(image,-1,dp(166));}
  void button(String title,boolean primary,boolean destructive,Runnable task){
   TextView v=action(title,primary,()->{dialog.dismiss();task.run();});
   if(destructive)v.setTextColor(colors.light?0xffbc2525:0xffff7474);
   add(body,v,10);
  }
  void show(){
   Window w=dialog.getWindow();
   w.setBackgroundDrawable(new ColorDrawable(0));w.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
   w.setDimAmount(.42f);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
   dialog.setContentView(scroll);dialog.setCanceledOnTouchOutside(true);
   dialog.show();w.setLayout(Math.min(dp(580),getResources().getDisplayMetrics().widthPixels),-2);
  }
 }
 void confirm(String message,Runnable remove){
  Panel p=new Panel("Excluir do Tylo?");p.note(message);p.button("Excluir",false,true,remove);p.show();
 }
 interface ApplyCrop {void apply(StickerCrop value);}
 void cropPanel(Bitmap source,int mode,StickerCrop initial,boolean copy,ApplyCrop apply){
  Panel p=new Panel("Cortar e redimensionar");
  StickerCrop crop=new StickerCrop(initial);
  View result=new View(this){
   protected void onDraw(android.graphics.Canvas c){
    float scale=Math.min(getWidth(),getHeight())/512f;
    c.save();c.translate((getWidth()-512*scale)/2,(getHeight()-512*scale)/2);
    c.scale(scale,scale);Stickers.render(c,source,mode,crop);c.restore();
   }
  };
  result.setBackground(shape(colors.light?0xffdadbe0:0xff36363a,14));
  result.setContentDescription("Prévia da figurinha");
  CropView area=new CropView(this,source,crop,result::invalidate);
  area.setBackground(shape(0xff242426,18));
  p.body.addView(area,-1,dp(244));
  p.note("Arraste os cantos para cortar, mova a seleção ou use dois dedos para ajustar o zoom.");
  LinearLayout tools=layout(false);add(p.body,tools,12);
  tools.addView(result,dp(104),dp(104));
  LinearLayout controls=layout(true);controls.setPadding(dp(12),0,0,0);tools.addView(controls,flex());
  TextView size=text("Tamanho · "+crop.size+"%",15,colors.text);add(controls,size,0);
  SeekBar bar=new SeekBar(this);bar.setMax(80);bar.setProgress(crop.size-20);
  bar.setProgressTintList(ColorStateList.valueOf(colors.text));
  bar.setThumbTintList(ColorStateList.valueOf(colors.text));
  bar.setContentDescription("Tamanho da figurinha em porcentagem");
  controls.addView(bar,-1,dp(48));
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){}
   public void onProgressChanged(SeekBar b,int value,boolean user){
    crop.size=value+20;size.setText("Tamanho · "+crop.size+"%");result.invalidate();
   }
  });
  add(controls,action("Restaurar",false,()->{
   crop.left=crop.top=0;crop.right=crop.bottom=1;bar.setProgress(80);area.update();
  }),0);
  if(copy)p.note("A original e os pacotes ficam como estão. A cópia usa o nome informado.");
  p.button(copy?"Salvar cópia":"Aplicar",true,false,()->apply.apply(crop));
  p.show();
 }
 void edit(String id){
  Panel p=new Panel("Editar figurinha");
  ImageView image=new ImageView(this);p.picture(image);
  EditText input=field("Nome da figurinha",store.name(id));
  TextView resize=action("Cortar e redimensionar",false,()->{});
  resize.setEnabled(false);resize.setAlpha(.5f);add(p.body,resize,10);add(p.body,input,12);
  Stickers.worker.execute(()->{
   Bitmap bitmap=android.graphics.BitmapFactory.decodeFile(new java.io.File(store.dir,id+".webp").getPath());
   runOnUiThread(()->{
    if(!p.dialog.isShowing())return;
    if(bitmap==null){notice("Não consegui abrir a figurinha.");return;}
    image.setImageBitmap(bitmap);resize.setEnabled(true);resize.setAlpha(1);
    // Remove the transparent safety margin before applying it again on export.
    Bitmap source=bitmap.getWidth()==512&&bitmap.getHeight()==512?Bitmap.createBitmap(bitmap,16,16,480,480):bitmap;
    resize.setOnClickListener(v->cropPanel(source,0,new StickerCrop(),true,crop->{
     String name=input.getText().toString().trim();
     p.dialog.dismiss();
     Stickers.worker.execute(()->{
      try{
       store.save(Stickers.draw(source,0,crop),name.isEmpty()?store.name(id):name);
       runOnUiThread(()->{if(alive()){showTab(0);notice("Cópia salva em Todas.");}});
      }catch(java.io.IOException e){runOnUiThread(()->{if(alive())notice("Não foi possível salvar a cópia.");});}
     });
    }));
   });
  });
  boolean[] starred={store.star(id)};
  TextView favorite=action("",false,()->{});
  String[] options={"☆  Favoritar","★  Remover das favoritas"};
  favorite.setText(options[store.star(id)?1:0]);
  favorite.setOnClickListener(v->{starred[0]=!starred[0];favorite.setText(options[starred[0]?1:0]);});
  add(p.body,favorite,10);
  p.button("Salvar",true,false,()->{
   String name=input.getText().toString().trim();
   if(starred[0]!=store.star(id))store.toggle(id);
   if(!name.isEmpty())store.data.edit().putString("label."+id,name).apply();refresh();
  });
  p.button("Excluir figurinha",false,true,()->confirm("A figurinha será removida da sua coleção.",()->{
   if(!store.remove(id))notice("Remova primeiro o pacote que usa esta figurinha.");
   else{selected.remove(id);refresh();}
  }));
  p.show();
 }
 void pick(){
  Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
   .setType("image/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
  try{startActivityForResult(i,7);}catch(ActivityNotFoundException ex){notice("Não há seletor de imagens disponível.");}
 }
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code==8){
   if(result==RESULT_OK)notice("Pacote adicionado ao WhatsApp.");
   else notice("Inclusão não confirmada. Confira a aba Pacotes para tentar de novo ou excluir.");
   return;
  }
  if(code!=7||result!=RESULT_OK||data==null)return;
  ArrayList<Uri> sources=new ArrayList<>();
  if(data.getClipData()!=null){
   ClipData clips=data.getClipData();
   if(clips.getItemCount()>30){notice("Escolha até 30 imagens por vez.");return;}
   for(int i=0;i<clips.getItemCount();i++)sources.add(clips.getItemAt(i).getUri());
  }else if(data.getData()!=null)sources.add(data.getData());
  if(sources.isEmpty()||sources.size()>30){notice("Escolha até 30 imagens por vez.");return;}
  Stickers.worker.execute(()->{
   try{
    Bitmap first=Stickers.read(getContentResolver(),sources.get(0));
    runOnUiThread(()->{if(alive())preview(sources,first);});
   }catch(Exception e){runOnUiThread(()->notice("Não consegui ler a imagem."));}
  });
 }
 void preview(List<Uri> sources,Bitmap first){
  Panel p=new Panel(sources.size()==1?"Criar figurinha":"Criar "+sources.size()+" figurinhas");
  ImageView sample=new ImageView(this);p.picture(sample);StickerCrop[] crop={new StickerCrop()};
  sample.setImageBitmap(Stickers.draw(first,0,crop[0]));
  int[] mode={0};
  add(p.body,segments(new String[]{"Inteira","Quadrada","Circular"},0,i->{
   mode[0]=i;sample.setImageBitmap(Stickers.draw(first,i,crop[0]));
  }),14);
  add(p.body,action("Cortar e redimensionar",false,()->cropPanel(first,mode[0],crop[0],false,value->{
   crop[0]=value;sample.setImageBitmap(Stickers.draw(first,mode[0],value));
  })),10);
  EditText label=field("Nome para busca","");add(p.body,label,12);
  p.note((sources.size()>1?"O corte, o tamanho e o formato serão aplicados a todas as imagens. ":"")+"Animações serão salvas como imagens estáticas.");
  p.button("Salvar",true,false,()->{
   String name=label.getText().toString().trim();
   importImages(sources,first,mode[0],crop[0],name.isEmpty()?"Figurinha":name);
  });
  p.show();
 }
 void importImages(List<Uri> sources,Bitmap first,int mode,StickerCrop crop,String name){
  notice("Preparando figurinhas…");
  Stickers.worker.execute(()->{
   int ok=0;
   for(int i=0;i<sources.size();i++){
    try{
     Bitmap src=i==0?first:Stickers.read(getContentResolver(),sources.get(i));
     store.save(Stickers.draw(src,mode,crop),name+(sources.size()==1?"":" "+(i+1)));ok++;
    }catch(Exception ignored){}
   }
   String message=ok+" de "+sources.size()+" salvas no Tylo";
   runOnUiThread(()->{if(alive()){notice(message);showTab(0);}});
  });
 }
 void createPack(){
  if(!StickerRules.packSize(selected.size()))return;
  Panel p=new Panel("Novo pacote");
  strip(p.body,selected);
  EditText input=field("Nome do pacote","Tylo "+(store.list("packs").size()+1));add(p.body,input,12);
  p.note("O WhatsApp terá acesso às "+selected.size()+" figurinhas selecionadas. Confirme a inclusão no WhatsApp.");
  p.button("Continuar",true,false,()->{
   String name=input.getText().toString().trim();
   String pack=store.publish(name.isEmpty()?"Tylo":name,selected);
   if(pack==null){notice("Confira a seleção e o limite de 10 pacotes.");return;}
   selected.clear();selecting=false;showTab(2);sendPack(pack);
  });
  p.show();
 }
 void strip(LinearLayout parent,List<String> ids){
  HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
  LinearLayout row=layout(false);scroll.addView(row);add(parent,scroll,8);
  for(String id:ids){
   ImageView image=new ImageView(this);store.thumb(image,id);row.addView(image,dp(80),dp(80));
  }
 }
 void packRow(String id){
  List<String> ids=store.members(id);
  LinearLayout row=layout(false);row.setBackground(ripple(colors.normal,18));
  row.setPadding(dp(12),dp(10),dp(12),dp(10));add(grid,row,10);
  ImageView cover=new ImageView(this);row.addView(cover,dp(56),dp(56));
  if(!ids.isEmpty())store.thumb(cover,ids.get(0));
  LinearLayout info=layout(true);info.setPadding(dp(12),0,dp(6),0);row.addView(info,flex());
  add(info,text(store.title(id),16,colors.text),0);add(info,text(ids.size()+" figurinhas",14,muted),4);
  row.addView(icon(R.drawable.next,null,null),dp(18),dp(18));
  row.setOnClickListener(v->{
   Panel p=new Panel(store.title(id));strip(p.body,ids);
   p.button("Adicionar ao WhatsApp",true,false,()->sendPack(id));
   p.button("Excluir pacote",false,true,()->confirm("As figurinhas ficam na coleção. Gerencie as cópias já adicionadas também no WhatsApp.",()->{
    store.unpublish(id);refresh();
   }));
   p.show();
  });
 }
 void sendPack(String id){
  Intent intent=new Intent("com.whatsapp.intent.action.ENABLE_STICKER_PACK")
   .putExtra("sticker_pack_id",id).putExtra("sticker_pack_authority",Stickers.WA)
   .putExtra("sticker_pack_name",store.title(id));
  for(String app:new String[]{"com.whatsapp","com.whatsapp.w4b"}){
   try{startActivityForResult(intent.setPackage(app),8);return;}
   catch(ActivityNotFoundException|SecurityException ignored){}
  }
  notice("WhatsApp compatível não encontrado. O pacote ficou salvo no Tylo.");
 }
}
