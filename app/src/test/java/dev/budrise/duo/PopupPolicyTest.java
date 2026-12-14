package dev.budrise.duo;
import org.junit.Test;
import static org.junit.Assert.*;
public class PopupPolicyTest {
 @Test public void footer(){assertTrue(PopupPolicy.showBattery("earbuds",true));assertFalse(PopupPolicy.showBattery("earbuds",false));assertFalse(PopupPolicy.showBattery("watch",true));assertFalse(PopupPolicy.showBattery("watch",false));}
 @Test public void edgeHeight(){assertEquals(30,PopupPolicy.heightPercent(20));assertEquals(75,PopupPolicy.heightPercent(100));assertEquals(530,PopupPolicy.windowHeight(1000,50,30));assertEquals(330,PopupPolicy.windowHeight(1000,30,30));}
 @Test public void drag(){assertFalse(PopupPolicy.shouldDismiss(10,300,56));assertTrue(PopupPolicy.shouldDismiss(60,300,56));}
 @Test public void battery(){assertEquals("Battery 83%",PopupPolicy.batteryLabel(83));assertEquals("Battery unavailable",PopupPolicy.batteryLabel(-1));}
 @Test public void updatedWatchLabels(){assertEquals("Connected",PopupPolicy.statusLabel("watch",true,false));assertEquals("Disconnected",PopupPolicy.statusLabel("watch",false,false));assertEquals("Disconnected",PopupPolicy.statusLabel("watch",false,true));assertEquals("Bluetooth on",PopupPolicy.footerLabel("watch",true));assertEquals("Bluetooth off",PopupPolicy.footerLabel("watch",false));assertEquals("Bluetooth off",PopupPolicy.footerLabel("earbuds",false));assertEquals("Disconnected",PopupPolicy.statusLabel("earbuds",false,true));}
 @Test public void durationMigration(){assertEquals(4,PopupPolicy.durationSeconds(3));assertEquals(4,PopupPolicy.durationSeconds(4));assertEquals(5,PopupPolicy.durationSeconds(5));assertEquals(0,PopupPolicy.durationSeconds(0));}
}
