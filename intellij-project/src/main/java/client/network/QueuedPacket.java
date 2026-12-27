package client.network;

import net.minecraft.network.Packet;

public class QueuedPacket {
   public final Packet packet;
   public int delayTicks;

   public QueuedPacket(Packet var1) {
      this.packet = var1;
      this.delayTicks = 0;
   }
}
