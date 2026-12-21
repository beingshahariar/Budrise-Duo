package dev.budrise.duo;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import java.util.*;

public class Monitor extends Service {
 static volatile boolean running=false;
 static final Map<String,Integer> batteries=new HashMap<>();
 static final Map<String,BatteryParts> parts=new HashMap<>();
 static final Map<String,Long> freshReports=new HashMap<>(),connectedSince=new HashMap<>();
 static final Map<String,String> reportSources=new HashMap<>();
 private record PendingBattery(int value,String source,long time){}
 private static final Map<String,PendingBattery> pendingReports=new HashMap<>();
 static String partsLabel(Context c,String address,boolean preview){
  if(preview&&address.isEmpty())return BatteryParts.label(-1,-1,-1,null,null);
  BatteryParts b=parts.get(address);boolean connected="Connected".equals(states.get(address));
  return BatteryParts.label(connected?batteries.getOrDefault(address,-1):-1,connected&&b!=null?b.left:-1,connected&&b!=null?b.right:-1,Prefs.soloLabel(c,address,"left"),Prefs.soloLabel(c,address,"right"));
 }
 static int soloReading(Context c,String address,long started){
  if(!running||!Prefs.registered(c,address,"earbuds")||!"Connected".equals(states.get(address)))return -1;
  int value=batteries.getOrDefault(address,-1);
  return BatteryParts.valid(value)&&HfpBattery.freshSolo(started,connectedSince.getOrDefault(address,-1L),freshReports.getOrDefault(address,-1L),SystemClock.elapsedRealtime())?value:-1;
 }
 static boolean captureSolo(Context c,String address,String side,long started){
  int value=soloReading(c,address,started);
  if(!BatteryParts.valid(value)||!("left".equals(side)||"right".equals(side)))return false;
  Prefs.saveSolo(c,address,side,value);return true;
 }
 static String diagnostic(String address){
  BatteryParts b=parts.get(address);String source=reportSources.get(address);
  String detail=b==null?"Reconnect earbuds with listener active to check battery support":b.diagnostic;
  return source==null?detail:"Device source: "+source+"; no side identity. "+detail;
 }
 static void clearReadings(String address){batteries.remove(address);parts.remove(address);freshReports.remove(address);connectedSince.remove(address);reportSources.remove(address);pendingReports.remove(address);}
 static String soloStatus(String address,long started){
  if(!running)return "Listener is paused.";
  if(!"Connected".equals(states.get(address)))return "Waiting for connection.";
  if(connectedSince.getOrDefault(address,-1L)<started)return "Connected, but no new connection observed since the check began.";
  return "New connection detected. Waiting for a battery report.";
 }
 static final Map<String,String> states=new HashMap<>();
 
 private final Map<String,String> names=new HashMap<>();
 private BatteryProbe probe;
 private final ArrayDeque<Event> queue=new ArrayDeque<>();
 private final Handler handler=new Handler(Looper.getMainLooper());
 private View overlay; private Event visibleEvent; private Runnable timeout; private boolean registered, vendorRegistered, exiting, destroyed; private final SharedPreferences.OnSharedPreferenceChangeListener changes=(p,key)->{if(key!=null&&(key.startsWith("kind_")||key.startsWith("popup_")))handler.post(()->{queue.removeIf(e->!eligible(e));if(visibleEvent!=null&&!eligible(visibleEvent))dismiss();});};
 private record Event(String kind,String name,String address,boolean connected,boolean preview,boolean off){}
 private static final String BATTERY="android.bluetooth.device.action.BATTERY_LEVEL_CHANGED";
 private static final String APPLE_CATEGORY=BluetoothHeadset.VENDOR_SPECIFIC_HEADSET_EVENT_COMPANY_ID_CATEGORY+".76";
 private final BroadcastReceiver vendorReceiver=new BroadcastReceiver(){
  @Override public void onReceive(Context c,Intent i){
   if(!Prefs.allowed(c)||!BluetoothHeadset.ACTION_VENDOR_SPECIFIC_HEADSET_EVENT.equals(i.getAction())||!i.hasCategory(APPLE_CATEGORY))return;
   try{
    BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,BluetoothDevice.class);
    if(!"earbuds".equals(Prefs.kind(c,d)))return;
    if(i.getIntExtra(BluetoothHeadset.EXTRA_VENDOR_SPECIFIC_HEADSET_EVENT_CMD_TYPE,-1)!=BluetoothHeadset.AT_CMD_TYPE_SET)return;
    Object[] args=i.getSerializableExtra(BluetoothHeadset.EXTRA_VENDOR_SPECIFIC_HEADSET_EVENT_ARGS,Object[].class);
    if(args==null)args=i.getStringArrayExtra(BluetoothHeadset.EXTRA_VENDOR_SPECIFIC_HEADSET_EVENT_ARGS);
    int value=HfpBattery.decode(i.getStringExtra(BluetoothHeadset.EXTRA_VENDOR_SPECIFIC_HEADSET_EVENT_CMD),args);
    if(BatteryParts.valid(value))battery(d.getAddress(),value,HfpBattery.SOURCE);
   }catch(RuntimeException ignored){/* malformed or inaccessible broadcast */}
  }
 };
 private final BroadcastReceiver receiver=new BroadcastReceiver(){
  @Override public void onReceive(Context c,Intent i){
   if(!Prefs.allowed(c))return;
   String action=i.getAction();
   if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)){
    if(i.getIntExtra(BluetoothAdapter.EXTRA_STATE,-1)==BluetoothAdapter.STATE_OFF){
     ArrayList<Event> alerts=new ArrayList<>();
     for(String address:new ArrayList<>(states.keySet())){
      String k=Prefs.selectedKind(Prefs.p(c).getString(Prefs.key(address),null));
      if(k!=null&&"Connected".equals(states.get(address))&&Prefs.p(c).getBoolean("bluetooth_off",true)){
       String name=names.getOrDefault(address,Prefs.title(k));alerts.add(new Event(k,name,address,false,false,true));
      }
      states.put(address,"Disconnected");
     }
     batteries.clear();parts.clear();freshReports.clear();connectedSince.clear();reportSources.clear();pendingReports.clear();if(probe!=null)probe.cancelAll();queue.removeIf(e->!e.preview&&e.connected);if(visibleEvent!=null&&!visibleEvent.preview&&visibleEvent.connected)dismiss();for(Event e:alerts)enqueue(e);
    } return;
   }
   BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,BluetoothDevice.class); String k=Prefs.kind(c,d);
   if(k==null)return;
   String a; String n; try { a=d.getAddress(); n=d.getName(); } catch(SecurityException denied){return;} if(n==null)n=Prefs.title(k);names.put(a,n);
   if(BATTERY.equals(action)){if("earbuds".equals(k)){int b=i.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL",-1);if(b>=0&&b<=100){battery(a,b,"Android battery broadcast");}else if(b==-1){batteries.remove(a);freshReports.remove(a);reportSources.remove(a);pendingReports.remove(a);refreshBattery(a);}}return;}
   if(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED.equals(action)){
    if(!"earbuds".equals(k))return;
    int profile=i.getIntExtra(BluetoothProfile.EXTRA_STATE,-1);
    if(profile==BluetoothProfile.STATE_DISCONNECTED){
     // The media link may remain connected, but battery evidence from the old HFP link is invalid.
     if(probe!=null)probe.cancel(a);clearReadings(a);refreshBattery(a);
    }else if(profile==BluetoothProfile.STATE_CONNECTED){
     if(!"Connected".equals(states.get(a)))linkChanged(d,a,n,k,true);
     else if(!connectedSince.containsKey(a)){startBatteryConnection(d,a);}
    }
    return;
   }
   boolean connected=BluetoothDevice.ACTION_ACL_CONNECTED.equals(action);
   if(!connected&&!BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action))return;
   int transport=i.getIntExtra("android.bluetooth.device.extra.TRANSPORT",0);
   if("earbuds".equals(k)&&probe!=null&&probe.ownsAuxiliaryTransport(a,transport))return;
   linkChanged(d,a,n,k,connected);
  }
 };
 private void linkChanged(BluetoothDevice d,String a,String n,String k,boolean connected){
  String current=states.get(a);
  if((connected?"Connected":"Disconnected").equals(current)){
   if(!connected)clearReadings(a);
   else if("earbuds".equals(k)&&!connectedSince.containsKey(a))startBatteryConnection(d,a);
   return;
  }
  states.put(a,connected?"Connected":"Disconnected");
  if(!connected){if(probe!=null)probe.cancel(a);clearReadings(a);}
  else if("earbuds".equals(k))startBatteryConnection(d,a);
  if((connected||Prefs.p(this).getBoolean("disconnect",true))&&Prefs.p(this).getBoolean("popup_"+a,true))enqueue(new Event(k,n,a,connected,false,false));
 }
 private void startBatteryConnection(BluetoothDevice d,String address){
  PendingBattery pending=pendingReports.get(address);
  clearReadings(address);
  long now=SystemClock.elapsedRealtime();connectedSince.put(address,now);
  if(pending!=null&&HfpBattery.nearConnection(pending.time(),now))applyBattery(address,pending.value(),pending.source(),pending.time());
  handler.postDelayed(()->{if(!destroyed&&probe!=null&&"Connected".equals(states.get(address))&&Prefs.registered(this,address,"earbuds")&&connectedSince.getOrDefault(address,-1L)==now)probe.read(d,address);},1200);
 }
 @Override public void onCreate(){
  super.onCreate(); if(!Prefs.allowed(this)){stopSelf();return;}
  probe=new BatteryProbe(this,handler,this::partsFound);
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("monitor","Device listener",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,AuraActivity.class),PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,"monitor").setSmallIcon(android.R.drawable.stat_sys_data_bluetooth).setContentTitle("PairAura").setContentText("Bluetooth device listener active").setOngoing(true).setContentIntent(open).build();
  try{startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);}catch(RuntimeException e){stopSelf();return;}
  IntentFilter f=new IntentFilter(); f.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);f.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);f.addAction(BATTERY);f.addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED);
  registerReceiver(receiver,f,Context.RECEIVER_EXPORTED);registered=true;
  IntentFilter vendor=new IntentFilter(BluetoothHeadset.ACTION_VENDOR_SPECIFIC_HEADSET_EVENT);vendor.addCategory(APPLE_CATEGORY);
  // Android 16/17 declares this action a protected system broadcast. Do not impose an extra sender permission.
  try{registerReceiver(vendorReceiver,vendor,Context.RECEIVER_EXPORTED);vendorRegistered=true;}catch(SecurityException ignored){/* system battery and GATT remain available */}
  Prefs.p(this).registerOnSharedPreferenceChangeListener(changes);running=true;
 }
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(!running)return START_NOT_STICKY;
  if(i!=null&&"preview".equals(i.getAction())){String k=i.getStringExtra("kind");if(k!=null)enqueue(new Event(k,Prefs.title(k),i.getStringExtra("address")==null?"":i.getStringExtra("address"),i.getBooleanExtra("connected",true),true,false));}
  return Prefs.p(this).getBoolean("enabled",false)?START_STICKY:START_NOT_STICKY;
 }
 private void battery(String address,int value,String source){
  if(destroyed||!BatteryParts.valid(value)||!Prefs.registered(this,address,"earbuds"))return;
  long now=SystemClock.elapsedRealtime();
  if(!"Connected".equals(states.get(address))||!connectedSince.containsKey(address)){
   // HFP/Android callbacks may arrive just before the connection-state broadcast.
   PendingBattery previous=pendingReports.get(address);
   if(previous==null||value!=previous.value()||!HfpBattery.SOURCE.equals(previous.source())||!source.equals("Android battery broadcast"))pendingReports.put(address,new PendingBattery(value,source,now));
   return;
  }
  applyBattery(address,value,source,now);
 }
 private void applyBattery(String address,int value,String source,long time){
  // A duplicate Android broadcast must not hide the directly observed vendor protocol.
  if(!"Android battery broadcast".equals(source)||!HfpBattery.SOURCE.equals(reportSources.get(address))||batteries.getOrDefault(address,-1)!=value)reportSources.put(address,source);
  batteries.put(address,value);freshReports.put(address,time);refreshBattery(address);
 }
 private void partsFound(String address,BatteryParts value){
  if(destroyed||!Prefs.registered(this,address,"earbuds")||!"Connected".equals(states.get(address)))return;
  parts.put(address,value);
  if(!batteries.containsKey(address)&&BatteryParts.valid(value.overall))battery(address,value.overall,"Standard GATT battery");
  refreshBattery(address);
 }
 private void refreshBattery(String address){
  if(visibleEvent!=null&&visibleEvent.address.equals(address)&&visibleEvent.connected&&"earbuds".equals(visibleEvent.kind)&&overlay!=null){android.widget.TextView b=overlay.findViewWithTag("battery");if(b!=null)b.setText(partsLabel(this,address,visibleEvent.preview));}
 }
 private boolean eligible(Event e){return e.preview||Prefs.allowed(this)&&Prefs.registered(this,e.address,e.kind)&&Prefs.p(this).getBoolean("popup_"+e.address,true)&&(e.off?Prefs.p(this).getBoolean("bluetooth_off",true):e.connected||Prefs.p(this).getBoolean("disconnect",true));}
 private void enqueue(Event e){if(destroyed||!eligible(e)||!Settings.canDrawOverlays(this))return;if(queue.size()>=8)queue.removeFirst();queue.addLast(e);if(overlay==null)next();}
 private void next(){
  if(destroyed||overlay!=null||!Settings.canDrawOverlays(this))return;
  while(!queue.isEmpty()&&!eligible(queue.peekFirst()))queue.removeFirst(); if(queue.isEmpty())return;
  Event e=queue.removeFirst();
  WindowManager wm=getSystemService(WindowManager.class);
  WindowMetrics metrics=wm.getCurrentWindowMetrics();android.graphics.Insets bars=metrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
  int usable=Math.max(1,metrics.getBounds().height()-bars.top-bars.bottom);
  int percent=PopupPolicy.heightPercent(Prefs.p(this).getInt("height",50));
  boolean top="Top".equals(Prefs.p(this).getString("position","Bottom"));
  int edgeInset=top?bars.top:bars.bottom;
  int height=PopupPolicy.windowHeight(usable,percent,edgeInset);
  View card=Ui.popup(this,e.kind,e.name,e.address,e.connected,partsLabel(this,e.address,e.preview),e.preview,e.off,top,edgeInset,usable*percent/100,this::dismiss,()->pauseDismiss(),()->{if(overlay!=null)scheduleDismiss(overlay);});
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,height,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,android.graphics.PixelFormat.TRANSLUCENT);
  // Let the surface extend behind the transparent navigation bar, but inset its interactive content.
  lp.setFitInsetsTypes(WindowInsets.Type.displayCutout()|(top?WindowInsets.Type.navigationBars():WindowInsets.Type.statusBars()));
  lp.gravity=top?Gravity.TOP:Gravity.BOTTOM;lp.y=0;
  card.setTag(Boolean.valueOf(top));
  try{
   boolean motion=Prefs.p(this).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled();
   if(motion){card.setTranslationY(top?-lp.height:lp.height);card.setAlpha(1);}
   wm.addView(card,lp);overlay=card;visibleEvent=e;
   card.setEnabled(false);card.post(()->{if(overlay!=card||exiting||destroyed)return;
    if(motion){card.setTranslationY(top?-lp.height:lp.height);card.animate().translationY(0).setInterpolator(new android.view.animation.PathInterpolator(.22f,1f,.36f,1f)).setDuration(550).withEndAction(()->{if(overlay==card&&!exiting){card.setEnabled(true);scheduleDismiss(card);}}).start();}
    else{card.setEnabled(true);scheduleDismiss(card);}
   });
  }catch(RuntimeException ignored){overlay=null;visibleEvent=null;handler.post(this::next);}
 }
 private void pauseDismiss(){if(timeout!=null){handler.removeCallbacks(timeout);timeout=null;}}
 private void scheduleDismiss(View card){pauseDismiss();if(overlay!=card||exiting||destroyed)return;int seconds=PopupPolicy.durationSeconds(Prefs.p(this).getInt("duration",4));if(seconds>0){timeout=this::dismiss;handler.postDelayed(timeout,seconds*1000L);}}
 private void dismiss(){if(timeout!=null){handler.removeCallbacks(timeout);timeout=null;}View card=overlay;if(card==null){next();return;}if(exiting)return;exiting=true;card.setEnabled(false);
  card.animate().withEndAction(null).cancel();
  if(!destroyed&&Prefs.p(this).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled()){
   card.animate().translationY(Boolean.TRUE.equals(card.getTag())?-card.getHeight():card.getHeight()).setInterpolator(new android.view.animation.PathInterpolator(.4f,0f,.2f,1f)).setDuration(450).withEndAction(()->remove(card)).start();
  }else remove(card);
 }
 private void remove(View card){if(overlay!=card)return;try{getSystemService(WindowManager.class).removeViewImmediate(card);}catch(RuntimeException ignored){}overlay=null;visibleEvent=null;exiting=false;next();}
 @Override public void onDestroy(){destroyed=true;queue.clear();if(probe!=null)probe.cancelAll();handler.removeCallbacksAndMessages(null);if(overlay!=null){overlay.animate().withEndAction(null).cancel();remove(overlay);}Prefs.p(this).unregisterOnSharedPreferenceChangeListener(changes);if(vendorRegistered)unregisterReceiver(vendorReceiver);if(registered)unregisterReceiver(receiver);running=false;states.clear();batteries.clear();parts.clear();freshReports.clear();connectedSince.clear();reportSources.clear();pendingReports.clear();names.clear();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
