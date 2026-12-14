package dev.budrise.duo;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.io.*;
final class Ui {
 static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static boolean dark(Context c){String m=Prefs.p(c).getString("theme","System");return m.equals("Dark")||m.equals("AMOLED")||(m.equals("System")&&(c.getResources().getConfiguration().uiMode&48)==32);}
 static int bg(Context c){return Color.parseColor(dark(c)?(Prefs.p(c).getString("theme","").equals("AMOLED")?"#000000":"#111927"):"#F4F6FC");}
 static int surface(Context c){if(Prefs.p(c).getBoolean("dynamic",false))return c.getColor(dark(c)?android.R.color.system_neutral1_800:android.R.color.system_neutral1_100);return Color.parseColor(dark(c)?"#2B3045":"#EEE7F8");}
 static int ink(Context c){return Color.parseColor(dark(c)?"#EDF3FF":"#19283E");}
 static int accent(Context c){return Color.parseColor(dark(c)?"#83E6C1":"#21664F");}
 static GradientDrawable shape(int color,int r,Context c){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,r));return d;}
 static LinearLayout col(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 static TextView text(Context c,String s,int sp,boolean bold){TextView t=new TextView(c);t.setText(s);t.setTextSize(sp);t.setTextColor(ink(c));if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 static void gap(LinearLayout l,int h){View v=new View(l.getContext());l.addView(v,new LinearLayout.LayoutParams(1,dp(l.getContext(),h)));}
 static TextView action(Context c,String s,Runnable run){TextView t=text(c,s,16,true);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(c,48));t.setBackground(shape(Prefs.p(c).getBoolean("dynamic",false)?c.getColor(android.R.color.system_accent1_200):Color.parseColor("#C8B9F4"),28,c));t.setTextColor(Color.parseColor("#19283E"));t.setOnClickListener(v->run.run());return t;}
 static LinearLayout card(Context c){LinearLayout l=col(c);l.setPadding(dp(c,18),dp(c,16),dp(c,18),dp(c,16));l.setBackground(shape(surface(c),26,c));return l;}
 static ImageView art(Context c,String k,int h){ImageView im=new ImageView(c);im.setAdjustViewBounds(true);im.setScaleType(ImageView.ScaleType.FIT_CENTER);im.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(c,h)));im.setContentDescription(Prefs.title(k));if("other".equals(k)){im.setImageResource(android.R.drawable.stat_sys_data_bluetooth);return im;}String f=k+".png";try(InputStream in=Artwork.open(c,f)){im.setImageBitmap(BitmapFactory.decodeStream(in));}catch(IOException e){im.setContentDescription("Original device artwork not available");}return im;}
 static View popup(Context c,String k,String n,boolean connected,int battery,boolean preview,Runnable close){LinearLayout outside=col(c);outside.setPadding(dp(c,14),0,dp(c,14),0);LinearLayout box=card(c);box.setBackground(shape(bg(c),30,c));View handle=new View(c);handle.setBackground(shape(accent(c),3,c));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(dp(c,36),dp(c,4));hp.gravity=Gravity.CENTER;box.addView(handle,hp);gap(box,12);TextView label=text(c,preview?"PREVIEW":connected?"● Connected":"Disconnected",14,true);label.setTextColor(accent(c));label.setGravity(Gravity.CENTER);box.addView(label);gap(box,8);TextView title=text(c,n,24,true);title.setGravity(Gravity.CENTER);box.addView(title);box.addView(art(c,k,150));TextView bt=text(c,Prefs.battery(battery),16,false);bt.setGravity(Gravity.CENTER);box.addView(bt);gap(box,16);box.addView(action(c,"Done",close));outside.addView(box);handle.setContentDescription("Dismiss popup");handle.setOnClickListener(v->close.run());handle.setOnTouchListener(new View.OnTouchListener(){float start;public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==android.view.MotionEvent.ACTION_DOWN){start=e.getRawY();return true;}if(e.getAction()==android.view.MotionEvent.ACTION_UP){if(e.getRawY()-start>dp(c,48))close.run();else v.performClick();return true;}return true;}});return outside;}
}
