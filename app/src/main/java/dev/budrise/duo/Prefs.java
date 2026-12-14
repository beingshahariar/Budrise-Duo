package dev.budrise.duo;
import android.content.*;
import android.bluetooth.*;
import android.content.pm.PackageManager;
import android.Manifest;
final class Prefs {
 static SharedPreferences p(Context c){return c.getSharedPreferences("pairaura",0);}
 static boolean allowed(Context c){return c.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;}
 static String key(String address){return "kind_"+address;}
 static String selectedKind(String value){return "earbuds".equals(value)||"watch".equals(value)||"other".equals(value)?value:null;}
 static String kind(Context c,BluetoothDevice d){
  if(d==null||!allowed(c))return null;
  try {if(d.getBondState()!=BluetoothDevice.BOND_BONDED)return null;return selectedKind(p(c).getString(key(d.getAddress()),null));}catch(SecurityException ignored){return null;}
 }
 static boolean registered(Context c,String address,String kind){return address!=null&&kind.equals(selectedKind(p(c).getString(key(address),null)));}
 static String title(String k){return "watch".equals(k)?"IMIKI HOLO 2":"earbuds".equals(k)?"ICE PRIME":"Bluetooth device";}
 static String battery(int value){return value>=0&&value<=100?value+"%":"Battery unavailable";}
}
