package br.dita;
import android.view.*;
import android.os.Build;
class BarCheck {
 public static void main(String[] args){
  View v=new View();
  int[] requests={0};
  for(int api:new int[]{26,30,35,36,37}){
   Build.VERSION.SDK_INT=api;
   ImeBar.hide(null);
   v.attached=true;v.controller=null;ImeBar.hide(v);
   requests[0]=0;
   v.controller=types->{assert types==WindowInsets.Type.captionBar();requests[0]++;};
   v.attached=false;ImeBar.hide(v);assert requests[0]==0;
   v.attached=true;ImeBar.hide(v);ImeBar.hide(v);
   assert requests[0]==(api>=36?2:0);
  }
  System.out.println("Solicitação de ocultação da faixa do IME verificada com controlador simulado");
 }
}
