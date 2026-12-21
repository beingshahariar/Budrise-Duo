package dev.budrise.duo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
public class BatteryPartsTest {
 private byte[] b(String s){return s.getBytes(StandardCharsets.UTF_8);}
 @Test public void sideLabels(){assertEquals(1,BatteryParts.side(b("Left earbud")));assertEquals(2,BatteryParts.side(b("RIGHT")));assertEquals(0,BatteryParts.side(b("Battery 1")));assertEquals(0,BatteryParts.side(b("Left case")));assertEquals(0,BatteryParts.side(null));}
 @Test public void decode(){assertEquals(0,BatteryParts.decode(new byte[]{0}));assertEquals(100,BatteryParts.decode(new byte[]{100}));assertEquals(-1,BatteryParts.decode(new byte[]{(byte)255}));assertEquals(-1,BatteryParts.decode(new byte[]{60,50}));}
 @Test public void multipleUnknownNeverMapped(){BatteryParts.Collector c=new BatteryParts.Collector();c.add(0,60);c.add(0,50);BatteryParts r=c.result("test");assertEquals(-1,r.left);assertEquals(-1,r.right);assertEquals(-1,r.overall);}
 @Test public void oneUnlabelledOverall(){BatteryParts.Collector c=new BatteryParts.Collector();c.add(0,60);assertEquals(60,c.result("test").overall);assertEquals(-1,c.result("test").left);}
 @Test public void readIdentified(){BatteryParts.Collector c=new BatteryParts.Collector();c.add(2,50);c.add(1,60);BatteryParts r=c.result("test");assertEquals(60,r.left);assertEquals(50,r.right);assertEquals(-1,r.overall);}
 @Test public void duplicateSideAmbiguous(){BatteryParts.Collector c=new BatteryParts.Collector();c.add(1,60);c.add(1,60);assertEquals(-1,c.result("test").left);}
 @Test public void caseNotOverall(){BatteryParts.Collector c=new BatteryParts.Collector();c.add(BatteryParts.side(b("charging case")),80);assertEquals(-1,c.result("test").overall);}
 @Test public void honestLabels(){assertEquals("L —  ·  R —\nDevice 60%",BatteryParts.label(60,-1,-1,null,null));assertTrue(BatteryParts.label(60,-1,-1,"60% (solo now)","50% (solo 1m ago)").contains("solo"));}
}