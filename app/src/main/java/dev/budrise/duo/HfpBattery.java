package dev.budrise.duo;

/** Device-wide Apple-compatible HFP battery indicator. No side or case identity. */
final class HfpBattery {
 static final String COMMAND="+IPHONEACCEV";
 static final String SOURCE="HFP (10% steps)";
 static int decode(String command,Object[] args){
  if(args instanceof String[] strings){try{Integer[] parsed=new Integer[strings.length];for(int i=0;i<strings.length;i++)parsed[i]=Integer.valueOf(strings[i]);args=parsed;}catch(NumberFormatException bad){return -1;}}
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
 /** Broadcast ordering may deliver a new battery report slightly before the corresponding connection. */
 static boolean nearConnection(long reported,long connected){return reported>=0&&connected>=reported&&connected-reported<=5000;}
 /** A prior session is cleared at disconnection; both events must be within the current check. */
 static boolean freshSolo(long started,long connected,long reported,long now){
  return started>=0&&connected>=started&&reported>=started&&(reported>=connected||nearConnection(reported,connected))&&connected<=now&&reported<=now&&now-started<=120000&&now-reported<=120000;
 }
}
