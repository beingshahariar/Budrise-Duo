package dev.budrise.duo;
import android.content.*;
import android.bluetooth.*;
import android.content.pm.PackageManager;
import android.Manifest;
import java.util.Locale;
final class Prefs {
 static SharedPreferences p(Context c){return c.getSharedPreferences("duo",0);}
 static boolean allowed(Context c){return c.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;}
 static String kind(Context c,BluetoothDevice d){
  if(d==null||!allowed(c))return null;
  try {String a=d.getAddress(); String custom=p(c).getString("kind_"+a,""); if(!custom.isEmpty()) return custom.equals("ignore")?null:custom;
   String n=d.getName(); if(n==null)return null; return kindFromName(n);
  } catch(SecurityException ignored){} return null;
 }
 static String kindFromName(String n){if(n==null)return null;n=n.toLowerCase(Locale.ROOT);if(n.contains("ice prime"))return "earbuds";if(n.contains("imiki")||n.contains("holo 2"))return "watch";return null;}
 static String title(String k){return "watch".equals(k)?"IMIKI HOLO 2":"ICE PRIME";}
 static String battery(int value){return value>=0&&value<=100?value+"%":"Battery unavailable";}
}
