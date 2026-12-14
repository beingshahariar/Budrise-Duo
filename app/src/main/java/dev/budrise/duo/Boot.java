package dev.budrise.duo;
import android.content.*;
public class Boot extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())&&Prefs.allowed(c)&&Prefs.p(c).getBoolean("enabled",false)&&Prefs.p(c).getBoolean("boot",true)){
   try{c.startForegroundService(new Intent(c,Monitor.class));}catch(RuntimeException ignored){}
  }
 }
}
