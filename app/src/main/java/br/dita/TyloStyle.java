package br.dita;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

final class TyloStyle {
 static final Typeface BODY=Typeface.create("sans-serif",Typeface.NORMAL);
 static final Typeface MEDIUM=Typeface.create("sans-serif-medium",Typeface.NORMAL);
 static final Typeface TITLE=Typeface.create("sans-serif",Typeface.BOLD);

 static void type(TextView view,int size){
  view.setTypeface(size>=20?TITLE:size>=16?MEDIUM:BODY);
  view.setLetterSpacing(size>=20?-.032f:-.012f);
 }
 static GradientDrawable tile(boolean light,int side){
  int[] shades=light?new int[]{Appearance.FROST,0xfffafbfc,0xffe8ebef}
                    :new int[]{0xff29292e,Appearance.SLATE,Appearance.ONYX};
  GradientDrawable tile=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,shades);
  tile.setCornerRadius(side*.245f);
  tile.setStroke(Math.max(1,side/100),light?0xe6ffffff:0x26ffffff);
  return tile;
 }
 private TyloStyle(){}
}
