package net.minecraft.client.network;

import net.minecraft.client.Minecraft;

public class LanServerDetector$LanServer {
   public String v;
   public String x;
   public long timeLastSeen;

   public LanServerDetector$LanServer(String var1, String var2) {
      this.v = var1;
      this.x = var2;
      this.timeLastSeen = Minecraft.getSystemTime();
   }

   public String C() {
      return this.v;
   }

   public String J() {
      return this.x;
   }

   public void updateLastSeen() {
      this.timeLastSeen = Minecraft.getSystemTime();
   }
}
