package dev.budrise.duo

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

data class AuraDevice(val address:String,val name:String,val kind:String?,val state:String,val battery:Int,val partsLabel:String,val diagnostic:String)
class AuraActivity: ComponentActivity() {
 private val prefs by lazy { Prefs.p(this) }
 private var refresh by mutableIntStateOf(0)
 private var imageAddress:String?=null
 private val pickImage=registerForActivityResult(ActivityResultContracts.OpenDocument()){uri->
  val address=imageAddress
  if(uri!=null&&address!=null){try{Artwork.save(this,address,uri);refresh++}catch(e:Exception){Toast.makeText(this,"Could not read image",Toast.LENGTH_SHORT).show()}}
 }
 private val permission=registerForActivityResult(ActivityResultContracts.RequestPermission()){refresh++}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{Aura()}}
 override fun onResume(){super.onResume();refresh++}
 private fun update(key:String,value:String){prefs.edit().putString(key,value).apply();refresh++}
 private fun update(key:String,value:Boolean){prefs.edit().putBoolean(key,value).apply();refresh++}
 private fun update(key:String,value:Int){prefs.edit().putInt(key,value).apply();refresh++}
 private fun paired():List<AuraDevice>{
  if(checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)return emptyList()
  return try{getSystemService(BluetoothManager::class.java)?.adapter?.bondedDevices?.map{d->
   val address=d.address;AuraDevice(address,d.name?:"Unnamed device",Prefs.kind(this,d),Monitor.states[address]?:"Connection not observed",Monitor.batteries[address]?:-1,Monitor.partsLabel(this,address,false),Monitor.diagnostic(address))
  }?.sortedBy{it.name}?:emptyList()}catch(e:SecurityException){emptyList()}
 }
 private fun listener(enable:Boolean){
  if(enable&&!Prefs.allowed(this@AuraActivity)){permission.launch(Manifest.permission.BLUETOOTH_CONNECT);return}
  if(enable&&!Settings.canDrawOverlays(this@AuraActivity)){overlayPermission();return}
  update("enabled",enable)
  try{if(enable)startForegroundService(Intent(this,Monitor::class.java))else stopService(Intent(this,Monitor::class.java))}catch(e:RuntimeException){update("enabled",false);Toast.makeText(this,"Listener could not start",Toast.LENGTH_SHORT).show()}
 }
 private fun overlayPermission(){startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+packageName)))}
 private fun preview(kind:String,connected:Boolean,address:String=""){
  if(!Settings.canDrawOverlays(this@AuraActivity)){overlayPermission();return}
  if(!Prefs.allowed(this@AuraActivity)){permission.launch(Manifest.permission.BLUETOOTH_CONNECT);return}
  val i=Intent(this,Monitor::class.java).setAction("preview").putExtra("kind",kind).putExtra("connected",connected).putExtra("address",address)
  try{if(Monitor.running)startService(i)else{update("enabled",true);startForegroundService(i)}}catch(e:RuntimeException){Toast.makeText(this,"Preview unavailable",Toast.LENGTH_SHORT).show()}
 }
 @Composable private fun Aura(){
  val changes=refresh
  var tab by remember { mutableIntStateOf(0) }
  var chooser by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<AuraDevice?>(null) }
   var soloSide by remember { mutableStateOf<String?>(null) }
  var soloStarted by remember { mutableStateOf(0L) }
  var manualSolo by remember { mutableStateOf(false) }
  var manualValue by remember { mutableStateOf("") }
  var tick by remember { mutableIntStateOf(0) }
  LaunchedEffect(Unit){while(true){delay(1200);tick++}}
  val devices=remember(changes,tick){paired()}
  val selected=devices.filter{it.kind!=null}
  val mode=prefs.getString("theme","System")
  val dark=mode=="Dark"||mode=="AMOLED"||(mode=="System"&&isSystemInDarkTheme())
  val dynamic=prefs.getBoolean("dynamic",true)
  val colors=if(dynamic){if(dark)dynamicDarkColorScheme(this)else dynamicLightColorScheme(this)}else if(dark)darkColorScheme(primary=Color(0xFFA8C7FA),surface=Color(0xFF111927),background=Color(0xFF111927),surfaceContainer=Color(0xFF202D42))else lightColorScheme(primary=Color(0xFF405F91),surface=Color(0xFFF4F6FC),background=Color(0xFFF4F6FC),surfaceContainer=Color(0xFFE5ECFA))
  val scheme=if(mode=="AMOLED")colors.copy(surface=Color.Black,background=Color.Black)else colors
  val animated=prefs.getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled()
  val corner=prefs.getInt("radius",32).dp
  SideEffect {androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).apply{isAppearanceLightStatusBars=!dark;isAppearanceLightNavigationBars=!dark}}
  MaterialTheme(colorScheme=scheme,shapes=Shapes(large=RoundedCornerShape(corner),extraLarge=RoundedCornerShape(corner))){
   Scaffold(containerColor=scheme.surface,bottomBar={
    NavigationBar(containerColor=scheme.surfaceContainer){
     listOf("Home","Popups","Settings").forEachIndexed{index,label->NavigationBarItem(selected=tab==index,onClick={tab=index},icon={Icon(when(index){0->Icons.Filled.Home;1->Icons.Filled.Notifications;else->Icons.Filled.Settings},contentDescription=label)},label={Text(label)})}
    }
   }){padding->
    AnimatedContent(targetState=tab,modifier=Modifier.fillMaxSize().padding(padding),transitionSpec={
     val t=if(animated)350 else 0
     val direction=if(targetState>initialState)1 else -1
     (slideInHorizontally(tween(t,easing=CubicBezierEasing(.22f,1f,.36f,1f))){it*direction/3}+fadeIn(tween(t))).togetherWith(slideOutHorizontally(tween(t)){-it*direction/3}+fadeOut(tween(t)))
    },label="Page transition"){page->
     Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
      Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(listOf("PairAura","Popups","Settings")[page],style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));if(page==0)IconButton(onClick={tab=2}){Icon(Icons.Filled.Settings,"Settings")}}
      when(page){
       0->{
        Card(modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=if(!dynamic&&dark)Color(0xFF203A35) else scheme.secondaryContainer),shape=RoundedCornerShape(26.dp)){
         Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(if(Monitor.running)"Device listener active" else "Device listener paused",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold);Text(if(Monitor.running)"Ready for your selected devices" else "Enable to receive connection cards",style=MaterialTheme.typography.bodySmall)};Switch(checked=Monitor.running,onCheckedChange={listener(it)})}
        }
        if(!Prefs.allowed(this@AuraActivity)||!Settings.canDrawOverlays(this@AuraActivity)){Section("Complete setup"){Setting("Nearby devices",if(Prefs.allowed(this@AuraActivity))"Granted" else "Permission needed"){permission.launch(Manifest.permission.BLUETOOTH_CONNECT)};Setting("Display over other apps",if(Settings.canDrawOverlays(this@AuraActivity))"Granted" else "Permission needed"){overlayPermission()}}}
        Text("Your devices",style=MaterialTheme.typography.titleMedium)
        if(selected.isEmpty())Card(Modifier.fillMaxWidth()){Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Text("No selected devices",style=MaterialTheme.typography.titleLarge);Text("Add your earbuds or watch. Other Bluetooth devices will never trigger automatic popups.")}}
        selected.forEach{d->DeviceCard(d,changes){editing=d}}
        Button(onClick={if(!Prefs.allowed(this@AuraActivity))permission.launch(Manifest.permission.BLUETOOTH_CONNECT)else chooser=true},modifier=Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(28.dp)){Text("+  Add device")}
       }
       1->{
        Section("Live preview"){
         selected.forEach{d->Text(d.name,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(12.dp));Row(Modifier.fillMaxWidth().padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton({preview(d.kind!!,true,d.address)},Modifier.weight(1f)){Text("Connected")};OutlinedButton({preview(d.kind!!,false,d.address)},Modifier.weight(1f)){Text("Disconnected")}}}
         if(selected.isEmpty()){Setting("Preview earbuds","Connected"){preview("earbuds",true)};Setting("Preview smartwatch","Connected"){preview("watch",true)};Setting("Preview disconnect","Earbuds"){preview("earbuds",false)}}
        }
        PopupOptions(changes)
       }
       else->{
        Section("Appearance"){
         Choice("Appearance mode",mode?:"System",listOf("System","Light","Dark","AMOLED")){update("theme",it)}
         Toggle("Theme & dynamic colors","Material You",dynamic){update("dynamic",it)}
         Choice("Corner radius",prefs.getInt("radius",32).toString(),listOf("20","26","32","40")){update("radius",it.toInt())}
         Toggle("Animations","Screen and popup motion",prefs.getBoolean("motion",true)){update("motion",it)}
        }
        PopupOptions(changes)
        Section("Preview"){Setting("Preview popup","Connected and disconnected"){tab=1}}
        Section("System integration"){
         Setting("Nearby devices",if(Prefs.allowed(this@AuraActivity))"Granted" else "Not granted"){permission.launch(Manifest.permission.BLUETOOTH_CONNECT)}
         Setting("Display over other apps",if(Settings.canDrawOverlays(this@AuraActivity))"Granted" else "Not granted"){overlayPermission()}
         Toggle("Background listener","Foreground service",Monitor.running){listener(it)}
         Toggle("Start after reboot","Restore listener",prefs.getBoolean("boot",true)){update("boot",it)}
         Setting("Notifications","Manage permission"){permission.launch(Manifest.permission.POST_NOTIFICATIONS)}
        }
        Section("About"){
         Setting("GitHub repository","Source code"){open("https://github.com/beingshahariar/Budrise-Duo/tree/pairaura")}
         Setting("Check for updates","GitHub releases"){open("https://github.com/beingshahariar/Budrise-Duo/releases")}
         Text("App version · 1.0.9",modifier=Modifier.padding(16.dp),style=MaterialTheme.typography.bodyMedium)
        }
       }
      }
     }
    }
   }
   if(chooser)AlertDialog(onDismissRequest={chooser=false},title={Text("Add a device")},text={Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState())){if(devices.isEmpty())Text("Pair a device in Android Bluetooth settings first.");devices.forEach{d->Setting(d.name,if(d.kind==null)"Not selected" else "Already selected"){chooser=false;editing=d}}}},confirmButton={TextButton(onClick={chooser=false;startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))}){Text("Bluetooth settings")}},dismissButton={TextButton(onClick={chooser=false}){Text("Close")}})
   editing?.let{d->
    val current=selected.firstOrNull{it.address==d.address}?:d
    AlertDialog(onDismissRequest={editing=null},title={Text(d.name)},text={Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState())){
     Text("Choose device type",style=MaterialTheme.typography.labelLarge)
     listOf("earbuds" to "Earbuds","watch" to "Smartwatch","other" to "Other").forEach{(key,label)->Row(Modifier.fillMaxWidth().clickable{update(Prefs.key(d.address),key);editing=null},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=current.kind==key,onClick={update(Prefs.key(d.address),key);editing=null});Text(label)}}
     if(current.kind!=null){
       if(current.kind=="earbuds"){
        Text(current.partsLabel,modifier=Modifier.padding(12.dp),style=MaterialTheme.typography.bodyMedium)
        Text(current.diagnostic,modifier=Modifier.padding(horizontal=12.dp),style=MaterialTheme.typography.bodySmall)
        Setting("Check Left alone","Start a fresh single-earbud connection"){soloStarted=android.os.SystemClock.elapsedRealtime();manualSolo=false;manualValue="";soloSide="left"}
        Setting("Check Right alone","Start a fresh single-earbud connection"){soloStarted=android.os.SystemClock.elapsedRealtime();manualSolo=false;manualValue="";soloSide="right"}
        Setting("Clear solo readings","Forget manually checked values"){Prefs.clearSolo(this@AuraActivity,d.address);refresh++}
       }
       Toggle("Popups enabled","Only for this device",prefs.getBoolean("popup_"+d.address,true)){update("popup_"+d.address,it)}
      Setting("Change device picture","Choose PNG, JPG or WebP"){imageAddress=d.address;pickImage.launch(arrayOf("image/*"));editing=null}
      Setting("Reset device picture","Restore default artwork"){deleteFile(Artwork.custom(d.address));refresh++;editing=null}
      Setting("Remove device","Stop monitoring this device"){prefs.edit().remove(Prefs.key(d.address)).remove("popup_"+d.address).apply();Monitor.states.remove(d.address);Monitor.clearReadings(d.address);Prefs.clearSolo(this@AuraActivity,d.address);refresh++;editing=null}
     }
    }},confirmButton={TextButton(onClick={editing=null}){Text("Done")}})
   }
   if(soloSide!=null&&editing!=null){
    val side=soloSide!!;val address=editing!!.address
    val value=remember(tick,changes,soloStarted,address){Monitor.soloReading(this@AuraActivity,address,soloStarted)}
    val expired=remember(tick,soloStarted){android.os.SystemClock.elapsedRealtime()-soloStarted>120000}
    val status=remember(tick,changes,address,soloStarted){Monitor.soloStatus(address,soloStarted)}
    val entered=manualValue.toIntOrNull()
    AlertDialog(onDismissRequest={soloSide=null},title={Text("Check "+side.replaceFirstChar{it.uppercase()}+" alone")},text={Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
     Text("1. Put both earbuds in the case and wait for disconnection.\n2. Take out only the "+side+" earbud; keep the other in the case.\n3. Wait for a new battery report, then confirm.")
     Text(when{expired->"Timed out. No fresh report received.";value>=0->"New device reading: "+value+"%";else->status},fontWeight=FontWeight.SemiBold)
     if(!manualSolo){
      TextButton(onClick={manualSolo=true}){Text("Enter Android battery manually")}
      if(expired)TextButton(onClick={soloStarted=android.os.SystemClock.elapsedRealtime()}){Text("Restart check")}
     }else{
      Text("If Android shows a battery percentage with only this earbud connected, enter that displayed value yourself. It may be cached by Android.",style=MaterialTheme.typography.bodySmall)
      TextButton(onClick={startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))}){Text("Open Bluetooth settings")}
      OutlinedTextField(value=manualValue,onValueChange={manualValue=it.filter{ch->ch in '0'..'9'}.take(3)},label={Text("Displayed percentage")},singleLine=true)
      TextButton(onClick={manualSolo=false;manualValue=""}){Text("Back to automatic check")}
     }
     Text("Last solo check only. Not live independent battery data.",style=MaterialTheme.typography.bodySmall)
    }},confirmButton={TextButton(enabled=if(manualSolo)entered!=null&&entered in 0..100 else value>=0&&!expired,onClick={
     val ok=if(manualSolo&&entered!=null&&entered in 0..100&&Prefs.registered(this@AuraActivity,address,"earbuds")){Prefs.saveSolo(this@AuraActivity,address,side,entered,true);true}else if(!manualSolo)Monitor.captureSolo(this@AuraActivity,address,side,soloStarted)else false
     Toast.makeText(this@AuraActivity,if(ok)"Solo reading recorded" else "No fresh reading. Reconnect and try again.",Toast.LENGTH_SHORT).show();if(ok){soloSide=null;refresh++}
    }){Text(if(manualSolo)"Save manual value" else "Confirm & record")}},dismissButton={TextButton(onClick={soloSide=null}){Text("Cancel")}})
   }
  }
 }
 @Composable private fun DeviceCard(d:AuraDevice,revision:Int,onClick:()->Unit){
  Card(onClick=onClick,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(28.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceContainer)){
   Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
    val bitmap=remember(d.address,d.kind,revision){Artwork.bitmap(this@AuraActivity,d.kind!!,d.address)}
    if(bitmap!=null)Image(bitmap.asImageBitmap(),contentDescription=d.name,modifier=Modifier.size(94.dp),contentScale=ContentScale.Fit)else Icon(Icons.Filled.Notifications,d.name,modifier=Modifier.size(72.dp))
    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(when(d.kind){"earbuds"->"WIRELESS EARBUDS";"watch"->"SMARTWATCH";else->"BLUETOOTH DEVICE"},style=MaterialTheme.typography.labelSmall);Text(d.name,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold);Text(when(d.state){"Connected"->"● Connected";"Disconnected"->"○ Disconnected";else->d.state},style=MaterialTheme.typography.bodyMedium,color=when(d.state){"Connected"->MaterialTheme.colorScheme.primary;"Disconnected"->MaterialTheme.colorScheme.error;else->MaterialTheme.colorScheme.onSurfaceVariant});if(d.kind=="earbuds")Text(d.partsLabel,style=MaterialTheme.typography.bodySmall)}
    Text("›",style=MaterialTheme.typography.headlineSmall)
   }
  }
 }
 @Composable private fun Section(title:String,content:@Composable ColumnScope.()->Unit){
  Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Text(title,style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary);Card(Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large,colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceContainer)){Column(Modifier.padding(vertical=4.dp),content=content)}}
 }
 @Composable private fun Setting(title:String,sub:String,action:()->Unit){Row(Modifier.fillMaxWidth().clickable(onClick=action).padding(horizontal=16.dp,vertical=14.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(title,style=MaterialTheme.typography.titleMedium);Text(sub,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)};Text("›",style=MaterialTheme.typography.titleLarge)}}
 @Composable private fun Toggle(title:String,sub:String,checked:Boolean,change:(Boolean)->Unit){Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(title,style=MaterialTheme.typography.titleMedium);Text(sub,style=MaterialTheme.typography.bodySmall)};Switch(checked,onCheckedChange=change)}}
 @Composable private fun Choice(title:String,value:String,values:List<String>,change:(String)->Unit){var show by remember{mutableStateOf(false)};Setting(title,value){show=true};if(show)AlertDialog(onDismissRequest={show=false},title={Text(title)},text={Column{values.forEach{v->Row(Modifier.fillMaxWidth().clickable{change(v);show=false},verticalAlignment=Alignment.CenterVertically){RadioButton(value==v,onClick={change(v);show=false});Text(v)}}}},confirmButton={TextButton(onClick={show=false}){Text("Close")}})}
 @Composable private fun PopupOptions(revision:Int){key(revision){Section("Connection popups"){
  Choice("Auto-dismiss",PopupPolicy.durationSeconds(prefs.getInt("duration",4)).let{if(it==0)"Manual" else it.toString()},listOf("4","5","10","15","Manual")){update("duration",if(it=="Manual")0 else it.toInt())}
  Choice("Popup style",prefs.getString("popup_style","Expressive")?:"Expressive",listOf("Expressive","Minimal")){update("popup_style",it)}
  Choice("Popup height",prefs.getInt("height",50).toString()+"%",listOf("30%","35%","50%","60%","75%")){update("height",it.removeSuffix("%").toInt())}
  Choice("Popup position",prefs.getString("position","Bottom")?:"Bottom",listOf("Bottom","Top")){update("position",it)}
  Choice("Popup appearance",prefs.getString("popup_theme","Follow app")?:"Follow app",listOf("Follow app","Light","Dark")){update("popup_theme",it)}
  Toggle("Disconnect alerts","Selected devices only",prefs.getBoolean("disconnect",true)){update("disconnect",it)}
  Toggle("Bluetooth-off alerts","Previously connected selected devices",prefs.getBoolean("bluetooth_off",true)){update("bluetooth_off",it)}
 }}}
 private fun open(url:String){try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(e:Exception){Toast.makeText(this,"No browser found",Toast.LENGTH_SHORT).show()}}
}
