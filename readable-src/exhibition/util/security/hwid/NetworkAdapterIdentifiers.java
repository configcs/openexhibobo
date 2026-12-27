package exhibition.util.security.hwid;

import client.security.HardwareIdentifier;
import client.util.security.hwid.NetworkAdapterInfo;
import java.util.List;
import oshi.hardware.NetworkIF;

public class NetworkAdapterIdentifiers implements HardwareIdentifier {
   public final NetworkAdapterInfo[] networkAdapterInfoArray;

   public NetworkAdapterIdentifiers(List var1) {
      this.networkAdapterInfoArray = new NetworkAdapterInfo[var1.size()];
      int var3 = 0;
      if (var3 < var1.size()) {
         NetworkIF var4 = (NetworkIF)var1.get(var3);
         String var5 = var4.getDisplayName().trim();
         boolean var6 = var5.toLowerCase().contains("virtual") || var5.toLowerCase().contains("adapter");
         this.networkAdapterInfoArray[var3] = new NetworkAdapterInfo(var6, this.normalizeIdentifier(var5), this.normalizeIdentifier(var4.getMacaddr()));
         ++var3;
      }

   }

   public NetworkAdapterInfo[] getNetworkAdapterInfoArray() {
      return this.networkAdapterInfoArray;
   }
}
