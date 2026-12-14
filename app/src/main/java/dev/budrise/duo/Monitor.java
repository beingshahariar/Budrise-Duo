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
 static final Map<String,String> states=new HashMap<>();
 
 private final Map<String,String> names=new HashMap<>();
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
     batteries.clear();queue.clear();dismiss();for(Event e:alerts)enqueue(e);
    } return;
   }
   BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,BluetoothDevice.class); String k=Prefs.kind(c,d);
   if(k==null)return;
   String a; String n; try { a=d.getAddress(); n=d.getName(); } catch(SecurityException denied){return;} if(n==null)n=Prefs.title(k);names.put(a,n);
   if(BATTERY.equals(action)){int b=i.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL",-1); batteries.put(a,b);if(visibleEvent!=null&&visibleEvent.address.equals(a)&&visibleEvent.connected&&overlay!=null){android.widget.TextView batteryView=overlay.findViewWithTag("battery");if(batteryView!=null)batteryView.setText(Prefs.battery(b));}return;}
   boolean connected=BluetoothDevice.ACTION_ACL_CONNECTED.equals(action);
   if(!connected&&!BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action))return;
   String current=states.get(a); if((connected?"Connected":"Disconnected").equals(current))return;
   
   states.put(a,connected?"Connected":"Disconnected"); if(!connected)batteries.remove(a);
   if((connected||Prefs.p(c).getBoolean("disconnect",true))&&Prefs.p(c).getBoolean("popup_"+a,true))enqueue(new Event(k,n,a,connected,false,false));
  }
 };
 @Override public void onCreate(){
  super.onCreate(); if(!Prefs.allowed(this)){stopSelf();return;}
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
 private boolean eligible(Event e){return e.preview||Prefs.allowed(this)&&Prefs.registered(this,e.address,e.kind)&&Prefs.p(this).getBoolean("popup_"+e.address,true)&&(e.off?Prefs.p(this).getBoolean("bluetooth_off",true):e.connected||Prefs.p(this).getBoolean("disconnect",true));}
 private void enqueue(Event e){if(destroyed||!eligible(e)||!Settings.canDrawOverlays(this))return;if(queue.size()>=8)queue.removeFirst();queue.addLast(e);if(overlay==null)next();}
 private void next(){
  if(destroyed||overlay!=null||!Settings.canDrawOverlays(this))return;
  while(!queue.isEmpty()&&!eligible(queue.peekFirst()))queue.removeFirst(); if(queue.isEmpty())return;
  Event e=queue.removeFirst();
  WindowManager wm=getSystemService(WindowManager.class);
  View card=Ui.popup(this,e.kind,e.name,e.address,e.connected,e.preview? -1:batteries.getOrDefault(e.address,-1),e.preview,e.off,this::dismiss);
  WindowMetrics metrics=wm.getCurrentWindowMetrics();android.graphics.Insets bars=metrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
  int usable=metrics.getBounds().height()-bars.top-bars.bottom;
  int percent=Math.max(35,Math.min(75,Prefs.p(this).getInt("height",50)));
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,Math.max(1,usable*percent/100),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT);
  boolean top="Top".equals(Prefs.p(this).getString("position","Bottom"));lp.gravity=top?Gravity.TOP:Gravity.BOTTOM;lp.y=0;
  try{
   boolean motion=Prefs.p(this).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled();
   if(motion){card.setTranslationY(top?-lp.height:lp.height);card.setAlpha(1);}
   wm.addView(card,lp);overlay=card;visibleEvent=e;
   card.post(()->{if(overlay!=card||exiting||destroyed)return;
    if(motion){card.setTranslationY(top?-lp.height:lp.height);card.animate().translationY(0).setInterpolator(new android.view.animation.PathInterpolator(.22f,1f,.36f,1f)).setDuration(550).withEndAction(()->scheduleDismiss(card)).start();}
    else scheduleDismiss(card);
   });
  }catch(RuntimeException ignored){overlay=null;visibleEvent=null;handler.post(this::next);}
 }
 private void scheduleDismiss(View card){if(overlay!=card||exiting||destroyed)return;int seconds=Prefs.p(this).getInt("duration",5);if(seconds>0){timeout=this::dismiss;handler.postDelayed(timeout,seconds*1000L);}}
 private void dismiss(){if(timeout!=null){handler.removeCallbacks(timeout);timeout=null;}View card=overlay;if(card==null){next();return;}if(exiting)return;exiting=true;
  card.animate().withEndAction(null).cancel();
  if(!destroyed&&Prefs.p(this).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled()){
   card.animate().translationY("Top".equals(Prefs.p(this).getString("position","Bottom"))?-card.getHeight():card.getHeight()).setInterpolator(new android.view.animation.PathInterpolator(.4f,0f,.2f,1f)).setDuration(450).withEndAction(()->remove(card)).start();
  }else remove(card);
 }
 private void remove(View card){if(overlay!=card)return;try{getSystemService(WindowManager.class).removeViewImmediate(card);}catch(RuntimeException ignored){}overlay=null;visibleEvent=null;exiting=false;next();}
 @Override public void onDestroy(){destroyed=true;queue.clear();handler.removeCallbacksAndMessages(null);if(overlay!=null){overlay.animate().withEndAction(null).cancel();remove(overlay);}Prefs.p(this).unregisterOnSharedPreferenceChangeListener(changes);if(registered)unregisterReceiver(receiver);running=false;states.clear();batteries.clear();names.clear();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
