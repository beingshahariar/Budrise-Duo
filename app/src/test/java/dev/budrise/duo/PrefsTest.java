package dev.budrise.duo;
import org.junit.Test;
import static org.junit.Assert.*;
public class PrefsTest {
 @Test public void defaultDeny(){assertNull(Prefs.selectedKind(null));assertNull(Prefs.selectedKind(""));assertNull(Prefs.selectedKind("ignore"));assertNull(Prefs.selectedKind("ICE PRIME"));assertNull(Prefs.selectedKind("IMIKI HOLO 2"));}
 @Test public void explicitSelection(){assertEquals("earbuds",Prefs.selectedKind("earbuds"));assertEquals("watch",Prefs.selectedKind("watch"));assertEquals("other",Prefs.selectedKind("other"));assertNotEquals(Prefs.key("A"),Prefs.key("B"));}
 @Test public void batteryBounds(){assertEquals("0%",Prefs.battery(0));assertEquals("100%",Prefs.battery(100));assertEquals("Battery unavailable",Prefs.battery(-1));assertEquals("Battery unavailable",Prefs.battery(101));}
}