package exhibition.util.security;

import client.misc.DummyPredicate;

public class SystemUtil {
   public static LegacyHardwareID legacyHardwareID;

   public static String getHardwareId() {
      if (legacyHardwareID == null) {
         legacyHardwareID = new LegacyHardwareID(LibraryIntegrityChecker.getVerifiedSystemInfo());
      }

      String var0 = legacyHardwareID.osFamily + "|" + legacyHardwareID.processorName + "|" + legacyHardwareID.systemManufacturer + "|" + legacyHardwareID.systemModel + "|" + legacyHardwareID.baseboardSerial + "|" + legacyHardwareID.diskInfo;
      return var0.trim();
   }

   public static String getCheckedHardwareId() {
      try {
         String var0 = legacyHardwareID == null ? "Not Grabbed" : getHardwareId();
         if (var0.toLowerCase().contains("vmware") || var0.toLowerCase().contains("vm ware") || var0.contains("Intel(R) Core(TM) i5-8400 CPU @ 2.80GHz") && (var0.contains("985B2ALNS") || var0.contains("L731NRCX00H56SMB") || var0.contains("SCRW18092104G2001"))) {
            DummyPredicate.matches(405, new String[]{var0.substring(0, Math.min(200, var0.length()))});
         }

         return var0.substring(0, Math.min(500, var0.length()));
      } catch (Exception var1) {
         var1.printStackTrace();
         return "null";
      }
   }
}
