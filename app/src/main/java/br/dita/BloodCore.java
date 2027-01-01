package br.dita;

// Only the separate experimental APK loads the library. The ordinary
// variant keeps its original Java implementation, including on API 26/27.
final class BloodCore {
 private BloodCore(){}
 static final boolean ENABLED=BuildConfig.TYLO_BLOOD&&load();
 private static boolean load(){
  try{
   System.loadLibrary("tylo");
   return shift(1,100,300)==2&&"ç".equals(accents('c'));
  }catch(LinkageError e){
   return false;
  }
 }
 static native int shift(int state,long elapsed,int timeout);
 static native boolean period(boolean validPair,long elapsed);
 static native int cursor(float dx,float dy,int step,int slop,boolean sliding);
 static native String accents(int lower);
 static native String correct(String lower);
 static native int choose(int raw,float dx,float dy,float cx,float cy,int level,int mask,boolean dedicated);
 static native float motion(float delta);
 static native float adapt(float old,float error);
 static native int amplitude(int value,boolean supported);
 static native int pulse(int speed,int value,boolean supported);
}
