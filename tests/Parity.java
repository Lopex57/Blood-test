package br.dita;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.util.Locale;
import java.util.Random;

// Compare the actual Java and JNI paths in separate processes. The files
// contain deterministic synthetic inputs' results, never user keystrokes.
final class Parity {
 public static void main(String[] args) throws Exception {
  if(BuildConfig.TYLO_BLOOD!=BloodCore.ENABLED)throw new AssertionError("Wrong backend");
  Random rng=new Random(215);
  try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(args[0])))){
   for(boolean full:new boolean[]{false,true}){
    String keys="qwertyuiop"+Precision.middle(full)+"zxcvbnm";
    for(int i=0;i<50000;i++){
     char raw=keys.charAt(rng.nextInt(keys.length()));
     float dx=rng.nextFloat()*1.6f-.8f,dy=rng.nextFloat()*1.6f-.8f;
     float x=rng.nextFloat()*1.4f,y=rng.nextFloat()*1.4f;
     out.writeChar(Precision.choose(raw,dx,dy,x,y,i%3,rng.nextInt(1<<27),full));
     out.writeFloat(Precision.adapt(dx,dy));
     out.writeFloat(Precision.motion(dx));
     out.writeInt(Appearance.cursorSteps(dx*100,dy*100,1+i%18,8,i%2==0));
    }
   }
   ShiftState shift=new ShiftState();
   long time=0;
   for(int i=0;i<10000;i++){
    time+=rng.nextInt(501);
    switch(rng.nextInt(12)){
     case 0: shift.start(rng.nextBoolean(),rng.nextBoolean());break;
     case 1: shift.afterInput();break;
     case 2: shift.lock();break;
     case 3: shift.interrupt();break;
     default: shift.tap(time,300);
    }
    out.writeBoolean(shift.upper);out.writeBoolean(shift.locked);
   }
   for(String s:"voce vcoe voces nao nãp tambem amanha obrigdo entao reuniao tecldao poruqe agroa muuto olá ç 12345 🙂!".split(" ")){
    for(String w:new String[]{s,s.toUpperCase(Locale.ROOT),Character.toUpperCase(s.charAt(0))+s.substring(1)}){
     out.writeUTF(Typing.correct(w,""));
     out.writeUTF(Typing.correct(w,s));
    }
   }
   for(char c:"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray())out.writeUTF(Typing.accents(String.valueOf(c)));
   for(int i=-3;i<=7;i++)for(int j=-3;j<=7;j++)for(boolean supported:new boolean[]{false,true}){
    out.writeInt(TouchSpeed.pulseMillis(i,j,supported));
    out.writeInt(TouchSpeed.amplitude(j,supported));
   }
   for(String before:new String[]{"","1 ","ç ","ã ","? ","x!"})
    for(int elapsed=-1;elapsed<=451;elapsed++)out.writeBoolean(Typing.period(before,elapsed));
  }
 }
}
