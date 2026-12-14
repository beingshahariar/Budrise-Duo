package dev.budrise.duo;
import android.bluetooth.*;
import android.content.Context;
import android.os.Handler;
import java.util.*;
import java.util.function.BiConsumer;

/** Bounded optional read of standard BLE Battery Service for selected connected earbuds only. */
final class BatteryProbe {
 private static final UUID SERVICE=UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
 private static final UUID LEVEL=UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");
 private final Context context;private final Handler handler;private final BiConsumer<String,Integer> callback;
 private final Map<String,Read> active=new HashMap<>();
 private final Map<String,Long> auxiliaryUntil=new HashMap<>();
 BatteryProbe(Context c,Handler h,BiConsumer<String,Integer> cb){context=c;handler=h;callback=cb;}
 boolean ownsAuxiliaryTransport(String address,int transport){Long until=auxiliaryUntil.get(address);return transport==BluetoothDevice.TRANSPORT_LE&&until!=null&&until>=android.os.SystemClock.elapsedRealtime();}
 void read(BluetoothDevice d,String address){
  if(active.containsKey(address)||!Prefs.allowed(context)||!Prefs.registered(context,address,"earbuds"))return;
  try{
   int type=d.getType();if(type!=BluetoothDevice.DEVICE_TYPE_LE&&type!=BluetoothDevice.DEVICE_TYPE_DUAL)return;
   Read r=new Read(address);active.put(address,r);if(type==BluetoothDevice.DEVICE_TYPE_DUAL)auxiliaryUntil.put(address,android.os.SystemClock.elapsedRealtime()+8500);
   r.gatt=d.connectGatt(context,false,r,BluetoothDevice.TRANSPORT_LE);
   if(r.gatt==null){cancel(address);return;}handler.postDelayed(r.timeout,6500);
  }catch(SecurityException|IllegalArgumentException ex){cancel(address);}
 }
 void cancel(String address){Read r=active.remove(address);if(r!=null){handler.removeCallbacks(r.timeout);if(r.gatt!=null){try{r.gatt.close();}catch(SecurityException ignored){}}}}
 void cancelAll(){for(String a:new ArrayList<>(active.keySet()))cancel(a);auxiliaryUntil.clear();}
 private final class Read extends BluetoothGattCallback {
  final String address;BluetoothGatt gatt;final Runnable timeout;
  Read(String a){address=a;timeout=()->cancel(address);}
  boolean alive(){return active.get(address)==this&&Prefs.allowed(context)&&Prefs.registered(context,address,"earbuds")&&"Connected".equals(Monitor.states.get(address));}
  @Override public void onConnectionStateChange(BluetoothGatt g,int status,int state){handler.post(()->{if(!alive()||status!=BluetoothGatt.GATT_SUCCESS||state!=BluetoothProfile.STATE_CONNECTED){if(active.get(address)==this)cancel(address);return;}try{if(!g.discoverServices())cancel(address);}catch(SecurityException e){cancel(address);}});}
  @Override public void onServicesDiscovered(BluetoothGatt g,int status){handler.post(()->{if(!alive()||status!=BluetoothGatt.GATT_SUCCESS){if(active.get(address)==this)cancel(address);return;}try{BluetoothGattService s=g.getService(SERVICE);BluetoothGattCharacteristic ch=s==null?null:s.getCharacteristic(LEVEL);if(ch==null||(ch.getProperties()&BluetoothGattCharacteristic.PROPERTY_READ)==0||!g.readCharacteristic(ch))cancel(address);}catch(SecurityException e){cancel(address);}});}
  @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] data,int status){byte[] copy=data.clone();handler.post(()->{if(active.get(address)!=this)return;if(alive()&&LEVEL.equals(ch.getUuid())&&status==BluetoothGatt.GATT_SUCCESS&&copy.length>0){int n=copy[0]&255;if(n<=100)callback.accept(address,n);}cancel(address);});}
 }
}
