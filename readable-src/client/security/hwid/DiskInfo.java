package client.security.hwid;

public class DiskInfo {
   public final String model;
   public final String serialNumber;

   public DiskInfo(String var1, String var2) {
      this.model = var1;
      this.serialNumber = var2;
   }

   public String getText() {
      return this.model;
   }

   public String getText_2() {
      return this.serialNumber;
   }
}
