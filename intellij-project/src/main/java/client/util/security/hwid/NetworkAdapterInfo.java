package client.util.security.hwid;

public class NetworkAdapterInfo {
   public final boolean virtual;
   public final String name;
   public final String macAddress;

   public NetworkAdapterInfo(boolean var1, String var2, String var3) {
      this.virtual = var1;
      this.name = var2;
      this.macAddress = var3;
   }

   public boolean isVirtual() {
      return this.virtual;
   }

   public String getText() {
      return this.name;
   }

   public String getText_2() {
      return this.macAddress;
   }
}
