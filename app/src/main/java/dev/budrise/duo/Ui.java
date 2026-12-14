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
 static View popup(Context c,String k,String n,String address,boolean connected,int battery,boolean preview,boolean off,Runnable close,Runnable pause,Runnable resume){
  boolean top="Top".equals(Prefs.p(c).getString("position","Bottom"));Sheet sheet=new Sheet(c,top,close,pause,resume);sheet.setOrientation(LinearLayout.VERTICAL);sheet.setGravity(Gravity.CENTER_HORIZONTAL);sheet.setPadding(dp(c,22),dp(c,12),dp(c,22),dp(c,18));
  int r=dp(c,Prefs.p(c).getInt("radius",32));GradientDrawable bg=new GradientDrawable();bg.setColor(surface(c));bg.setCornerRadii(top?new float[]{0,0,0,0,r,r,r,r}:new float[]{r,r,r,r,0,0,0,0});sheet.setBackground(bg);
  FrameLayout drag=new FrameLayout(c);View line=new View(c);line.setBackground(shape(c,accent(c),3));FrameLayout.LayoutParams lineParams=new FrameLayout.LayoutParams(dp(c,32),dp(c,4),Gravity.CENTER);drag.addView(line,lineParams);sheet.addView(drag,new LinearLayout.LayoutParams(-1,dp(c,28)));
  drag.setContentDescription("Dismiss popup");drag.setOnClickListener(v->close.run());
  TextView title=text(c,n+(preview?" preview":""),22,false);title.setMaxLines(2);sheet.addView(title);gap(sheet,6);
  TextView label=text(c,off?"Bluetooth off":connected?"Connected":"Disconnected",14,true);label.setTextColor(accent(c));label.setPadding(dp(c,16),dp(c,6),dp(c,16),dp(c,6));if(!"Minimal".equals(Prefs.p(c).getString("popup_style","Expressive")))label.setBackground(shape(c,dark(c)?0xff324b47:0xffD5E9E2,28));sheet.addView(label,new LinearLayout.LayoutParams(-2,-2));gap(sheet,12);
  ImageView im=new ImageView(c);im.setScaleType(ImageView.ScaleType.FIT_CENTER);im.setContentDescription(n);Bitmap b=Artwork.bitmap(c,k,address);if(b!=null)im.setImageBitmap(b);else im.setImageResource(android.R.drawable.stat_sys_data_bluetooth);sheet.addView(im,new LinearLayout.LayoutParams(-1,0,1f));gap(sheet,12);
  if(connected&&"earbuds".equals(k)){TextView bt=text(c,battery>=0&&battery<=100?"Battery "+battery+"%":"Battery unavailable",14,false);bt.setTag("battery");bt.setPadding(dp(c,15),dp(c,8),dp(c,15),dp(c,8));bt.setBackground(shape(c,dark(c)?0xff324b47:0xffD5E9E2,28));sheet.addView(bt,new LinearLayout.LayoutParams(-2,-2));}
  else if(!connected) {TextView done=text(c,"Dismiss",15,true);done.setOnClickListener(v->close.run());done.setMinHeight(dp(c,44));sheet.addView(done);}
  return sheet;
 }
 /** Whole-sheet drag interception: image, title, battery, and empty surface. */
 private static final class Sheet extends LinearLayout {
  final boolean top;final Runnable close,pause,resume;float downX,downY;boolean dragging;
  Sheet(Context c,boolean t,Runnable close,Runnable pause,Runnable resume){super(c);top=t;this.close=close;this.pause=pause;this.resume=resume;setClickable(true);}
  @Override public boolean dispatchTouchEvent(MotionEvent e){
   if(!isEnabled())return true;
   int action=e.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();dragging=false;pause.run();super.dispatchTouchEvent(e);return true;}
   float raw=e.getRawY()-downY;float delta=top?-raw:raw;
   if(action==MotionEvent.ACTION_MOVE){
    if(!dragging&&delta>ViewConfiguration.get(getContext()).getScaledTouchSlop()&&Math.abs(raw)>Math.abs(e.getRawX()-downX)){
     MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();animate().withEndAction(null).cancel();dragging=true;
    }
    if(dragging){setTranslationY((top?-1:1)*Math.max(0,Math.min(getHeight(),delta)));return true;}
   }
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
    if(dragging){dragging=false;if(action==MotionEvent.ACTION_UP&&delta>Math.min(dp(getContext(),64),getHeight()*.22f)){close.run();}
     else if(Prefs.p(getContext()).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled())animate().translationY(0).setDuration(400).setInterpolator(new android.view.animation.PathInterpolator(.22f,1f,.36f,1f)).withEndAction(resume).start();
     else{setTranslationY(0);resume.run();}return true;
    }
    super.dispatchTouchEvent(e);resume.run();return true;
   }
   super.dispatchTouchEvent(e);return true;
  }
 }
}
