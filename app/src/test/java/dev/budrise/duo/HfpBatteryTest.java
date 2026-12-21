package dev.budrise.duo;
import org.junit.Test;
import static org.junit.Assert.*;
public class HfpBatteryTest {
 private int decode(Object... args){return HfpBattery.decode("+IPHONEACCEV",args);}
 @Test public void capturedReportExamples(){assertEquals(60,decode(1,1,5));assertEquals(80,decode(1,1,7));assertEquals(70,decode(1,1,6));}
 @Test public void everyValidStep(){for(int i=0;i<10;i++)assertEquals((i+1)*10,decode(1,1,i));}
 @Test public void otherIndicatorsAreNotBattery(){assertEquals(-1,decode(1,2,1));assertEquals(50,decode(2,2,1,1,4));}
 @Test public void rejectsAmbiguity(){assertEquals(-1,decode(2,1,4,1,5));assertEquals(-1,decode(1,1,10));assertEquals(-1,decode(1,1,-1));}
 @Test public void malformedArgs(){assertEquals(-1,decode(2,1,4));assertEquals(-1,decode(0,1,4));assertEquals(-1,decode(1,"1",4));assertEquals(-1,decode(1,1,"4"));assertEquals(-1,decode(Integer.MAX_VALUE,1,4));assertEquals(-1,HfpBattery.decode("+XAPL",new Object[]{1,1,4}));assertEquals(-1,HfpBattery.decode("+IPHONEACCEV",null));}
 @Test public void stringArrayFormat(){assertEquals(100,HfpBattery.decode("+IPHONEACCEV",new String[]{"1","1","9"}));assertEquals(-1,HfpBattery.decode("+IPHONEACCEV",new String[]{"1","1","x"}));}
 @Test public void earlyCallbackWindow(){assertTrue(HfpBattery.nearConnection(100,5100));assertFalse(HfpBattery.nearConnection(100,5101));assertFalse(HfpBattery.nearConnection(100,99));}
 @Test public void soloFreshOnlyAfterNewConnection(){assertTrue(HfpBattery.freshSolo(100,200,300,400));assertFalse(HfpBattery.freshSolo(100,99,300,400));assertTrue(HfpBattery.freshSolo(100,200,199,400));assertFalse(HfpBattery.freshSolo(100,200,99,400));assertFalse(HfpBattery.freshSolo(100,6200,1000,6500));assertFalse(HfpBattery.freshSolo(100,200,300,299));assertFalse(HfpBattery.freshSolo(100,200,300,120101));assertFalse(HfpBattery.freshSolo(100,-1,300,400));}
}
