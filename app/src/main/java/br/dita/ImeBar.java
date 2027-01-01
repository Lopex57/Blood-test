package br.dita;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

// Only the IME's caption bar. Never request immersive mode or hide gesture navigation.
final class ImeBar {
 private ImeBar(){}
 static void hide(View content){
  if(Build.VERSION.SDK_INT<36||content==null||!content.isAttachedToWindow())return;
  Modern.hide(content);
 }
 private static class Modern {
  static void hide(View content){
   WindowInsetsController controller=content.getWindowInsetsController();
   if(controller!=null)controller.hide(WindowInsets.Type.captionBar());
  }
 }
}
