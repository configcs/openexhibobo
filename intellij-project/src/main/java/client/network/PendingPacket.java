package client.network;

import net.minecraft.network.Packet;

public final class PendingPacket {
   public final Packet packet;
   public final long timestamp;

   public PendingPacket(Packet var1) {
      this.packet = var1;
      this.timestamp = System.currentTimeMillis();
   }
}
