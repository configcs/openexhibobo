package client.security;

public class GpuIdentifier {
   public final String name;
   public final String version;
   public final String deviceId;
   public final String vendor;

   public GpuIdentifier(String var1, String var2, String var3, String var4) {
      this.name = var1;
      this.version = var2;
      this.deviceId = var3;
      this.vendor = var4;
   }

   public String getText() {
      return this.name;
   }

   public String getText_2() {
      return this.version;
   }

   public String getText_3() {
      return this.deviceId;
   }

   public String getText_4() {
      return this.vendor;
   }
}
