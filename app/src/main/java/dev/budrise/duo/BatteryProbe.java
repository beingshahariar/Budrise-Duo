package dev.budrise.duo;
import android.bluetooth.*;
import android.content.Context;
import android.os.Handler;
import java.util.*;
import java.util.function.BiConsumer;

/** Read-only bounded discovery of every standard Battery Level characteristic. */
final class BatteryProbe {
 private static final UUID SERVICE=UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
 private static final UUID LEVEL=UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");
 private static final UUID DESCRIPTION=UUID.fromString("00002901-0000-1000-8000-00805f9b34fb");
 private final Context context;private final Handler handler;private final BiConsumer<String,BatteryParts> callback;
 private final Map<String,Read> active=new HashMap<>();
 private final Map<String,Long> auxiliaryUntil=new HashMap<>();
 BatteryProbe(Context c,Handler h,BiConsumer<String,BatteryParts> cb){context=c;handler=h;callback=cb;}
 boolean ownsAuxiliaryTransport(String address,int transport){Long until=auxiliaryUntil.get(address);return transport==BluetoothDevice.TRANSPORT_LE&&until!=null&&until>=android.os.SystemClock.elapsedRealtime();}
 void read(BluetoothDevice d,String address){
  if(active.containsKey(address)||!Prefs.allowed(context)||!Prefs.registered(context,address,"earbuds"))return;
  try{
   int type=d.getType();
   if(type!=BluetoothDevice.DEVICE_TYPE_LE&&type!=BluetoothDevice.DEVICE_TYPE_DUAL){
    callback.accept(address,new BatteryParts(-1,-1,-1,type==BluetoothDevice.DEVICE_TYPE_CLASSIC?"Classic Bluetooth; Android device reading only":"No LE type reported"));return;
   }
   Read r=new Read(address);active.put(address,r);if(type==BluetoothDevice.DEVICE_TYPE_DUAL)auxiliaryUntil.put(address,android.os.SystemClock.elapsedRealtime()+17000);
   r.gatt=d.connectGatt(context,false,r,BluetoothDevice.TRANSPORT_LE);
   if(r.gatt==null){r.finish("GATT unavailable");return;}handler.postDelayed(r.timeout,15000);
  }catch(SecurityException|IllegalArgumentException ex){Read r=active.get(address);if(r!=null)r.finish("GATT unavailable");}
 }
 void cancel(String address){Read r=active.remove(address);if(r!=null){handler.removeCallbacks(r.timeout);if(r.gatt!=null){try{r.gatt.close();}catch(SecurityException ignored){}}}}
 void cancelAll(){for(String a:new ArrayList<>(active.keySet()))cancel(a);auxiliaryUntil.clear();}
 private final class Read extends BluetoothGattCallback {
  final String address;BluetoothGatt gatt;final Runnable timeout;
  final ArrayDeque<BluetoothGattCharacteristic> pending=new ArrayDeque<>();
  final BatteryParts.Collector collector=new BatteryParts.Collector();
  BluetoothGattCharacteristic current;int side,discovered;
  Read(String a){address=a;timeout=()->finish("GATT timeout");}
  boolean alive(){return active.get(address)==this&&Prefs.allowed(context)&&Prefs.registered(context,address,"earbuds")&&"Connected".equals(Monitor.states.get(address));}
  void finish(String note){if(active.get(address)!=this)return;if(alive()){BatteryParts result=collector.result(note+" ("+discovered+" battery characteristics)");if(collector.count!=discovered||!note.equals("GATT complete"))result=new BatteryParts(-1,-1,-1,result.diagnostic+"; incomplete");callback.accept(address,result);}cancel(address);}
  void next(){
   if(!alive()){if(active.get(address)==this)cancel(address);return;}
   current=pending.pollFirst();side=0;
   if(current==null){finish("GATT complete");return;}
   try{
    BluetoothGattDescriptor desc=current.getDescriptor(DESCRIPTION);
    if(desc!=null&&gatt.readDescriptor(desc))return;
    readLevel();
   }catch(SecurityException e){finish("GATT permission lost");}
  }
  void readLevel(){try{if(!gatt.readCharacteristic(current)){collector.add(side,-1);next();}}catch(SecurityException e){finish("GATT permission lost");}}
  @Override public void onConnectionStateChange(BluetoothGatt g,int status,int state){handler.post(()->{
   if(active.get(address)!=this)return;if(!alive()||status!=BluetoothGatt.GATT_SUCCESS||state!=BluetoothProfile.STATE_CONNECTED){finish("GATT connection unavailable");return;}
   try{if(!g.discoverServices())finish("GATT discovery unavailable");}catch(SecurityException e){finish("GATT permission lost");}
  });}
  @Override public void onServicesDiscovered(BluetoothGatt g,int status){handler.post(()->{
   if(active.get(address)!=this)return;if(!alive()||status!=BluetoothGatt.GATT_SUCCESS){finish("GATT discovery failed");return;}
   for(BluetoothGattService service:g.getServices())if(SERVICE.equals(service.getUuid()))for(BluetoothGattCharacteristic ch:service.getCharacteristics())if(LEVEL.equals(ch.getUuid())&&(ch.getProperties()&BluetoothGattCharacteristic.PROPERTY_READ)!=0){discovered++;if(pending.size()<12)pending.add(ch);}
   next();
  });}
  @Override public void onDescriptorRead(BluetoothGatt g,BluetoothGattDescriptor descriptor,int status,byte[] value){
   byte[] copy=value==null?null:value.clone();handler.post(()->{if(!alive()||current==null||descriptor.getCharacteristic()!=current||!DESCRIPTION.equals(descriptor.getUuid()))return;side=status==BluetoothGatt.GATT_SUCCESS?BatteryParts.side(copy):0;readLevel();});
  }
  @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] data,int status){
   byte[] copy=data==null?null:data.clone();handler.post(()->{if(!alive()||ch!=current)return;collector.add(side,status==BluetoothGatt.GATT_SUCCESS?BatteryParts.decode(copy):-1);next();});
  }
 }
}