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
 private final Map<String,Long> last=new HashMap<>();
 private final ArrayDeque<Event> queue=new ArrayDeque<>();
 private final Handler handler=new Handler(Looper.getMainLooper());
 private View overlay; private Runnable timeout; private boolean registered;
 private record Event(String kind,String name,String address,boolean connected,boolean preview){}
 private static final String BATTERY="android.bluetooth.device.action.BATTERY_LEVEL_CHANGED";
 private final BroadcastReceiver receiver=new BroadcastReceiver(){
  @Override public void onReceive(Context c,Intent i){
   if(!Prefs.allowed(c))return;
   String action=i.getAction();
   if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)){
    if(i.getIntExtra(BluetoothAdapter.EXTRA_STATE,-1)==BluetoothAdapter.STATE_OFF){
     for(String address:new ArrayList<>(states.keySet()))states.put(address,"Disconnected");
     batteries.clear(); queue.clear(); dismiss();
    } return;
   }
   BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,BluetoothDevice.class); String k=Prefs.kind(c,d);
   if(k==null)return;
   String a; String n; try { a=d.getAddress(); n=d.getName(); } catch(SecurityException denied){return;} if(n==null)n=Prefs.title(k);
   if(BATTERY.equals(action)){int b=i.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL",-1); batteries.put(a,b);return;}
   boolean connected=BluetoothDevice.ACTION_ACL_CONNECTED.equals(action);
   if(!connected&&!BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action))return;
   String key=a+connected; long now=SystemClock.elapsedRealtime();
   Long old=last.put(key,now); if(old!=null&&now-old<1800)return;
   states.put(a,connected?"Connected":"Disconnected"); if(!connected)batteries.remove(a);
   if(connected||Prefs.p(c).getBoolean("disconnect",true))enqueue(new Event(k,n,a,connected,false));
  }
 };
 @Override public void onCreate(){
  super.onCreate(); if(!Prefs.allowed(this)){stopSelf();return;}
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("monitor","Device listener",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,"monitor").setSmallIcon(android.R.drawable.stat_sys_data_bluetooth).setContentTitle("Budrise Duo").setContentText("Bluetooth device listener active").setOngoing(true).setContentIntent(open).build();
  try{startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);}catch(RuntimeException e){stopSelf();return;}
  IntentFilter f=new IntentFilter(); f.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);f.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);f.addAction(BATTERY);
  registerReceiver(receiver,f,Context.RECEIVER_EXPORTED);registered=true;running=true;
 }
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(!running)return START_NOT_STICKY;
  if(i!=null&&"preview".equals(i.getAction())){String k=i.getStringExtra("kind");if(k!=null)enqueue(new Event(k,Prefs.title(k),"",true,true));}
  return Prefs.p(this).getBoolean("enabled",false)?START_STICKY:START_NOT_STICKY;
 }
 private void enqueue(Event e){if(!Settings.canDrawOverlays(this))return;if(queue.size()>=8)queue.removeFirst();queue.addLast(e);if(overlay==null)next();}
 private void next(){
  if(overlay!=null||queue.isEmpty()||!Settings.canDrawOverlays(this))return;
  Event e=queue.removeFirst();
  WindowManager wm=getSystemService(WindowManager.class);
  View card=Ui.popup(this,e.kind,e.name,e.connected,e.preview? -1:batteries.getOrDefault(e.address,-1),e.preview,this::dismiss);
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,android.graphics.PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.BOTTOM;lp.y=Ui.dp(this,48);
  try{wm.addView(card,lp);overlay=card;if(Prefs.p(this).getBoolean("motion",true)){card.setTranslationY(Ui.dp(this,100));card.setAlpha(0);card.animate().translationY(0).alpha(1).setDuration(240).start();}
   int seconds=Prefs.p(this).getInt("duration",5); if(seconds>0){timeout=this::dismiss;handler.postDelayed(timeout,seconds*1000L);}
  }catch(RuntimeException ignored){overlay=null;}
 }
 private void dismiss(){if(timeout!=null){handler.removeCallbacks(timeout);timeout=null;}if(overlay!=null){try{getSystemService(WindowManager.class).removeView(overlay);}catch(RuntimeException ignored){}overlay=null;}next();}
 @Override public void onDestroy(){queue.clear();dismiss();if(registered)unregisterReceiver(receiver);running=false;states.clear();batteries.clear();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
