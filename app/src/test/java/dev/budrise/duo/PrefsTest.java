package dev.budrise.duo;
import org.junit.Test;
import static org.junit.Assert.*;
public class PrefsTest {
 @Test public void knownDevices(){assertEquals("earbuds",Prefs.kindFromName("ICE PRIME"));assertEquals("watch",Prefs.kindFromName("IMIKI HOLO 2"));assertNull(Prefs.kindFromName("Unknown"));assertNull(Prefs.kindFromName(null));}
 @Test public void batteryBounds(){assertEquals("0%",Prefs.battery(0));assertEquals("100%",Prefs.battery(100));assertEquals("Battery unavailable",Prefs.battery(-1));assertEquals("Battery unavailable",Prefs.battery(101));}
}
