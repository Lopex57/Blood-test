package br.dita;

// Keep the tap sequence across key redraws, but never across unrelated input.
final class ShiftState {
 private long previous=-1;
 boolean upper,locked;

 void start(boolean automatic,boolean restarting){
  interrupt();
  locked=restarting&&locked;
  upper=locked||automatic;
 }
 void interrupt(){previous=-1;}
 void lock(){interrupt();locked=upper=true;}
 void tap(long now,int timeout){
  if(locked){
   interrupt();locked=upper=false;
  }else if(previous>=0&&now>=previous&&now-previous<=timeout){
   lock();
  }else{
   previous=now;
   upper=!upper;
  }
 }
 void afterInput(){interrupt();upper=locked;}
}
