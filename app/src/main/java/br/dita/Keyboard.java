package br.dita;
import android.inputmethodservice.InputMethodService;
import android.content.Intent;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.*;
import java.util.ArrayList;
import static android.text.InputType.*;

public class Keyboard extends InputMethodService {
 LinearLayout box;
 Appearance colors;
 int rowHeight,keyboardWidth;
 void applyAppearance(){
  android.content.res.Configuration config=getResources().getConfiguration();
  boolean night=(config.uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
  colors=new Appearance(prefs().getString("theme","dark"),night);
  rowHeight=Appearance.row(prefs().getInt("height",52),config.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE);
  keyboardWidth=prefs().getInt("width",100);
  box.setBackgroundColor(colors.background);
  resize(box.getWidth());
 }
 int navigationBottom;
 @SuppressWarnings("deprecation")
 void syncNavigation(View v,WindowInsets insets){
  if(v!=box||insets==null)return;
  int bottom;
  if(android.os.Build.VERSION.SDK_INT>=30){
   bottom=insets.getInsets(WindowInsets.Type.navigationBars()|
     WindowInsets.Type.captionBar()|WindowInsets.Type.mandatorySystemGestures()).bottom;
  }else bottom=insets.getSystemWindowInsetBottom();
  if(android.os.Build.VERSION.SDK_INT>=30&&v.isLaidOut()){
   WindowInsets root=v.getRootWindowInsets();
   if(root!=null){
    int system=root.getInsets(WindowInsets.Type.navigationBars()|
      WindowInsets.Type.captionBar()|WindowInsets.Type.mandatorySystemGestures()).bottom;
    int[] location=new int[2];
    v.getLocationInWindow(location);
    int reserved=Math.max(0,v.getRootView().getHeight()-location[1]-v.getHeight());
    bottom=Math.max(bottom,Math.max(0,system-reserved));
   }
  }
  if(navigationBottom!=bottom){
   navigationBottom=bottom;
   resize(v.getWidth());
  }
 }
 void resize(int width){
  int margin=dp(5)+Appearance.inset(width,keyboardWidth,dp(300));
  box.setPadding(margin,dp(3),margin,Appearance.bottomPadding(dp(9),navigationBottom));
 }
 public void onConfigurationChanged(android.content.res.Configuration config){
  super.onConfigurationChanged(config);
  if(box!=null&&isInputViewShown())render();
 }
 TextView status;
 boolean secret;
 final ShiftState shift=new ShiftState();
 private View shiftKey;
 android.content.SharedPreferences prefs(){return getSharedPreferences("dita",MODE_PRIVATE);}
 boolean enabled(String name){return prefs().getBoolean(name,true);}
 LinearLayout suggestions;
 // One snapshot per operation. Never request text from password fields.
 Typing.Context context(){
  InputConnection ic=getCurrentInputConnection();
  if(!prose||secret||ic==null)return null;
  if(android.os.Build.VERSION.SDK_INT>=31){
   android.view.inputmethod.SurroundingText snapshot=ic.getSurroundingText(48,1,0);
   if(snapshot!=null)
    return Typing.context(snapshot.getText(),snapshot.getSelectionStart(),snapshot.getSelectionEnd());
  }
  CharSequence selection=ic.getSelectedText(0);
  if(selection!=null&&selection.length()>0)return null;
  String left=before(48);
  CharSequence right=ic.getTextAfterCursor(1,0);
  return new Typing.Context(left,right);
 }
 boolean replace(String word,String result){
  InputConnection ic=getCurrentInputConnection();
  if(ic==null||word.isEmpty())return false;
  // Recheck the target on an explicit tap, even if the displayed candidate is stale.
  Typing.Context current=context();
  if(current==null||!current.word().equals(word))return false;
  return replaceSuffix(ic,word.length(),result);
 }
 boolean replaceSuffix(InputConnection ic,int length,String result){
  ic.beginBatchEdit();
  try{
   if(!ic.deleteSurroundingText(length,0))return false;
   insert(result);return true;
  }finally{ic.endBatchEdit();}
 }
 private String typed="",learnedWords="";
 private boolean vocabularyEnabled(){return prefs().getBoolean("learn_words",false)&&canPersonalize();}
 private android.content.SharedPreferences vocabulary(){return getSharedPreferences("vocabulary",0);}
 private void loadPersonal(){
  typed="";
  learnedWords=vocabularyEnabled()?Typing.learned(vocabulary().getAll()):"";
 }
 private void remember(Typing.Context current){
  if(!vocabularyEnabled()||!Typing.learnable(typed,current))return;
  android.content.SharedPreferences data=vocabulary();
  java.util.Map<String,?> counts=data.getAll();
  String key=typed;
  for(String w:counts.keySet())if(w.equalsIgnoreCase(typed)){key=w;break;}
  android.content.SharedPreferences.Editor edit=data.edit();
  if(counts.size()>=256&&!counts.containsKey(key)){
   String least=java.util.Collections.min(counts.keySet(),(a,b)->Integer.compare((Integer)counts.get(a),(Integer)counts.get(b)));
   edit.remove(least);
  }
  edit.putInt(key,Math.min(10000,data.getInt(key,0)+1)).apply();
  learnedWords=Typing.learned(data.getAll());
 }
 private NextWords nextWords;
 private String nextContext="";
 private Lexicon frequency,expanded;
 private boolean closed;
 public void onCreate(){
  super.onCreate();
  new Thread(()->{
   try{
    Lexicon loaded=new Lexicon(getResources().openRawResource(R.raw.frequency));
    timer.post(()->{if(!closed){frequency=loaded;refreshVocabulary();}});
    NextWords phrases=new NextWords(getResources().openRawResource(R.raw.phrases));
    timer.post(()->{if(!closed){nextWords=phrases;scheduleRefresh();}});
    Lexicon large=new Lexicon(getResources().openRawResource(R.raw.expanded));
    timer.post(()->{if(!closed){expanded=large;refreshVocabulary();}});
   }catch(java.io.IOException ignored){/* Keep the built-in fallback. */}
  },"TyloWords").start();
 }
 void refreshVocabulary(){
  if(suggestions!=null&&prose&&!secret&&enabled("suggest")){showSuggestions(displayedWord);scheduleRefresh();}
 }
 private final TextView[] candidates=new TextView[3];
 private String displayedWord="";
 private final Runnable pendingRefresh=this::refresh;
 int nextMask;
 boolean contextual(){
  return prose&&!secret&&page==0&&panel==0&&enabled("precise")&&prefs().getBoolean("context_touch",false);
 }
 void scheduleRefresh(){
  nextMask=0;
  if(suggestions==null||!prose||secret||(!enabled("suggest")&&!contextual()))return;
  timer.removeCallbacks(pendingRefresh);
  timer.postDelayed(pendingRefresh,32);
 }
 void populateBar(){
  for(int i=0;i<candidates.length;i++){
   final int index=i;
   TextView t=key(suggestions,"Sugestão",1,false,()->{
    if(candidates[index]==null||!candidates[index].isEnabled())return;
    String value=candidates[index].getText()+" ";
    if(!displayedWord.isEmpty())replace(displayedWord,value);
    else if(!nextContext.isEmpty()&&nextContext.equals(NextWords.prefix(context()))){
     showSuggestions("");
     insert(value);
    }
   });
   candidates[i]=t;
   t.setVisibility(View.GONE);
  }
  showSuggestions("");
  scheduleRefresh();
 }
 String suggestionCase(String value){
  return shift.locked?value.toUpperCase(java.util.Locale.ROOT):value;
 }
 void showSuggestions(String word){
  nextContext="";displayedWord=word;
  int count=0;
  if(!word.isEmpty()){
   for(String suggestion:Typing.suggest(word,prefs().getString("words","")+","+learnedWords,frequency,expanded)){
    TextView t=candidates[count++];
    t.setText(suggestionCase(suggestion));t.setTextColor(colors.text);t.setEnabled(true);t.setVisibility(View.VISIBLE);
   }
  }
  if(count==0){
   TextView label=candidates[count++];
   label.setText("Português (BR)");label.setTextColor(colors.muted);
   label.setEnabled(false);label.setVisibility(View.VISIBLE);
  }
  while(count<candidates.length)candidates[count++].setVisibility(View.GONE);
 }
 void refresh(){
  if(suggestions==null||!isInputViewShown()||!prose||secret)return;
  Typing.Context current=context();
  String word=current==null?"":current.word();
  nextMask=contextual()?Precision.nextLetters(word,prefs().getString("words","")):0;
  if(!enabled("suggest"))return;
  String previous=nextWords!=null&&enabled("predict")?NextWords.prefix(current):"";
  if(word.equals(displayedWord)&&previous.equals(nextContext))return;
  showSuggestions(word);
  if(!previous.isEmpty()){
   nextContext=previous;
   String[] items=nextWords.lookup(previous);
   for(int i=0;i<items.length&&i<candidates.length;i++){
    TextView t=candidates[i];t.setText(suggestionCase(items[i]));t.setEnabled(true);
    t.setTextColor(colors.text);t.setVisibility(View.VISIBLE);
   }
  }
 }
 public void onUpdateSelection(int a,int b,int c,int d,int e,int f){
  super.onUpdateSelection(a,b,c,d,e,f);
  if((a!=c||b!=d)&&isInputViewShown())scheduleRefresh();
 }
 long lastSpace;
 String accents="";
 int panel;
 final java.util.ArrayList<Clip> history=new java.util.ArrayList<>();
 final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 static final class Clip {
  String text;
  boolean pinned;
  long until;
  Clip(String s){text=s;until=android.os.SystemClock.elapsedRealtime()+3600000;}
 }
 void expire(){
  long now=android.os.SystemClock.elapsedRealtime();
  history.removeIf(item->!item.pinned&&item.until<=now);
 }
 void importClip(){
  if(secret)return;
  android.content.ClipData data=getSystemService(android.content.ClipboardManager.class).getPrimaryClip();
  if(data==null||data.getItemCount()==0){message("Nada para importar");return;}
  android.os.PersistableBundle extras=data.getDescription().getExtras();
  if(extras!=null&&extras.getBoolean("android.content.extra.IS_SENSITIVE",false)){
   message("Conteúdo sensível");return;
  }
  CharSequence text=data.getItemAt(0).getText();
  if(text==null||text.length()==0||text.length()>4000){message("Use texto de até 4000 caracteres");return;}
  expire();
  for(Clip item:history)if(item.text.contentEquals(text))return;
  if(history.size()>=10){message("Remova um item para liberar espaço");return;}
  history.add(0,new Clip(text.toString()));
  scheduleExpiry();render();
 }
 void scheduleExpiry(){
  timer.postDelayed(()->{expire();if(panel==2)render();},3600100);
 }
 Stickers stickers;
 int stickerFilter;
 String stickerQuery="";
 boolean searching;
 void manageStickers(boolean pick){
  startActivity(new Intent(this,StickerActivity.class).putExtra("pick",pick).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 }
 void openMedia(int tab){
  if(secret)return;
  cancel();accents="";panel=tab;searching=false;stickerQuery="";stickerFilter=0;
  render();
 }
 void closeMedia(){
  panel=0;searching=false;stickerQuery="";render();
 }
 GradientDrawable rounded(int fill,int radius){
  GradientDrawable bg=new GradientDrawable();
  bg.setColor(fill);bg.setCornerRadius(dp(radius));return bg;
 }
 void mediaPanel(){
  if(searching){
   LinearLayout r=row();
   String original=stickerQuery;
   TextView field=key(r,"",6,false,null);
   field.setBackground(rounded(colors.normal,22));
   field.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,15);
   field.setHint(panel==1?"Buscar emojis":"Buscar figurinhas");
   field.setHintTextColor(colors.muted);field.setTextColor(colors.text);
   field.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);field.setPadding(dp(12),0,dp(6),0);
   field.setEllipsize(android.text.TextUtils.TruncateAt.START);
   field.setText(stickerQuery);
   key(r,"Limpar",2,false,()->{stickerQuery="";field.setText("");});
   key(r,"Buscar",2,true,()->{searching=false;stickerQuery=stickerQuery.trim();render();});
   for(String line:new String[]{"qwertyuiop",Precision.middle(dedicated),"zxcvbnm"}){
    LinearLayout lineRow=row();
    for(char c:line.toCharArray()){
     String literal=String.valueOf(c);
     AccentAction append=value->{if(stickerQuery.length()<48){stickerQuery+=value;field.setText(stickerQuery);}};
     TextView letter=key(lineRow,literal,1,false,()->append.commit(literal));
     bindAccents(letter,literal,feedback,append);
    }
   }
   r=row();
   key(r,"Cancelar",2,false,()->{searching=false;stickerQuery=original;render();});
   key(r,"espaço",4,false,()->{
    if(stickerQuery.length()<48){stickerQuery+=" ";field.setText(stickerQuery);}
   });
   icon(r,R.drawable.erase,"Apagar",2,false,()->{
    if(!stickerQuery.isEmpty()){
     stickerQuery=stickerQuery.substring(0,stickerQuery.length()-1);field.setText(stickerQuery);
    }
   });
   return;
  }
  new MediaView(this).show();
 }
 void sendSticker(String id){
  EditorInfo info=getCurrentInputEditorInfo();
  InputConnection ic=getCurrentInputConnection();
  if(secret||panel!=4||info==null||ic==null||!isInputViewShown())return;
  if(info.contentMimeTypes!=null)for(String type:info.contentMimeTypes){
   if(type==null||!android.content.ClipDescription.compareMimeTypes("image/webp",type))continue;
   android.net.Uri uri=new android.net.Uri.Builder().scheme("content").authority(Stickers.DIRECT).appendPath(id).build();
   android.content.ClipDescription desc=new android.content.ClipDescription("Figurinha",new String[]{"image/webp"});
   try{
    if(ic.commitContent(new InputContentInfo(uri,desc,null),InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,null)){
     stickers.recent(id);return;
    }
   }catch(RuntimeException ignored){}
   break;
  }
  message("Este campo não aceita WebP. Use Gerenciar para adicionar ao WhatsApp.");
 }
 void toolsPanel(){
  if(panel==1||panel==4){mediaPanel();return;}
  LinearLayout nav=row();
  key(nav,"ABC",1,false,()->{panel=0;render();});
  key(nav,"Figurinhas",2.2f,false,()->openMedia(4));
  key(nav,"Emojis",1.4f,false,()->openMedia(1));
  key(nav,"Colar",1.3f,panel==2,()->{panel=2;render();});
  key(nav,"Atalhos",1.5f,panel==3,()->{panel=3;render();});
  key(nav,"Ajustes",1.4f,false,()->startActivity(new Intent(this,Setup.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
  LinearLayout controls=row();
  if(panel==2){
   expire();
   key(controls,"Importar texto",2,true,this::importClip);
   key(controls,"Limpar tudo",2,false,()->{history.clear();render();});
  }else key(controls,"Configure os atalhos em Ajustes",1,false,null);
  ScrollView scroll=new ScrollView(this);
  LinearLayout list=new LinearLayout(this);list.setOrientation(1);
  scroll.addView(list);box.addView(scroll,-1,3*dp(rowHeight));
  if(panel==2){
   if(history.isEmpty())key(itemRow(list),"Itens duram 1 h. ★ mantém na sessão.",1,false,null);
   for(Clip item:history){
    LinearLayout r=itemRow(list);
    key(r,item.pinned?"★":"☆",1,false,()->{
     item.pinned=!item.pinned;
     if(!item.pinned){item.until=android.os.SystemClock.elapsedRealtime()+3600000;scheduleExpiry();}
     render();
    });
    pasteKey(r,item.text,item.text);
    key(r,"×",1,false,()->{history.remove(item);render();});
   }
  }else{
   if(shortcuts().isEmpty())key(itemRow(list),"Nenhum atalho salvo",1,false,null);
   for(java.util.Map.Entry<String,String> e:shortcuts().entrySet())
    pasteKey(itemRow(list),e.getKey()+"   "+e.getValue(),e.getValue());
  }
 }
 LinearLayout itemRow(LinearLayout list){
  LinearLayout r=new LinearLayout(this);list.addView(r,-1,dp(rowHeight));return r;
 }
 void pasteKey(LinearLayout r,String label,String value){
  TextView button=key(r,"Texto",6,false,()->{if(!secret){panel=0;insert(value);render();}});
  button.setText(label.trim().isEmpty()?"Espaços ou quebras de linha":label);button.setEllipsize(android.text.TextUtils.TruncateAt.END);
 }
 java.util.Map<String,String> shortcuts(){
  return Typing.shortcuts(prefs().getString("shortcuts","/oi=Olá, tudo bem?"));
 }
 boolean prose;
 String before(int count){
  InputConnection ic=getCurrentInputConnection();
  CharSequence s=ic==null||secret?null:ic.getTextBeforeCursor(count,0);
  return s==null?"":s.toString();
 }
 void space(){
  pendingTap=null;
  InputConnection ic=getCurrentInputConnection();
  if(ic==null)return;
  cancel();
  long now=android.os.SystemClock.uptimeMillis();
  Typing.Context current=context();
  if(current!=null){
   String left=current.left;
   if(enabled("period")&&lastSpace!=0&&Typing.period(left.substring(Math.max(0,left.length()-2)),now-lastSpace)
      &&replaceSuffix(ic,1,". "))return;
   int start=left.lastIndexOf('/');
   if(start>=0&&(start==0||Character.isWhitespace(left.charAt(start-1)))){
    String trigger=left.substring(start);
    String value=shortcuts().get(trigger);
    if(value!=null&&replaceSuffix(ic,trigger.length(),value+" "))return;
   }
   if(enabled("auto")){
    String word=current.word();
    String fixed=Typing.correct(word,prefs().getString("words",""));
    if(!fixed.equals(word)&&replaceSuffix(ic,word.length(),fixed+" ")){lastSpace=now;return;}
   }
  }
  remember(current);
  insert(" ");
  lastSpace=now;
 }
 void slide(TextView bar){
  if(!enabled("slide"))return;
  final int step=Math.max(1,dp(prefs().getInt("step",14)));
  final int slop=ViewConfiguration.get(this).getScaledTouchSlop();
  bar.setOnTouchListener(new View.OnTouchListener(){
   float origin,initialY;
   boolean moved,aborted;
   public boolean onTouch(View view,MotionEvent event){
    float x=event.getRawX();
    switch(event.getActionMasked()){
     case MotionEvent.ACTION_DOWN:
      origin=x;initialY=event.getRawY();moved=false;aborted=false;press(view);break;
     case MotionEvent.ACTION_MOVE:
      if(aborted)break;
      float dy=event.getRawY()-initialY;
      if(!moved&&Math.abs(dy)>slop&&Math.abs(dy)>Math.abs(x-origin)
         &&(event.getY() < -slop||event.getY()>view.getHeight()+slop)){
       aborted=true;view.setPressed(false);break;
      }
      int delta=Appearance.cursorSteps(x-origin,dy,step,slop,moved);
      if(delta!=0){
       moved=true;lastSpace=0;cancel();
       for(int i=0;i<Math.abs(delta);i++)
        sendDownUpKeyEvents(delta>0?KeyEvent.KEYCODE_DPAD_RIGHT:KeyEvent.KEYCODE_DPAD_LEFT);
       origin+=delta*step;
      }
      break;
     case MotionEvent.ACTION_UP:view.setPressed(false);if(!moved&&!aborted)view.performClick();break;
     case MotionEvent.ACTION_CANCEL:view.setPressed(false);break;
    }
    return true;
   }
  });
 }
 int page;
 SpeechRecognizer voice;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 public boolean onEvaluateFullscreenMode(){return false;}
 public View onCreateInputView(){
  dismissHold();
  box=new LinearLayout(this){
   protected void onAttachedToWindow(){
    super.onAttachedToWindow();
    ImeBar.hide(this);
   }
   protected void onLayout(boolean changed,int left,int top,int right,int bottom){
    super.onLayout(changed,left,top,right,bottom);
    if(changed&&this==box)requestApplyInsets();
   }
   protected void onSizeChanged(int w,int h,int oldWidth,int oldHeight){
    super.onSizeChanged(w,h,oldWidth,oldHeight);
    if(w!=oldWidth&&this==box)resize(w);
   }
  };
  navigationBottom=0;
  box.setOnApplyWindowInsetsListener((view,insets)->{
   syncNavigation(view,insets);
   return view.onApplyWindowInsets(insets);
  });
  box.setOrientation(1);
  box.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  applyAppearance();
  return box;
 }
 public void onStartInput(EditorInfo e,boolean restarting){
  pendingTap=null;super.onStartInput(e,restarting);
  cancel();
  int type=e.inputType&TYPE_MASK_CLASS, variation=e.inputType&TYPE_MASK_VARIATION;
  secret=(type==TYPE_CLASS_TEXT&&(variation==TYPE_TEXT_VARIATION_PASSWORD||
   variation==TYPE_TEXT_VARIATION_WEB_PASSWORD||variation==TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
   ||(type==TYPE_CLASS_NUMBER&&variation==TYPE_NUMBER_VARIATION_PASSWORD);
  page=type==TYPE_CLASS_NUMBER||type==TYPE_CLASS_PHONE?1:0;
  panel=0;stickerQuery="";searching=false;
  prose=!secret&&type==TYPE_CLASS_TEXT&&(variation==0||variation==TYPE_TEXT_VARIATION_SHORT_MESSAGE||
    variation==TYPE_TEXT_VARIATION_LONG_MESSAGE||variation==TYPE_TEXT_VARIATION_WEB_EDIT_TEXT)&&
    (e.inputType&TYPE_TEXT_FLAG_NO_SUGGESTIONS)==0;
  loadPersonal();
  accents="";lastSpace=0;
  shift.start(!secret&&e.initialSelStart==0&&(e.inputType&TYPE_TEXT_FLAG_CAP_SENTENCES)!=0,restarting);
  clearBar();
 }
 public void onStartInputView(EditorInfo e,boolean restarting){
  super.onStartInputView(e,restarting);
  ImeBar.hide(box);
  loadPersonal();
  pulse=null;
  if(box!=null)box.requestApplyInsets();
  panel=0;accents="";lastSpace=0;render();
 }
 void clearBar(){
  nextMask=0;
  timer.removeCallbacks(pendingRefresh);
  nextContext="";displayedWord="";
  suggestions=null;
  java.util.Arrays.fill(candidates,null);
 }
 public void onWindowShown(){
  super.onWindowShown();
  ImeBar.hide(box);
  if(box!=null)box.requestApplyInsets();
 }
 public void onFinishInputView(boolean finishing){shift.interrupt();typed=learnedWords="";dismissHold();pendingTap=null;cancel();clearBar();super.onFinishInputView(finishing);}
 public void onFinishInput(){typed=learnedWords="";dismissHold();pendingTap=null;cancel();clearBar();super.onFinishInput();}
 public void onDestroy(){closed=true;dismissHold();cancel();clearBar();timer.removeCallbacksAndMessages(null);history.clear();super.onDestroy();}
 LinearLayout row(){
  LinearLayout r=new LinearLayout(this);
  box.addView(r,-1,dp(rowHeight));
  return r;
 }
 // Feedback starts on contact. Android still arbitrates click, cancellation and long press.
 TouchPulse pulse;
 private void press(View view){
  if(view!=shiftKey)shift.interrupt();
  view.setPressed(true);
  if(pulse!=null)pulse.play(view);
 }
 private final View.OnTouchListener feedback=(view,event)->{
  if(event.getActionMasked()==MotionEvent.ACTION_DOWN)press(view);
  return false;
 };
 // Draw the gap inside the button so taps between key faces still register.
 void mount(LinearLayout row,View view,float weight,boolean selected,boolean utility,Runnable action){
  boolean bar=row==box.getChildAt(0)||row==suggestions;
  boolean contrast=prefs().getBoolean("contrast",false);
  GradientDrawable face=new GradientDrawable();
  int fill=selected?colors.accent:contrast?(colors.light?colors.normal:colors.utility):utility?colors.utility:colors.normal;
  if(bar&&!selected&&!utility)fill=colors.background;
  face.setColor(new android.content.res.ColorStateList(
   new int[][]{new int[]{android.R.attr.state_pressed},new int[0]},
   new int[]{selected?colors.activePressed:colors.pressed,fill}));
  if(!selected&&contrast&&action!=null)face.setStroke(dp(1),colors.outline);
  boolean space=view instanceof TextView&&"espaço".contentEquals(((TextView)view).getText());
  face.setCornerRadius(dp(space?rowHeight/2:bar?(selected?10:28):prefs().getInt("radius",10)));
  int vertical=dp(bar?5:3);
  view.setBackground(new android.graphics.drawable.InsetDrawable(face,dp(2),vertical,dp(2),vertical));
  view.setPadding(dp(3),0,dp(3),0);
  row.addView(view,new LinearLayout.LayoutParams(0,-1,weight));
  if(action!=null){
   view.setOnClickListener(v->action.run());
   // A scroll through saved items should not vibrate for every touched row.
   if(!(row.getParent() instanceof LinearLayout && row.getParent().getParent() instanceof ScrollView))
    view.setOnTouchListener(feedback);
  }
 }
 ImageButton icon(LinearLayout row,int resource,String label,float weight,boolean selected,Runnable action){
  ImageButton button=new ImageButton(this,null,0);
  button.setImageResource(resource);
  button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
  button.setColorFilter(selected?colors.onAccent:colors.text);
  button.setContentDescription(label);
  mount(row,button,weight,selected,true,action);
  return button;
 }
 TextView key(LinearLayout row,String label,float weight,boolean selected,Runnable action){
  TextView t=new TextView(this);
  boolean bar=row==box.getChildAt(0)||row==suggestions;
  boolean space=label.equals("espaço");
  boolean utility=!bar&&label.length()>1;
  t.setText(label);
  t.setGravity(Gravity.CENTER);
  t.setSingleLine();
  t.setIncludeFontPadding(false);
  t.setEllipsize(android.text.TextUtils.TruncateAt.END);
  t.setTextColor(selected?colors.onAccent:space||action==null?colors.muted:colors.text);
  int size=label.length()==1?prefs().getInt("size",21):space?14:15;
  t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,size);
  if((label.length()>1&&action!=null)||(label.length()==1&&panel==0))
   t.setAutoSizeTextTypeUniformWithConfiguration(10,size,1,android.util.TypedValue.COMPLEX_UNIT_DIP);
  if(selected||(panel==0&&label.length()==1))t.setTypeface(TyloStyle.MEDIUM);
  else if(utility)TyloStyle.type(t,15);
  mount(row,t,weight,selected,utility,action);
  return t;
 }
 Precision.Sample pendingTap;
 boolean canPersonalize(){
  EditorInfo info=getCurrentInputEditorInfo();
  return prose&&!secret&&info!=null&&(info.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)==0;
 }
 boolean dedicated;
 String region(char key){
  return (getResources().getConfiguration().orientation==2?"wide":"tall")+(Precision.x(key,dedicated)<4.5f?"L":"R");
 }
 void learn(char replacement){
  Precision.Sample s=pendingTap;
  if(s==null||!s.replacement(replacement,android.os.SystemClock.uptimeMillis()))return;
  String part=region(replacement);
  android.content.SharedPreferences model=getSharedPreferences("touch_offsets",0);
  model.edit().putInt(part,Math.min(50,model.getInt(part,0)+1))
    .putFloat(part+"x",Precision.adapt(model.getFloat(part+"x",0),(s.px-Precision.x(replacement,dedicated))/Precision.width(replacement,dedicated)))
    .putFloat(part+"y",Precision.adapt(model.getFloat(part+"y",0),s.py-Precision.y(replacement))).apply();
 }
 // Keep native click, cancellation, long press and accessibility handling.
 View.OnTouchListener preciseKey(TextView letter,char raw,String literal){
  class Tap implements View.OnTouchListener,View.OnClickListener {
   float dx,dy,cx,cy;
   boolean finger,ready;
   public boolean onTouch(View view,MotionEvent e){
    int w=view.getWidth(),h=view.getHeight();
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:
      press(view);ready=false;
      finger=w>0&&h>0&&e.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER;
      if(finger){
       dx=e.getX()/w-.5f;dy=e.getY()/h-.5f;
       cx=e.getTouchMinor()/w;cy=e.getTouchMajor()/h;
      }
      break;
     case MotionEvent.ACTION_UP:
      ready=finger&&e.getEventTime()-e.getDownTime()<ViewConfiguration.getLongPressTimeout();
      if(ready&&enabled("motion")){
       dx+=Precision.motion(e.getX()/w-.5f-dx);
       dy+=Precision.motion(e.getY()/h-.5f-dy);
      }
      break;
     case MotionEvent.ACTION_CANCEL:ready=finger=false;break;
    }
    return false;
   }
   public void onClick(View view){
    if(!ready||secret||page!=0||panel!=0){insert(literal);return;}
    ready=false;
    boolean adaptive=enabled("adaptive")&&canPersonalize();
    float offsetX=0,offsetY=0;
    if(adaptive){
     String part=region(raw);
     android.content.SharedPreferences model=getSharedPreferences("touch_offsets",0);
     if(model.getInt(part,0)>=3){
      offsetX=model.getFloat(part+"x",0);offsetY=model.getFloat(part+"y",0);
     }
    }
    boolean correcting=adaptive&&pendingTap!=null&&pendingTap.deleted&&android.os.SystemClock.uptimeMillis()-pendingTap.time<=1500;
    char chosen=correcting?raw:Precision.choose(raw,dx-offsetX,dy-offsetY,cx,cy,prefs().getInt("sensitivity",1),nextMask,dedicated);
    if(correcting)learn(chosen);
    insert(String.valueOf(Character.isUpperCase(literal.charAt(0))?Character.toUpperCase(chosen):chosen));
    if(adaptive)pendingTap=new Precision.Sample(raw,dx,dy,chosen,android.os.SystemClock.uptimeMillis(),dedicated);
   }
  }
  Tap tap=new Tap();letter.setOnTouchListener(tap);letter.setOnClickListener(tap);return tap;
 }
 interface AccentAction {void commit(String value);}
 AccentHold currentHold;
 void dismissHold(){if(currentHold!=null)currentHold.close();}
 void bindAccents(TextView key,String literal,View.OnTouchListener normal,AccentAction action){
  String options=Typing.accents(literal);
  if(!enabled("hold")||options.isEmpty())return;
  key.setOnTouchListener(new AccentHold(key,options,normal,action));
 }
 // Overlay stays inside the IME. The original key owns the entire pointer stream.
 final class AccentHold implements View.OnTouchListener,Runnable {
  final TextView key;
  final String options;
  final View.OnTouchListener normal;
  final AccentAction action;
  LinearLayout strip;
  Typing.AccentStrip layout;
  float downX,downY;
  int selected=-1;
  boolean consumed;
  AccentHold(TextView key,String options,View.OnTouchListener normal,AccentAction action){
   this.key=key;this.options=options;this.normal=normal;this.action=action;
  }
  public void run(){
   if(currentHold!=this||!key.isAttachedToWindow()||!key.isPressed())return;
   consumed=true;
   key.cancelLongPress();
   LinearLayout parent=(LinearLayout)key.getParent();
   int n=options.length();
   layout=new Typing.AccentStrip(options,box.getWidth(),parent.getLeft()+key.getLeft(),
     parent.getTop()+key.getTop(),key.getWidth(),key.getHeight(),dp(4),dp(n==1?58:50),dp(56),dp(8));
   int cell=layout.cell,width=cell*n,height=layout.height;
   strip=new LinearLayout(Keyboard.this);
   strip.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
   GradientDrawable bg=rounded(colors.light?Appearance.FROST:0xff414145,16);
   bg.setStroke(dp(1),colors.light?0xffcbccd2:0xff606065);
   strip.setBackground(bg);
   strip.setPadding(0,0,0,0);
   for(int i=0;i<n;i++){
    TextView item=new TextView(Keyboard.this);
    item.setGravity(Gravity.CENTER);item.setText(String.valueOf(layout.choices.charAt(i)));
    item.setTypeface(TyloStyle.MEDIUM);item.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,23);
    item.setIncludeFontPadding(false);item.setTextColor(colors.text);
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(cell-dp(8),-1);
    lp.setMargins(dp(4),dp(4),dp(4),dp(4));strip.addView(item,lp);
   }
   strip.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
     View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
   strip.layout(layout.start,layout.top,layout.start+width,layout.top+height);
   box.getOverlay().add(strip);select(layout.anchor);
  }
  void select(int index){
   if(selected==index)return;
   selected=index;
   for(int i=0;i<options.length();i++){
    TextView t=(TextView)strip.getChildAt(i);
    t.setTextColor(i==index?colors.onAccent:colors.text);
    t.setBackground(i==index?rounded(colors.accent,12):null);
   }
   if(index>=0&&pulse!=null&&enabled("accent_buzz"))pulse.play(key);
  }
  void close(){
   timer.removeCallbacks(this);
   if(strip!=null){box.getOverlay().remove(strip);strip=null;key.setPressed(false);}
   selected=-1;
   if(currentHold==this)currentHold=null;
  }
  public boolean onTouch(View v,MotionEvent e){
   int event=e.getActionMasked();
   if(event==MotionEvent.ACTION_DOWN){
    dismissHold();consumed=false;currentHold=this;downX=e.getX();downY=e.getY();
    timer.postDelayed(this,prefs().getInt("accent_ms",300));
   }
   if(consumed){
    if(strip!=null&&(event==MotionEvent.ACTION_MOVE||event==MotionEvent.ACTION_UP))
     select(Math.abs(e.getX()-downX)<layout.slop&&Math.abs(e.getY()-downY)<layout.slop
       ?layout.anchor:layout.index(e.getX(),e.getY()));
    if(event==MotionEvent.ACTION_UP||event==MotionEvent.ACTION_CANCEL){
     int result=selected;
     close();
     MotionEvent cancelEvent=MotionEvent.obtain(e);
     cancelEvent.setAction(MotionEvent.ACTION_CANCEL);
     normal.onTouch(v,cancelEvent);v.onTouchEvent(cancelEvent);cancelEvent.recycle();
     if(event==MotionEvent.ACTION_UP&&result>=0)action.commit(String.valueOf(layout.choices.charAt(result)));
    }
    return true;
   }
   if(event==MotionEvent.ACTION_CANCEL||event==MotionEvent.ACTION_UP)close();
   return normal.onTouch(v,e);
  }
 }
 void letters(LinearLayout r,String line){
  for(char c:line.toCharArray()){
   String s=String.valueOf(shift.upper&&page!=1?Character.toUpperCase(c):c);
   TextView letter=key(r,s,1,false,()->insert(s));
   View.OnTouchListener normal=feedback;
   if(page==0&&panel==0&&!secret&&Precision.y(c)>=0&&enabled("precise"))normal=preciseKey(letter,c,s);
   bindAccents(letter,s,normal,this::insert);
   String variants=Typing.accents(s);
   if(enabled("hold")&&!variants.isEmpty()&&getSystemService(android.view.accessibility.AccessibilityManager.class).isTouchExplorationEnabled())letter.setOnLongClickListener(v->{
    cancel();accents=variants;render();return true;
   });
  }
 }
 // Public InputMethodService callback since API 36. The project still builds with SDK 35.
 private boolean systemRequestsAccess;
 private TextView settingsAccess;
 public void onCustomImeSwitcherButtonRequestedVisible(boolean visible){
  systemRequestsAccess=visible;
  syncSettingsAccess();
 }
 private void syncSettingsAccess(){
  if(settingsAccess!=null){
   if(!systemRequestsAccess){
    if(settingsAccess.getParent() instanceof LinearLayout)
     ((LinearLayout)settingsAccess.getParent()).removeView(settingsAccess);
    settingsAccess=null;
   }
   return;
  }
  if(!systemRequestsAccess||box==null||!(box.getChildAt(0) instanceof LinearLayout))return;
  LinearLayout header=(LinearLayout)box.getChildAt(0);
  // Open Tylo settings. The actual system picker stays in Setup.
  settingsAccess=key(header,"PT",1.2f,false,()->startActivity(new Intent(this,Setup.class)
    .putExtra("screen","system").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
  settingsAccess.setContentDescription("Ajustes do Tylo para escolher o teclado");
 }
 void render(){
  settingsAccess=null;shiftKey=null;
  buildKeyboard();
  syncSettingsAccess();
 }
 private void buildKeyboard(){
  dismissHold();
  dedicated=prefs().getBoolean("dedicated_c",false);
  if(box==null)return;
  applyAppearance();
  int speed=TouchSpeed.mode(prefs().getBoolean(TouchSpeed.CUSTOM,false),prefs().getInt(TouchSpeed.KEY,TouchSpeed.DEFAULT));
  int strength=TouchSpeed.strength(prefs().getBoolean(TouchSpeed.CUSTOM_STRENGTH,false),
    prefs().getInt(TouchSpeed.STRENGTH,TouchSpeed.MEDIUM));
  if(!enabled("buzz"))pulse=null;
  else if(pulse==null||pulse.level!=speed||pulse.strength!=strength)pulse=new TouchPulse(this,speed,strength);
  clearBar();
  box.removeAllViews();suggestions=null;
  if(panel!=0&&!secret){toolsPanel();return;}
  LinearLayout r=row();
  if(active()){
   key(r,"Cancelar",2.5f,false,this::cancel);
   status=key(r,continuing?"Ditado contínuo":"Ouvindo…",5,false,null);
   status.setEllipsize(android.text.TextUtils.TruncateAt.START);
   status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
   key(r,"Parar",2.5f,true,this::finishPhrase);
  }else if(!accents.isEmpty()){
   for(char option:accents.toCharArray()){
    String choice=String.valueOf(option);
    key(r,choice,1,false,()->{accents="";insert(choice);render();});
   }
   key(r,"×",1,false,()->{accents="";render();});
  }else{
   if(secret){
    status=key(r,"Senha",10,false,null);
   }else{
    icon(r,R.drawable.smile,"Emojis e figurinhas",1.5f,false,()->openMedia(1));
    suggestions=new LinearLayout(this);
    r.addView(suggestions,new LinearLayout.LayoutParams(0,-1,6.7f));
    populateBar();
    icon(r,R.drawable.mic,"Ditar",1.8f,true,this::listen);
   }
  }
  if(Appearance.extraNumbers(page,enabled(Appearance.NUMBER_ROW)))letters(row(),Appearance.DIGITS);
  letters(row(),page==1?Appearance.DIGITS:page==2?"áàâãéêíóôõ":"qwertyuiop");
  letters(row(),page==1?"@#$%&-+()/":page==2?"úüçñèìòù":Precision.middle(dedicated));
  r=row();
  if(page==1){
   key(r,"áê",1.5f,false,()->{page=2;render();})
     .setOnLongClickListener(v->{shift.lock();page=0;render();return true;});
  }else{
   shiftKey=icon(r,shift.locked?R.drawable.caps:R.drawable.shift,
     shift.locked?"Caps Lock ativado. Toque para desligar":"Maiúsculas. Toque duas vezes para fixar",
     1.5f,shift.upper,()->{
      shift.tap(android.os.SystemClock.uptimeMillis(),ViewConfiguration.getDoubleTapTimeout());
      render();
     });
   shiftKey.setOnLongClickListener(v->{shift.lock();page=0;render();return true;});
  }
  letters(r,page==1?"*=:;!?_":page==2?"'’-!?/@":"zxcvbnm");
  ImageButton del=icon(r,R.drawable.erase,"Apagar",1.5f,false,this::erase);
  del.setOnLongClickListener(v->{
   v.post(new Runnable(){public void run(){if(v.isPressed()&&v.isAttachedToWindow()){erase();v.postDelayed(this,75);}}});
   return true;
  });
  r=row();
  key(r,page==0?"?123":"ABC",Appearance.EDGE,false,()->{page=page==0?1:0;render();});
  TextView comma=key(r,",",1,false,()->insert(","));
  if(!secret){
   comma.setContentDescription("Vírgula. Segure para abrir o menu de ferramentas");
   comma.setOnLongClickListener(v->{
    cancel();accents="";panel=2;render();return true;
   });
  }
  TextView spacebar=key(r,"espaço",Appearance.SPACE,false,this::space);
  spacebar.setContentDescription(enabled("slide")?"Espaço. Deslize para mover o cursor":"Espaço");
  slide(spacebar);
  letters(r,".");
  String action=returnLabel(getCurrentInputEditorInfo());
  if(action==null)icon(r,R.drawable.enter,"Retorno",Appearance.EDGE,false,this::enter);
  else key(r,action,Appearance.EDGE,false,this::enter);
 }
 boolean multiline(EditorInfo e){
  return e!=null&&(e.inputType&TYPE_MASK_CLASS)==TYPE_CLASS_TEXT&&
   (e.inputType&TYPE_TEXT_FLAG_MULTI_LINE)!=0;
 }
 String returnLabel(EditorInfo e){
  if(e==null||multiline(e)||(e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)!=0)return null;
  switch(e.imeOptions&EditorInfo.IME_MASK_ACTION){
   case EditorInfo.IME_ACTION_SEARCH:return "Buscar";
   case EditorInfo.IME_ACTION_SEND:return "Enviar";
   case EditorInfo.IME_ACTION_DONE:return "OK";
   case EditorInfo.IME_ACTION_NEXT:return "Próximo";
   case EditorInfo.IME_ACTION_PREVIOUS:return "Anterior";
   case EditorInfo.IME_ACTION_GO:return "Ir";
   default:return null;
  }
 }
 void enter(){
  pendingTap=null;
  cancel();
  EditorInfo e=getCurrentInputEditorInfo();
  if(multiline(e)){
   insert("\n");
  }else if(!sendDefaultEditorAction(true)){
   sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
  }
 }
 void erase(){
  typed="";
  lastSpace=0;
  cancel();
  InputConnection ic=getCurrentInputConnection();
  if(ic==null)return;
  CharSequence sel=ic.getSelectedText(0);
  if(pendingTap!=null){
   if(pendingTap.deleted||(sel!=null&&sel.length()>0)||android.os.SystemClock.uptimeMillis()-pendingTap.time>900)pendingTap=null;
   else pendingTap.deleted=true;
  }
  if(sel!=null&&sel.length()>0)ic.commitText("",1);
  else if(!ic.deleteSurroundingTextInCodePoints(1,0))sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
  scheduleRefresh();
 }
 void insert(String s){
  pendingTap=null;
  lastSpace=0;
  if(!accents.isEmpty()){accents="";render();}
  cancel();
  InputConnection ic=getCurrentInputConnection();
  boolean committed=ic!=null&&ic.commitText(s,1);
  if(committed&&s.length()==1&&Character.isLetter(s.charAt(0))&&typed.length()<32&&vocabularyEnabled())typed+=s;
  else typed="";
  boolean redraw=shift.upper!=shift.locked||page==2;
  shift.afterInput();
  if(redraw){if(page==2)page=0;render();}
  else scheduleRefresh();
 }
 boolean continuing,stopping;
 final Runnable resumeVoice=()->{
  if(continuing&&!secret&&isInputViewShown())listen();
  else cancel();
 };
 final Runnable timeout=()->{cancel();message("Tempo de espera esgotado");};
 boolean active(){return voice!=null||continuing;}
 void releaseVoice(){
  timer.removeCallbacks(timeout);
  SpeechRecognizer old=voice;voice=null;
  if(old!=null){
   try{old.cancel();}finally{old.destroy();}
  }
 }
 void cancel(){
  if(!active())return;
  timer.removeCallbacks(resumeVoice);
  continuing=false;stopping=false;
  releaseVoice();render();
 }
 void finishPhrase(){
  if(voice==null){cancel();return;}
  if(stopping)return;
  stopping=true;continuing=false;
  status.setText("Finalizando…");
  timer.postDelayed(timeout,8000);
  try{voice.stopListening();}catch(RuntimeException ex){cancel();}
 }
 void message(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
 String transcript(Bundle data){
  ArrayList<String> list=data==null?null:data.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
  return list==null||list.isEmpty()||list.get(0)==null?"":list.get(0).trim();
 }
 void listen(){
  if(secret||voice!=null)return;
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){
   cancel();message("Autorize o microfone no app Tylo.");
   startActivity(new Intent(this,Setup.class).putExtra("screen","voice").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return;
  }
  if(!SpeechRecognizer.isRecognitionAvailable(this)){cancel();message("Ative um serviço de voz no Android.");return;}
  try{
   final SpeechRecognizer session=SpeechRecognizer.createSpeechRecognizer(this);
   voice=session;stopping=false;
   continuing=prefs().getBoolean("continuous",false);
   render();
   session.setRecognitionListener(new RecognitionListener(){
    public void onReadyForSpeech(Bundle b){}
    public void onBeginningOfSpeech(){}
    public void onRmsChanged(float v){}
    public void onBufferReceived(byte[] b){}
    public void onEvent(int e,Bundle b){}
    public void onPartialResults(Bundle b){
     if(voice!=session||secret||stopping)return;
     String preview=transcript(b);
     if(!preview.isEmpty())status.setText(preview);
    }
    public void onEndOfSpeech(){
     if(voice==session&&!stopping)timer.postDelayed(timeout,15000);
    }
    public void onError(int code){
     if(voice!=session)return;
     cancel();
     message(code==2||code==1?"Verifique a conexão.":code==9?"Verifique o microfone.":"Ditado encerrado ("+code+").");
    }
    public void onResults(Bundle b){
     if(voice!=session||secret)return;
     String result=transcript(b);
     InputConnection ic=getCurrentInputConnection();
     if(result.isEmpty()||ic==null||!isInputViewShown()){cancel();return;}
     String text=Typing.join(before(1),result);
     releaseVoice();
     if(!ic.commitText(text,1))continuing=false;
     lastSpace=0;shift.afterInput();
     render();
     if(continuing)timer.postDelayed(resumeVoice,350);
    }
   });
   session.startListening(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
    .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR")
    .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true)
    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM));
  }catch(RuntimeException e){cancel();message("Serviço de voz indisponível.");}
 }
}
