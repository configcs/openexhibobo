package net.minecraft.network.play.server;

import java.util.Collection;

public class S20PacketEntityProperties$Snapshot {
   public final String B;
   public final double x;
   public final Collection N;

   public S20PacketEntityProperties$Snapshot(final S20PacketEntityProperties var1, String var2, double var3, Collection var5) {
      this.B = var2;
      this.x = var3;
      this.N = var5;
   }

   public String C() {
      return this.B;
   }

   public double R() {
      return this.x;
   }

   public Collection c() {
      return this.N;
   }
}
