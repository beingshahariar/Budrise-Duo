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
 static View popup(Context c,String k,String n,String address,boolean connected,int battery,boolean preview,boolean off,Runnable close){
  LinearLayout sheet=new LinearLayout(c);sheet.setOrientation(LinearLayout.VERTICAL);sheet.setGravity(Gravity.CENTER_HORIZONTAL);sheet.setPadding(dp(c,22),dp(c,12),dp(c,22),dp(c,18));
  int r=dp(c,Prefs.p(c).getInt("radius",32));GradientDrawable bg=new GradientDrawable();bg.setColor(surface(c));boolean top="Top".equals(Prefs.p(c).getString("position","Bottom"));bg.setCornerRadii(top?new float[]{0,0,0,0,r,r,r,r}:new float[]{r,r,r,r,0,0,0,0});sheet.setBackground(bg);
  FrameLayout drag=new FrameLayout(c);View line=new View(c);line.setBackground(shape(c,accent(c),3));FrameLayout.LayoutParams lineParams=new FrameLayout.LayoutParams(dp(c,32),dp(c,4),Gravity.CENTER);drag.addView(line,lineParams);sheet.addView(drag,new LinearLayout.LayoutParams(-1,dp(c,28)));
  drag.setContentDescription("Dismiss popup");drag.setOnClickListener(v->close.run());
  drag.setOnTouchListener(new View.OnTouchListener(){float start;boolean moved;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:start=e.getRawY();moved=false;return true;case MotionEvent.ACTION_MOVE:float offset=e.getRawY()-start;if(Math.abs(offset)>dp(c,8))moved=true;sheet.setTranslationY(top?Math.min(0,offset):Math.max(0,offset));return true;case MotionEvent.ACTION_UP:if((top?start-e.getRawY():e.getRawY()-start)>dp(c,42)){close.run();}else if(!moved)v.performClick();else sheet.animate().translationY(0).setDuration(400).setInterpolator(new android.view.animation.PathInterpolator(.22f,1f,.36f,1f)).start();return true;case MotionEvent.ACTION_CANCEL:sheet.animate().translationY(0).setDuration(200).start();return true;default:return true;}}});
  TextView title=text(c,n+(preview?" preview":""),22,false);title.setMaxLines(2);sheet.addView(title);gap(sheet,6);
  TextView label=text(c,off?"Bluetooth off":connected?"Connected":"Disconnected",14,true);label.setTextColor(accent(c));label.setPadding(dp(c,16),dp(c,6),dp(c,16),dp(c,6));label.setBackground(shape(c,dark(c)?0xff324b47:0xffD5E9E2,28));sheet.addView(label,new LinearLayout.LayoutParams(-2,-2));gap(sheet,12);
  ImageView im=new ImageView(c);im.setScaleType(ImageView.ScaleType.FIT_CENTER);im.setContentDescription(n);Bitmap b=Artwork.bitmap(c,k,address);if(b!=null)im.setImageBitmap(b);else im.setImageResource(android.R.drawable.stat_sys_data_bluetooth);sheet.addView(im,new LinearLayout.LayoutParams(-1,0,1f));gap(sheet,12);
  if(connected){TextView bt=text(c,Prefs.battery(battery),14,false);bt.setTag("battery");bt.setPadding(dp(c,15),dp(c,8),dp(c,15),dp(c,8));bt.setBackground(shape(c,dark(c)?0xff324b47:0xffD5E9E2,28));sheet.addView(bt,new LinearLayout.LayoutParams(-2,-2));}
  else {TextView done=text(c,"Dismiss",15,true);done.setOnClickListener(v->close.run());done.setMinHeight(dp(c,44));sheet.addView(done);}
  return sheet;
 }
}
