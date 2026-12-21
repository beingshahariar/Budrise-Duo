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
 static final Map<String,Long> freshReports=new HashMap<>();
 static String partsLabel(Context c,String address,boolean preview){
  if(preview&&address.isEmpty())return BatteryParts.label(-1,-1,-1,null,null);
  BatteryParts b=parts.get(address);boolean connected="Connected".equals(states.get(address));
  return BatteryParts.label(connected?batteries.getOrDefault(address,-1):-1,connected&&b!=null?b.left:-1,connected&&b!=null?b.right:-1,Prefs.soloLabel(c,address,"left"),Prefs.soloLabel(c,address,"right"));
 }
 static boolean captureSolo(Context c,String address,String side){
  if(!Prefs.registered(c,address,"earbuds")||!"Connected".equals(states.get(address)))return false;
  Long t=freshReports.get(address);int v=batteries.getOrDefault(address,-1);
  if(t==null||android.os.SystemClock.elapsedRealtime()-t>120000||!BatteryParts.valid(v))return false;
  Prefs.saveSolo(c,address,side,v);return true;
 }
 static void clearReadings(String address){batteries.remove(address);parts.remove(address);freshReports.remove(address);}
 static final Map<String,String> states=new HashMap<>();
 
 private final Map<String,String> names=new HashMap<>();
 private BatteryProbe probe;
 private final ArrayDeque<Event> queue=new ArrayDeque<>();
 private final Handler handler=new Handler(Looper.getMainLooper());
 private View overlay; private Event visibleEvent; private Runnable timeout; private boolean registered, exiting, destroyed; private final SharedPreferences.OnSharedPreferenceChangeListener changes=(p,key)->{if(key!=null&&(key.startsWith("kind_")||key.startsWith("popup_")))handler.post(()->{queue.removeIf(e->!eligible(e));if(visibleEvent!=null&&!eligible(visibleEvent))dismiss();});};
 private record Event(String kind,String name,String address,boolean connected,boolean preview,boolean off){}
 private static final String BATTERY="android.bluetooth.device.action.BATTERY_LEVEL_CHANGED";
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
     batteries.clear();parts.clear();freshReports.clear();if(probe!=null)probe.cancelAll();queue.removeIf(e->!e.preview&&e.connected);if(visibleEvent!=null&&!visibleEvent.preview&&visibleEvent.connected)dismiss();for(Event e:alerts)enqueue(e);
    } return;
   }
   BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,BluetoothDevice.class); String k=Prefs.kind(c,d);
   if(k==null)return;
   String a; String n; try { a=d.getAddress(); n=d.getName(); } catch(SecurityException denied){return;} if(n==null)n=Prefs.title(k);names.put(a,n);
   if(BATTERY.equals(action)){if("earbuds".equals(k)){int b=i.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL",-1);if(b>=0&&b<=100){battery(a,b);}}return;}
   boolean connected=BluetoothDevice.ACTION_ACL_CONNECTED.equals(action);
   if(!connected&&!BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action))return;
   int transport=i.getIntExtra("android.bluetooth.device.extra.TRANSPORT",0);
   if("earbuds".equals(k)&&probe!=null&&probe.ownsAuxiliaryTransport(a,transport))return;
   String current=states.get(a); if((connected?"Connected":"Disconnected").equals(current))return;
   
   states.put(a,connected?"Connected":"Disconnected"); if(!connected){if(probe!=null)probe.cancel(a);clearReadings(a);}else if("earbuds".equals(k)&&probe!=null){handler.postDelayed(()->{if(!destroyed&&"Connected".equals(states.get(a))&&Prefs.registered(Monitor.this,a,"earbuds") )probe.read(d,a);},1200); }
   if((connected||Prefs.p(c).getBoolean("disconnect",true))&&Prefs.p(c).getBoolean("popup_"+a,true))enqueue(new Event(k,n,a,connected,false,false));
  }
 };
 @Override public void onCreate(){
  super.onCreate(); if(!Prefs.allowed(this)){stopSelf();return;}
  probe=new BatteryProbe(this,handler,this::partsFound);
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("monitor","Device listener",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,AuraActivity.class),PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,"monitor").setSmallIcon(android.R.drawable.stat_sys_data_bluetooth).setContentTitle("PairAura").setContentText("Bluetooth device listener active").setOngoing(true).setContentIntent(open).build();
  try{startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);}catch(RuntimeException e){stopSelf();return;}
  IntentFilter f=new IntentFilter(); f.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);f.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);f.addAction(BATTERY);
  registerReceiver(receiver,f,Context.RECEIVER_EXPORTED);registered=true;Prefs.p(this).registerOnSharedPreferenceChangeListener(changes);running=true;
 }
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(!running)return START_NOT_STICKY;
  if(i!=null&&"preview".equals(i.getAction())){String k=i.getStringExtra("kind");if(k!=null)enqueue(new Event(k,Prefs.title(k),i.getStringExtra("address")==null?"":i.getStringExtra("address"),i.getBooleanExtra("connected",true),true,false));}
  return Prefs.p(this).getBoolean("enabled",false)?START_STICKY:START_NOT_STICKY;
 }
 private void battery(String address,int value){
  if(destroyed||value<0||value>100||!Prefs.registered(this,address,"earbuds"))return;
  if("Disconnected".equals(states.get(address)))return;
  batteries.put(address,value);freshReports.put(address,android.os.SystemClock.elapsedRealtime());refreshBattery(address);
 }
 private void partsFound(String address,BatteryParts value){
  if(destroyed||!Prefs.registered(this,address,"earbuds")||!"Connected".equals(states.get(address)))return;
  parts.put(address,value);
  if(!batteries.containsKey(address)&&BatteryParts.valid(value.overall))battery(address,value.overall);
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
 @Override public void onDestroy(){destroyed=true;queue.clear();if(probe!=null)probe.cancelAll();handler.removeCallbacksAndMessages(null);if(overlay!=null){overlay.animate().withEndAction(null).cancel();remove(overlay);}Prefs.p(this).unregisterOnSharedPreferenceChangeListener(changes);if(registered)unregisterReceiver(receiver);running=false;states.clear();batteries.clear();parts.clear();freshReports.clear();names.clear();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
