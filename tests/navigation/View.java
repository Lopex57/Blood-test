package android.view;
public class View {
 public boolean attached;
 public WindowInsetsController controller;
 public boolean isAttachedToWindow(){return attached;}
 public WindowInsetsController getWindowInsetsController(){return controller;}
}
