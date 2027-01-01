package br.dita;

import android.graphics.drawable.*;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.List;

/** The two libraries share one search field, one content area and a fixed bottom bar. */
final class MediaView {
 private final Keyboard ime;
 private final Appearance colors;
 private final boolean emoji;
 private final int topHeight,footHeight,contentHeight;
 private static final int DIP=TypedValue.COMPLEX_UNIT_DIP;

 MediaView(Keyboard owner){
  ime=owner;colors=ime.colors;emoji=ime.panel==1;
  topHeight=dp(Math.min(46,ime.rowHeight));
  footHeight=dp(Math.min(48,ime.rowHeight));
  contentHeight=5*dp(ime.rowHeight)-topHeight-footHeight;
 }
 int dp(int n){return ime.dp(n);}
 LinearLayout line(int height){
  LinearLayout row=new LinearLayout(ime);
  row.setGravity(Gravity.CENTER);
  ime.box.addView(row,-1,height);
  return row;
 }
 Drawable glyph(int res,int size,int color){
  Drawable d=ime.getDrawable(res).mutate();
  d.setBounds(0,0,dp(size),dp(size));d.setTint(color);return d;
 }
 Drawable press(int fill,int radius){
  return new RippleDrawable(android.content.res.ColorStateList.valueOf(colors.light?0x18000000:0x30ffffff),
    ime.rounded(fill,radius),ime.rounded(0xffffffff,radius));
 }
 void tap(View v,Runnable action){
  v.setOnClickListener(btn->{
   if(ime.pulse!=null)ime.pulse.play(btn);
   action.run();
  });
 }
 TextView text(String title,int size,int color){
  TextView t=new TextView(ime);
  t.setGravity(Gravity.CENTER);t.setText(title);t.setTextColor(color);
  t.setIncludeFontPadding(false);t.setSingleLine();t.setTextSize(DIP,size);if(size<=18)TyloStyle.type(t,size);
  t.setEllipsize(android.text.TextUtils.TruncateAt.END);
  return t;
 }
 TextView action(LinearLayout row,String title,int size,float weight,Runnable click){
  TextView t=text(title,size,colors.text);
  t.setAutoSizeTextTypeUniformWithConfiguration(10,size,1,DIP);
  t.setBackground(press(0,18));tap(t,click);
  row.addView(t,new LinearLayout.LayoutParams(0,-1,weight));return t;
 }
 void header(){
  LinearLayout bar=line(topHeight);bar.setPadding(dp(6),0,dp(4),0);
  LinearLayout search=new LinearLayout(ime);search.setGravity(Gravity.CENTER_VERTICAL);
  search.setBackground(ime.rounded(colors.normal,24));
  bar.addView(search,new LinearLayout.LayoutParams(0,topHeight-dp(8),1));
  boolean filtered=!ime.stickerQuery.isEmpty();
  String hint=emoji?"Buscar emojis":"Buscar figurinhas";
  TextView input=text(filtered?ime.stickerQuery:hint,15,filtered?colors.text:colors.muted);
  input.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
  input.setCompoundDrawables(glyph(R.drawable.search,17,colors.muted),null,null,null);
  input.setCompoundDrawablePadding(dp(7));input.setPadding(dp(12),0,dp(4),0);
  input.setContentDescription(filtered?hint+", "+ime.stickerQuery:hint);
  tap(input,()->{ime.searching=true;ime.render();});
  search.addView(input,new LinearLayout.LayoutParams(0,-1,1));
  if(filtered){
   TextView clear=text("×",22,colors.muted);clear.setContentDescription("Limpar busca");
   tap(clear,()->{ime.stickerQuery="";ime.render();});search.addView(clear,dp(40),-1);
  }
  if(!emoji){
   TextView manage=text("Gerenciar",14,colors.text);
   manage.setContentDescription("Gerenciar figurinhas");tap(manage,()->ime.manageStickers(false));
   bar.addView(manage,dp(84),-1);
  }
 }
 void tab(LinearLayout group,int id,String title,int resource){
  boolean active=ime.panel==id;
  int ink=active?colors.text:colors.muted;
  TextView t=action(group,title,13,1,()->{if(!active)ime.openMedia(id);});
  t.setSelected(active);t.setTextColor(ink);t.setTypeface(TyloStyle.MEDIUM);
  t.setBackground(press(active?(colors.light?0xffffffff:0xff404044):0,20));
  t.setContentDescription(title);
  t.addOnLayoutChangeListener((v,l,top,r,b,ol,ot,or,ob)->{
   if(r-l==or-ol)return;
   boolean wide=r-l>=dp(92);
   t.setCompoundDrawables(wide?glyph(resource,18,ink):null,null,null,null);
   t.setCompoundDrawablePadding(wide?dp(5):0);
   int gap=wide?Math.max(dp(3),(r-l-dp(23)-(int)t.getPaint().measureText(title))/2):dp(2);
   t.setPadding(gap,0,wide?dp(3):gap,0);
  });
 }
 void footer(){
  LinearLayout row=line(footHeight);
  TextView abc=action(row,"ABC",16,1.5f,ime::closeMedia);
  abc.setContentDescription("Voltar às letras");
  LinearLayout group=new LinearLayout(ime);
  group.setBackground(ime.rounded(colors.light?0xffd2d3d8:colors.normal,24));
  group.setPadding(dp(3),dp(3),dp(3),dp(3));
  row.addView(group,new LinearLayout.LayoutParams(0,footHeight-dp(6),6));
  tab(group,1,"Emojis",R.drawable.smile);
  tab(group,4,"Figurinhas",R.drawable.sticker);
  ImageButton end=new ImageButton(ime,null,0);
  end.setImageResource(emoji?R.drawable.erase:R.drawable.add);
  end.setColorFilter(colors.text);end.setBackground(press(0,20));
  end.setContentDescription(emoji?"Apagar":"Criar figurinha");
  tap(end,()->{if(emoji)ime.erase();else ime.manageStickers(true);});
  row.addView(end,new LinearLayout.LayoutParams(0,-1,1.5f));
 }
 GridView grid(int height,int width){
  GridView grid=new GridView(ime);
  grid.setNumColumns(GridView.AUTO_FIT);
  grid.setColumnWidth(dp(width));grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
  grid.setVerticalScrollBarEnabled(false);grid.setSelector(press(0,16));
  grid.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
  ime.box.addView(grid,-1,height);return grid;
 }
 void empty(int height,String title,String subtitle,String cta,Runnable click){
  LinearLayout body=line(height);body.setOrientation(LinearLayout.VERTICAL);
  if(height>=dp(146)){
   ImageView image=new ImageView(ime);
   image.setImageResource(ime.stickerQuery.isEmpty()?R.drawable.sticker:R.drawable.search);
   image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setColorFilter(colors.muted);
   body.addView(image,dp(32),dp(32));
  }
  TextView heading=text(title,16,colors.text);heading.setTypeface(TyloStyle.MEDIUM);
  heading.setAutoSizeTextTypeUniformWithConfiguration(12,16,1,DIP);
  body.addView(heading,-1,dp(26));
  if(height>=dp(103))body.addView(text(subtitle,13,colors.muted),-1,dp(19));
  TextView button=text(cta,14,colors.onAccent);
  button.setBackground(press(colors.accent,22));button.setPadding(dp(18),0,dp(18),0);
  tap(button,click);
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-2,dp(36));
  params.topMargin=height>=dp(103)?dp(9):0;body.addView(button,params);
 }
 void noMatch(int height){
  empty(height,"Nenhum resultado","Tente outro nome ou termo.","Limpar busca",()->ime.openMedia(ime.panel));
 }
 void emojis(){
  List<EmojiCatalog.Item> items=EmojiCatalog.find(ime.stickerQuery);
  if(items.isEmpty()){noMatch(contentHeight);return;}
  int size=Appearance.cell(contentHeight,dp(40));
  GridView grid=grid(contentHeight,42);
  grid.setAdapter(new BaseAdapter(){
   public int getCount(){return items.size();}
   public EmojiCatalog.Item getItem(int i){return items.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View recycled,ViewGroup parent){
    TextView t=recycled==null?text("",27,colors.text):(TextView)recycled;
    t.setLayoutParams(new AbsListView.LayoutParams(-1,size));
    t.setText(getItem(i).symbol);t.setContentDescription(getItem(i).description);
    return t;
   }
  });
  grid.setOnItemClickListener((parent,v,index,id)->{
   if(ime.panel!=1||ime.secret)return;
   if(ime.pulse!=null)ime.pulse.play(v);
   ime.insert(items.get(index).symbol);
  });
 }
 void filter(LinearLayout row,String title,int id){
  boolean active=ime.stickerFilter==id;
  TextView t=action(row,title,14,1,()->{ime.stickerFilter=id;ime.render();});
  t.setSelected(active);
  t.setTextColor(active?colors.text:colors.muted);
  if(active){
   t.setTypeface(TyloStyle.MEDIUM);
   GradientDrawable mark=ime.rounded(colors.text,2);
   mark.setBounds(0,0,dp(22),dp(2));
   t.setCompoundDrawables(null,null,null,mark);t.setCompoundDrawablePadding(dp(3));
   t.setPadding(0,dp(5),0,0);
  }
 }
 void stickers(){
  if(ime.stickers==null)ime.stickers=new Stickers(ime);
  Stickers store=ime.stickers;
  if(store.list("all").isEmpty()){
   empty(contentHeight,"Sua primeira figurinha","Escolha uma imagem da galeria.","Criar figurinha",()->ime.manageStickers(true));
   return;
  }
  int strip=Math.min(dp(36),contentHeight/3);
  LinearLayout filters=line(strip);
  filter(filters,"Todas",0);filter(filters,"Recentes",2);filter(filters,"Favoritas",1);
  int height=contentHeight-strip;
  List<String> ids=store.filter(ime.stickerFilter,ime.stickerQuery);
  if(ids.isEmpty()){
   if(!ime.stickerQuery.isEmpty())noMatch(height);
   else empty(height,ime.stickerFilter==1?"Sem favoritas":"Sem recentes",
     ime.stickerFilter==1?"Segure uma figurinha para favoritar.":"As figurinhas usadas aparecem aqui.",
     "Ver todas",()->ime.openMedia(4));
   return;
  }
  GridView grid=grid(height,72);
  int size=Appearance.cell(height,dp(64));
  grid.setAdapter(new BaseAdapter(){
   public int getCount(){return ids.size();}
   public String getItem(int i){return ids.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View recycled,ViewGroup parent){
    ImageView tile=recycled==null?new ImageView(ime):(ImageView)recycled;
    tile.setLayoutParams(new AbsListView.LayoutParams(-1,size));
    tile.setPadding(dp(4),dp(4),dp(4),dp(4));
    store.thumb(tile,getItem(i));return tile;
   }
  });
  grid.setOnItemClickListener((p,v,index,n)->ime.sendSticker(ids.get(index)));
  grid.setOnItemLongClickListener((p,v,index,n)->{
   String id=ids.get(index);store.toggle(id);
   ime.message(store.star(id)?"Adicionada às favoritas":"Removida das favoritas");
   if(ime.stickerFilter==1)ime.render();return true;
  });
 }
 void show(){
  header();
  if(emoji)emojis();else stickers();
  footer();
 }
}
