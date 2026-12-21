package dev.budrise.duo;

/** Device-wide Apple-compatible HFP battery indicator. No side or case identity. */
final class HfpBattery {
 static final String COMMAND="+IPHONEACCEV";
 static final String SOURCE="HFP (10% steps)";
 static int decode(String command,Object[] args){
  if(!COMMAND.equals(command)||args==null||args.length<3||!(args[0] instanceof Integer count)||count<1||count!=(args.length-1)/2||args.length%2!=1)return -1;
  int level=-1;
  for(int i=1;i<args.length;i+=2){
   if(!(args[i] instanceof Integer type)||!(args[i+1] instanceof Integer value))return -1;
   if(type==1){
    if(level!=-1||value<0||value>9)return -1;
    level=(value+1)*10;
   }
  }
  return level;
 }
 /** Require an observed new connection and report after the guided check began. */
 static boolean freshSolo(long started,long connected,long reported,long now){
  return started>=0&&connected>=started&&reported>=connected&&reported<=now&&now-started<=120000&&now-reported<=120000;
 }
}
