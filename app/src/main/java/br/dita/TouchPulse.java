package br.dita;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;

final class TouchPulse {
 private final Vibrator vibrator;
 private final boolean legacyEnabled;
 private final AudioAttributes legacyTouch;
 private final VibrationEffect effect;
 final int level,strength;
 static boolean supportsStrength(Context context){
  Vibrator motor=context.getSystemService(Vibrator.class);
  return motor!=null&&motor.hasAmplitudeControl();
 }

 @SuppressWarnings("deprecation")
 TouchPulse(Context context,int level,int strength){
  this.strength=strength;
  this.level=TouchSpeed.mode(level!=TouchSpeed.SYSTEM,level);
  if(this.level==TouchSpeed.SYSTEM&&strength==TouchSpeed.SYSTEM){
   vibrator=null;legacyEnabled=true;legacyTouch=null;effect=null;
   return;
  }
  vibrator=context.getSystemService(Vibrator.class);
  legacyEnabled=Build.VERSION.SDK_INT>=33||Settings.System.getInt(context.getContentResolver(),
    Settings.System.HAPTIC_FEEDBACK_ENABLED,1)!=0;
  legacyTouch=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
  boolean supported=vibrator!=null&&vibrator.hasAmplitudeControl();
  effect=VibrationEffect.createOneShot(TouchSpeed.pulseMillis(this.level,strength,supported),
    TouchSpeed.amplitude(strength,supported));
 }
 // Keep Android 13 types out of the legacy class initialization path.
 private static class Modern {
  static final VibrationAttributes TOUCH=new VibrationAttributes.Builder()
    .setUsage(VibrationAttributes.USAGE_TOUCH).build();
  static void play(Vibrator motor,VibrationEffect pulse){motor.vibrate(pulse,TOUCH);}
 }
 @SuppressWarnings("deprecation")
 boolean play(View key){
  if(!legacyEnabled||!key.isHapticFeedbackEnabled())return false;
  if(effect==null)return key.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
  try{
   if(vibrator!=null&&vibrator.hasVibrator()){
    if(Build.VERSION.SDK_INT>=33)Modern.play(vibrator,effect);
    else vibrator.vibrate(effect,legacyTouch);
    return true;
   }
  }catch(SecurityException|UnsupportedOperationException ignored){}
  return key.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
 }
}
