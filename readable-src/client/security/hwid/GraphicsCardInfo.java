package client.security.hwid;

import client.security.GpuIdentifier;
import client.security.HardwareIdentifier;
import java.util.List;
import oshi.hardware.GraphicsCard;

public class GraphicsCardInfo implements HardwareIdentifier {
   public final GpuIdentifier[] gpuIdentifierArray;

   public GraphicsCardInfo(List var1) {
      this.gpuIdentifierArray = new GpuIdentifier[var1.size()];

      for(int var3 = 0; var3 < var1.size(); ++var3) {
         GraphicsCard var4 = (GraphicsCard)var1.get(var3);
         this.gpuIdentifierArray[var3] = new GpuIdentifier(this.normalizeIdentifier(var4.getName()), this.normalizeIdentifier(var4.getVersionInfo()), this.normalizeIdentifier(var4.getDeviceId()), this.normalizeIdentifier(var4.getVendor()));
      }

   }

   public GpuIdentifier[] getGpuIdentifierArray() {
      return this.gpuIdentifierArray;
   }
}
