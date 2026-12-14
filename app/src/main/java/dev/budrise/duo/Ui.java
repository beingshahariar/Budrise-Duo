package dev.budrise.duo;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
final class Ui {
 static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static boolean dark(Context c){String mode=Prefs.p(c).getString("popup_theme","Follow app");if(mode.equals("Follow app"))mode=Prefs.p(c).getString("theme","System");return mode.equals("Dark")||mode.equals("AMOLED")||(mode.equals("System")&&(c.getResources().getConfiguration().uiMode&48)==32);}
 static int surface(Context c){if(Prefs.p(c).getBoolean("dynamic",true))return c.getColor(dark(c)?android.R.color.system_neutral1_800:android.R.color.system_neutral1_100);return Color.parseColor(dark(c)?"#202D42":"#E8EEF9");}
 static int ink(Context c){return Color.parseColor(dark(c)?"#EDF3FF":"#19283E");}
 static int accent(Context c){return Prefs.p(c).getBoolean("dynamic",true)?c.getColor(dark(c)?android.R.color.system_accent1_200:android.R.color.system_accent1_700):Color.parseColor(dark(c)?"#83E6C1":"#21664F");}
 static GradientDrawable shape(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));return d;}
 static TextView text(Context c,String s,int sp,boolean bold){TextView t=new TextView(c);t.setText(s);t.setTextSize(sp);t.setTextColor(ink(c));t.setGravity(Gravity.CENTER);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 static void gap(LinearLayout l,int n){l.addView(new View(l.getContext()),new LinearLayout.LayoutParams(1,dp(l.getContext(),n)));}
 static View popup(Context c,String k,String n,String address,boolean connected,int battery,boolean preview,boolean off,boolean top,int edgeInset,int contentHeight,Runnable close,Runnable pause,Runnable resume){
  Sheet sheet=new Sheet(c,top,close,pause,resume);sheet.setOrientation(LinearLayout.VERTICAL);sheet.setGravity(Gravity.CENTER_HORIZONTAL);
  boolean compact=contentHeight<dp(c,340);int vertical=dp(c,compact?6:10);
  sheet.setPadding(dp(c,12),vertical+(top?edgeInset:0),dp(c,12),vertical+(top?0:edgeInset));
  int r=dp(c,Prefs.p(c).getInt("radius",32));GradientDrawable bg=new GradientDrawable();bg.setColor(connected?surface(c):androidx.core.graphics.ColorUtils.blendARGB(surface(c),dark(c)?0xff9B454A:0xffF5B8B8,.16f));bg.setCornerRadii(top?new float[]{0,0,0,0,r,r,r,r}:new float[]{r,r,r,r,0,0,0,0});sheet.setBackground(bg);
  int statusInk=connected?accent(c):(dark(c)?0xffFFB4AB:0xff9C3434);int statusFill=connected?(dark(c)?0xff324b47:0xffD5E9E2):(dark(c)?0xff5B3034:0xffFAD9D6);
  FrameLayout drag=new FrameLayout(c);View line=new View(c);line.setBackground(shape(c,statusInk,3));FrameLayout.LayoutParams lineParams=new FrameLayout.LayoutParams(dp(c,32),dp(c,4),Gravity.CENTER);drag.addView(line,lineParams);sheet.addView(drag,new LinearLayout.LayoutParams(-1,dp(c,compact?16:22)));
  drag.setContentDescription("Dismiss popup");drag.setOnClickListener(v->close.run());
  TextView title=text(c,n+(preview?" preview":""),compact?18:22,false);title.setMaxLines(2);sheet.addView(title);gap(sheet,compact?3:6);
  TextView label=text(c,PopupPolicy.statusLabel(k,connected,off),14,true);label.setTextColor(statusInk);label.setPadding(dp(c,16),dp(c,6),dp(c,16),dp(c,6));if(!"Minimal".equals(Prefs.p(c).getString("popup_style","Expressive")))label.setBackground(shape(c,statusFill,28));sheet.addView(label,new LinearLayout.LayoutParams(-2,-2));gap(sheet,compact?3:5);
  ImageView im=new ImageView(c);im.setScaleType(ImageView.ScaleType.FIT_CENTER);im.setContentDescription(n);Bitmap b=Artwork.popupBitmap(c,k,address);if(b!=null){im.setImageBitmap(b);if(im.getDrawable() instanceof android.graphics.drawable.BitmapDrawable drawable)drawable.setFilterBitmap(true);}else im.setImageResource(android.R.drawable.stat_sys_data_bluetooth);sheet.addView(im,new LinearLayout.LayoutParams(-1,0,1f));gap(sheet,compact?3:5);
  if(PopupPolicy.showBattery(k,connected)){TextView bt=text(c,PopupPolicy.batteryLabel(battery),14,false);bt.setTag("battery");bt.setPadding(dp(c,15),dp(c,8),dp(c,15),dp(c,8));bt.setBackground(shape(c,dark(c)?0xff324b47:0xffD5E9E2,28));sheet.addView(bt,new LinearLayout.LayoutParams(-2,-2));}
  else {TextView done=text(c,PopupPolicy.footerLabel(k,connected),15,true);done.setOnClickListener(v->close.run());done.setMinHeight(dp(c,44));done.setPadding(dp(c,24),0,dp(c,24),0);sheet.addView(done,new LinearLayout.LayoutParams(-1,-2));}
  return sheet;
 }
 /** Whole-sheet drag interception: image, title, battery, and empty surface. */
 private static final class Sheet extends LinearLayout {
  final boolean top;final Runnable close,pause,resume;float downX,downY;boolean dragging;
  Sheet(Context c,boolean t,Runnable close,Runnable pause,Runnable resume){super(c);top=t;this.close=close;this.pause=pause;this.resume=resume;setClickable(true);}
  @Override public boolean dispatchTouchEvent(MotionEvent e){
   if(!isEnabled())return true;
   int action=e.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){animate().withEndAction(null).cancel();setTranslationY(0);downX=e.getRawX();downY=e.getRawY();dragging=false;pause.run();super.dispatchTouchEvent(e);return true;}
   float raw=e.getRawY()-downY;float delta=top?-raw:raw;
   if(action==MotionEvent.ACTION_MOVE){
    if(!dragging&&delta>ViewConfiguration.get(getContext()).getScaledTouchSlop()&&Math.abs(raw)>Math.abs(e.getRawX()-downX)){
     MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();animate().withEndAction(null).cancel();dragging=true;
    }
    if(dragging){setTranslationY((top?-1:1)*Math.max(0,Math.min(getHeight(),delta)));return true;}
   }
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
    if(dragging){dragging=false;if(action==MotionEvent.ACTION_UP&&PopupPolicy.shouldDismiss(delta,getHeight(),dp(getContext(),56))){close.run();}
     else if(Prefs.p(getContext()).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled())animate().translationY(0).setDuration(400).setInterpolator(new android.view.animation.PathInterpolator(.22f,1f,.36f,1f)).withEndAction(resume).start();
     else{setTranslationY(0);resume.run();}return true;
    }
    super.dispatchTouchEvent(e);resume.run();return true;
   }
   super.dispatchTouchEvent(e);return true;
  }
 }
}
