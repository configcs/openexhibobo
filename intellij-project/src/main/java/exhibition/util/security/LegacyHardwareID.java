package exhibition.util.security;

import java.util.Iterator;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.ComputerSystem;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.OperatingSystem;

public class LegacyHardwareID {
   public String osFamily;
   public String processorName;
   public String processorIdentifier;
   public String processorId;
   public String processorVendor;
   public String systemManufacturer;
   public String systemModel;
   public String baseboardSerial;
   public String diskInfo = "";

   public LegacyHardwareID(Object var1) {
      try {
         Class var3 = Class.forName("oshi.SystemInfo");
         OperatingSystem var4 = (OperatingSystem)var3.getMethod("getOperatingSystem").invoke(var1);
         Class var5 = Class.forName("oshi.hardware.HardwareAbstractionLayer");
         HardwareAbstractionLayer var6 = (HardwareAbstractionLayer)var3.getMethod("getHardware").invoke(var1);
         CentralProcessor var7 = (CentralProcessor)var5.getMethod("getProcessor").invoke(var6);
         ComputerSystem var8 = (ComputerSystem)var5.getMethod("getComputerSystem").invoke(var6);
         this.osFamily = var4.getFamily().trim();
         this.processorName = var7.getProcessorIdentifier().getName().trim();
         this.processorIdentifier = var7.getProcessorIdentifier().getIdentifier().trim();
         this.processorId = var7.getProcessorIdentifier().getProcessorID().trim();
         this.processorVendor = var7.getProcessorIdentifier().getVendor().trim();
         this.systemManufacturer = var8.getManufacturer().trim();
         this.systemModel = var8.getModel().trim();
         this.baseboardSerial = var8.getBaseboard().getSerialNumber().trim();

         try {
            Iterator var9 = ((SystemInfo)var1).getHardware().getDiskStores().iterator();
            if (var9.hasNext()) {
               HWDiskStore var10 = (HWDiskStore)var9.next();
               if (!var10.getModel().contains("USB") && !var10.getModel().toLowerCase().contains("flash") && !var10.getModel().toLowerCase().contains("generic")) {
                  this.diskInfo = this.diskInfo.trim().concat(var10.getModel().split(" \\(")[0].trim().concat("|").concat(var10.getSerial().replace(" ", "").trim())).trim().concat("|");
               }
            }
         } catch (Exception var11) {
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      }

   }
}
