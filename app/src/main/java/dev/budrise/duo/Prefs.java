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
 static String soloKey(String address,String side){return "solo_"+side+"_"+address;}
 static void saveSolo(Context c,String address,String side,int value){
  saveSolo(c,address,side,value,false);
 }
 static void saveSolo(Context c,String address,String side,int value,boolean manual){
  if(("left".equals(side)||"right".equals(side))&&BatteryParts.valid(value))p(c).edit().putInt(soloKey(address,side),value).putLong(soloKey(address,side)+"_time",System.currentTimeMillis()).putBoolean(soloKey(address,side)+"_manual",manual).apply();
 }
 static String soloLabel(Context c,String address,String side){
  int v=p(c).getInt(soloKey(address,side),-1);long t=p(c).getLong(soloKey(address,side)+"_time",0);
  if(!BatteryParts.valid(v)||t<=0)return null;
  long age=Math.max(0,(System.currentTimeMillis()-t)/60000);
  return v+"% ("+(p(c).getBoolean(soloKey(address,side)+"_manual",false)?"manual ":"solo ")+(age<1?"now":age<60?age+"m ago":age<1440?age/60+"h ago":age/1440+"d ago")+")";
 }
 static void clearSolo(Context c,String address){
  SharedPreferences.Editor e=p(c).edit();for(String side:new String[]{"left","right"})e.remove(soloKey(address,side)).remove(soloKey(address,side)+"_time").remove(soloKey(address,side)+"_manual");e.apply();
 }
 static String battery(int value){return value>=0&&value<=100?value+"%":"Battery unavailable";}
}
