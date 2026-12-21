package dev.budrise.duo;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Explicitly identified battery readings only. Never infer side from order or percentage. */
final class BatteryParts {
 static final int UNKNOWN=-1;
 final int left,right,overall;
 final String diagnostic;
 BatteryParts(int l,int r,int all,String d){left=l;right=r;overall=all;diagnostic=d;}
 static boolean valid(int value){return value>=0&&value<=100;}
 static int decode(byte[] value){return value!=null&&value.length==1&&valid(value[0]&255)?value[0]&255:UNKNOWN;}
 static int side(byte[] value){
  if(value==null)return 0;
  String label=new String(value,StandardCharsets.UTF_8).replace(String.valueOf((char)0),"").trim().toLowerCase(Locale.ROOT);
  return switch(label){
   case "left","left earbud","left bud","left headset","left earphone","left battery","left earbud battery" -> 1;
   case "right","right earbud","right bud","right headset","right earphone","right battery","right earbud battery" -> 2;
   case "case","charging case","case battery","charging case battery" -> 3;
   default -> 0;
  };
 }
 static final class Collector {
  int l=UNKNOWN,r=UNKNOWN,all=UNKNOWN,count,unnamed,validCount,leftCount,rightCount;
  void add(int side,int value){
   count++;if(valid(value))validCount++;
   if(side==1){leftCount++;l=leftCount==1&&valid(value)?value:UNKNOWN;}
   else if(side==2){rightCount++;r=rightCount==1&&valid(value)?value:UNKNOWN;}
   else if(side==0){unnamed++;all=unnamed==1&&valid(value)?value:UNKNOWN;}
  }
  BatteryParts result(String note){
   // An unnamed instance is not automatically the overall reading if other instances exist.
   return new BatteryParts(l,r,count==1&&unnamed==1?all:UNKNOWN,
    note+"; battery reads "+validCount+"/"+count+"; identified L "+leftCount+", R "+rightCount);
  }
 }
 static String label(int overall,int left,int right,String soloLeft,String soloRight){
  String l=valid(left)?left+"% (read)":soloLeft!=null?soloLeft:"—";
  String r=valid(right)?right+"% (read)":soloRight!=null?soloRight:"—";
  return "L "+l+"  ·  R "+r+"\n"+(valid(overall)?"Device "+overall+"%": "Device battery unavailable");
 }
}