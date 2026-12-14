package dev.budrise.duo;
import android.Manifest;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.*;

public class MainActivity extends AppCompatActivity {
 private LinearLayout page; private int tab=0; private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper()); private final Runnable refresh= new Runnable(){public void run(){if(tab==0)render();handler.postDelayed(this,4000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);render();}
 @Override public void onResume(){super.onResume();render();handler.postDelayed(refresh,4000);} @Override public void onPause(){handler.removeCallbacks(refresh);super.onPause();}
 private void render(){
  LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.bg(this));
  ViewCompat.setOnApplyWindowInsetsListener(root,(v,i)->{androidx.core.graphics.Insets x=i.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());v.setPadding(x.left,x.top,x.right,x.bottom);return i;});
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);page=Ui.col(this);page.setPadding(Ui.dp(this,20),Ui.dp(this,16),Ui.dp(this,20),Ui.dp(this,20));scroll.addView(page);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout nav=new LinearLayout(this);nav.setPadding(Ui.dp(this,10),Ui.dp(this,8),Ui.dp(this,10),Ui.dp(this,8));
  String[] tabs={"Home","Devices","Popups","Settings"};for(int j=0;j<tabs.length;j++){final int index=j;TextView a=Ui.text(this,tabs[j],15,true);a.setGravity(Gravity.CENTER);a.setMinHeight(Ui.dp(this,52));if(tab==j)a.setBackground(Ui.shape(Ui.surface(this),24,this));a.setOnClickListener(v->{tab=index;render();});nav.addView(a,new LinearLayout.LayoutParams(0,-2,1));}root.addView(nav);setContentView(root);
  page.addView(Ui.text(this,tab==0?"PairAura":tabs[tab],32,true));Ui.gap(page,8);
  if(tab==0)home();else if(tab==1)devicePage();else if(tab==2)popups();else settings();
 }
 private void add(LinearLayout v){Ui.gap(page,12);page.addView(v);}
 private void home(){
  page.addView(Ui.text(this,"Your devices · Offline",15,false));
  LinearLayout s=Ui.card(this);s.addView(Ui.text(this,Monitor.running?"● Device listener active":"Device listener paused",18,true));Ui.gap(s,10);s.addView(Ui.action(this,Monitor.running?"Stop listener":"Enable listener",()->{if(Monitor.running){Prefs.p(this).edit().putBoolean("enabled",false).apply();stopService(new Intent(this,Monitor.class));}else startMonitor();render();}));add(s);
  int count=0;
  for(BluetoothDevice dev:bonded()){try{String k=Prefs.kind(this,dev);if(k==null)continue;String address=dev.getAddress();LinearLayout d=Ui.card(this);d.addView(Ui.text(this,Objects.toString(dev.getName(),Prefs.title(k)),22,true));d.addView(Ui.art(this,k,130));d.addView(Ui.text(this,Monitor.states.getOrDefault(address,"Paired · connection not observed"),15,false));d.addView(Ui.text(this,Prefs.battery(Monitor.batteries.getOrDefault(address,-1)),15,false));add(d);count++;}catch(SecurityException ignored){}}
  if(count==0){LinearLayout empty=Ui.card(this);empty.addView(Ui.text(this,"No selected devices",22,true));empty.addView(Ui.text(this,"Only devices you explicitly add can show a popup.",16,false));add(empty);}
  Ui.gap(page,14);page.addView(Ui.action(this,"Select devices",()->{tab=1;render();}));Ui.gap(page,10);page.addView(Ui.action(this,"Open Bluetooth settings",()->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
 }
 private List<BluetoothDevice> bonded(){if(!Prefs.allowed(this))return Collections.emptyList();try{BluetoothAdapter a=getSystemService(BluetoothManager.class).getAdapter();return a==null?Collections.emptyList():new ArrayList<>(a.getBondedDevices());}catch(SecurityException denied){return Collections.emptyList();}}
 private void devicePage(){
  page.addView(Ui.text(this,"Only explicitly selected devices trigger popups.",16,false));Ui.gap(page,8);
  if(!Prefs.allowed(this)){page.addView(Ui.action(this,"Grant nearby devices",this::permission));return;}
  List<BluetoothDevice> ds=bonded();if(ds.isEmpty())page.addView(Ui.text(this,"Pair a device in Android Bluetooth settings first.",16,false));
  for(BluetoothDevice d:ds){try{String address=d.getAddress(), name=Objects.toString(d.getName(),"Unnamed device"), kind=Prefs.kind(this,d);LinearLayout c=Ui.card(this);c.addView(Ui.text(this,name,20,true));c.addView(Ui.text(this,kind==null?"Not selected — no popups":"Selected · "+kind,15,false));Ui.gap(c,8);c.addView(Ui.action(this,kind==null?"Add to PairAura":"Change / remove",()->choose(address,name)));if(kind!=null)toggle(c,"Popups enabled","popup_"+address,true);add(c);}catch(SecurityException ignored){}}
  Ui.gap(page,12);page.addView(Ui.action(this,"Android Bluetooth settings",()->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
 }
 private void choose(String address,String name){new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Earbuds","Smartwatch","Other Bluetooth device","Remove / ignore"},(d,j)->{String[] kinds={"earbuds","watch","other",null};android.content.SharedPreferences.Editor edit=Prefs.p(this).edit();if(kinds[j]==null){edit.remove(Prefs.key(address)).remove("popup_"+address);Monitor.states.remove(address);Monitor.batteries.remove(address);}else edit.putString(Prefs.key(address),kinds[j]);edit.apply();render();}).show();}
 private boolean permission(){if(Prefs.allowed(this))return true;requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},5);return false;}
 private void startMonitor(){if(!permission())return;Prefs.p(this).edit().putBoolean("enabled",true).apply();try{startForegroundService(new Intent(this,Monitor.class));}catch(RuntimeException e){Prefs.p(this).edit().putBoolean("enabled",false).apply();Toast.makeText(this,"Could not start listener",Toast.LENGTH_SHORT).show();}}
 private void overlay(){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
 private void preview(String k){if(!Settings.canDrawOverlays(this)){overlay();return;}if(!Monitor.running){startMonitor();Toast.makeText(this,"Listener starting. Tap preview again.",Toast.LENGTH_SHORT).show();return;}startService(new Intent(this,Monitor.class).setAction("preview").putExtra("kind",k));}
 private void toggle(LinearLayout c,String label,String key,boolean def){Switch s=new Switch(this);s.setText(label);s.setTextColor(Ui.ink(this));s.setMinHeight(Ui.dp(this,48));s.setChecked(Prefs.p(this).getBoolean(key,def));s.setOnCheckedChangeListener((v,b)->Prefs.p(this).edit().putBoolean(key,b).apply());c.addView(s);}
 private void popups(){LinearLayout c=Ui.card(this);c.addView(Ui.text(this,"Connection popups",20,true));toggle(c,"Disconnect alerts","disconnect",true);toggle(c,"Animations","motion",true);Ui.gap(c,8);c.addView(Ui.action(this,"Auto-dismiss · "+(Prefs.p(this).getInt("duration",5)==0?"Manual":Prefs.p(this).getInt("duration",5)+"s"),()->{int[] times={3,5,10,15,0};new AlertDialog.Builder(this).setTitle("Auto-dismiss").setItems(new String[]{"3 seconds","5 seconds","10 seconds","15 seconds","Manual"},(d,i)->{Prefs.p(this).edit().putInt("duration",times[i]).apply();render();}).show();}));Ui.gap(c,12);c.addView(Ui.action(this,"Preview earbuds",()->preview("earbuds")));Ui.gap(c,8);c.addView(Ui.action(this,"Preview smartwatch",()->preview("watch")));add(c);}
 private void settings(){
  LinearLayout c=Ui.card(this);c.addView(Ui.text(this,"Appearance",21,true));Ui.gap(c,8);c.addView(Ui.action(this,"Theme · "+Prefs.p(this).getString("theme","System"),()->{String[] modes={"System","Light","Dark","AMOLED"};new AlertDialog.Builder(this).setTitle("Appearance").setItems(modes,(d,i)->{Prefs.p(this).edit().putString("theme",modes[i]).apply();render();}).show();}));toggle(c,"Wallpaper dynamic colors","dynamic",false);add(c);
  LinearLayout s=Ui.card(this);s.addView(Ui.text(this,"System integration",21,true));Ui.gap(s,10);s.addView(Ui.action(this,Prefs.allowed(this)?"Nearby devices · Granted":"Grant nearby devices",this::permission));Ui.gap(s,8);s.addView(Ui.action(this,Settings.canDrawOverlays(this)?"Overlay · Granted":"Grant overlay permission",this::overlay));Ui.gap(s,8);s.addView(Ui.action(this,"Notification permission",()->requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},6)));toggle(s,"Start after reboot","boot",true);add(s);
  LinearLayout a=Ui.card(this);a.addView(Ui.text(this,"PairAura · 1.0.0",20,true));Ui.gap(a,8);a.addView(Ui.action(this,"Import original device artwork",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,21);}));Ui.gap(a,10);a.addView(Ui.action(this,"GitHub releases",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/beingshahariar/Budrise-Duo/releases")))));add(a);
 }
 @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data);if(r==21&&c==RESULT_OK&&data!=null&&data.getData()!=null){try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){Artwork.importApk(this,in);Toast.makeText(this,"Original artwork verified and imported",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,"Select the original Budrise Duo APK (artwork must match)",Toast.LENGTH_LONG).show();}render();}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);render();}
}
