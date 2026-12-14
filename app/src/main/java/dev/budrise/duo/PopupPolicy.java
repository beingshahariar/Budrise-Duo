package dev.budrise.duo;
final class PopupPolicy {
 static int durationSeconds(int stored){return stored==3?4:stored;}
 static String statusLabel(String kind,boolean connected,boolean off){return connected?"Connected":off&&!"watch".equals(kind)?"Bluetooth off":"Disconnected";}
 static String footerLabel(String kind,boolean connected){return "watch".equals(kind)?(connected?"Bluetooth on":"Bluetooth off"):"Dismiss";}
 static boolean showBattery(String kind,boolean connected){return connected&&"earbuds".equals(kind);}
 static int heightPercent(int value){return Math.max(30,Math.min(75,value));}
 static int windowHeight(int usable,int percent,int edgeInset){return Math.max(1,usable*heightPercent(percent)/100+Math.max(0,edgeInset));}
 static boolean shouldDismiss(float distance,int height,int threshold){return distance>Math.min(threshold,height*.22f);}
 static String batteryLabel(int value){return value>=0&&value<=100?"Battery "+value+"%":"Battery unavailable";}
}
