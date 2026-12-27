package client.util.security.hwid;

import client.security.HardwareIdentifier;
import client.security.hwid.DiskInfo;
import java.util.ArrayList;
import java.util.List;
import oshi.hardware.HWDiskStore;

public class DiskStoreInfo implements HardwareIdentifier {
   public final DiskInfo[] diskInfoArray;

   public DiskStoreInfo(List var1) {
      ArrayList var3 = new ArrayList();

      for(HWDiskStore var5 : client.util.DecompilerRuntime.<HWDiskStore>asIterable(var1)) {
         if (!var5.getModel().contains("USB") && !var5.getModel().toLowerCase().contains("flash") && !var5.getModel().toLowerCase().contains("generic")) {
            var3.add(var5);
         }
      }

      this.diskInfoArray = new DiskInfo[var3.size()];

      for(int var6 = 0; var6 < var3.size(); ++var6) {
         HWDiskStore var7 = (HWDiskStore)var3.get(var6);
         this.diskInfoArray[var6] = new DiskInfo(this.normalizeIdentifier(var7.getModel()).split(" \\(")[0], this.normalizeIdentifier(var7.getSerial()).replace(" ", ""));
      }

   }

   public DiskInfo[] getDiskInfoArray() {
      return this.diskInfoArray;
   }
}
