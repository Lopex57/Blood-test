package br.dita;

final class TouchSpeed {
 static final String KEY="touch_speed";
 static final String CUSTOM="custom_touch_pulse";
 static final int SYSTEM=-1;
 static final int DEFAULT=1;
 static int mode(boolean custom,int saved){return custom?clamp(saved):SYSTEM;}
 private static final int[] MILLISECONDS={32,22,14,9,5};
 private static final String[] LABELS={"Muito lenta","Lenta","Média","Rápida","Muito rápida"};
 static int max(){return MILLISECONDS.length-1;}
 static int clamp(int level){return Math.max(0,Math.min(max(),level));}
 static int duration(int level){return MILLISECONDS[clamp(level)];}
 static String label(int level){return LABELS[clamp(level)]+" · "+duration(level)+" ms";}

 static final String STRENGTH="pulse_strength", CUSTOM_STRENGTH="custom_strength";
 static final int MEDIUM=2;
 private static final int[] AMPLITUDES={42,85,140,200,255};
 private static final String[] STRENGTHS={"Muito fraca","Fraca","Média","Forte","Muito forte"};
 static int strengthMax(){return AMPLITUDES.length-1;}
 static int strength(boolean manual,int value){
  return manual?Math.max(0,Math.min(strengthMax(),value)):SYSTEM;
 }
 static String strengthLabel(int value){return STRENGTHS[strength(true,value)];}
 static int amplitude(int value,boolean supported){
  if(BloodCore.ENABLED)return BloodCore.amplitude(value,supported);
  return !supported||value==SYSTEM?SYSTEM:AMPLITUDES[strength(true,value)];
 }
 static int pulseMillis(int speed,int value,boolean supported){
  if(BloodCore.ENABLED)return BloodCore.pulse(speed,value,supported);
  int ms=speed==SYSTEM?duration(DEFAULT):duration(speed);
  if(supported||value==SYSTEM)return ms;
  // Approximate perceived strength with 50–150% of the chosen duration.
  return Math.round(ms*(2+strength(true,value))/4f);
 }
}
