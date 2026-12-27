package client.network;

import net.minecraft.network.Packet;

public final class QueuedPacketTask extends PacketTask {
   public final Packet packet;
   public final PacketDirection packetDirection;
   public final long timestamp;

   public QueuedPacketTask(Packet var1, PacketDirection var2) {
      this.packet = var1;
      this.packetDirection = var2;
      this.timestamp = System.currentTimeMillis();
   }

   public long getTime() {
      return this.timestamp;
   }

   public void processPacketProcessor(PacketProcessor var1) {
      if (this.packetDirection == PacketDirection.OUTBOUND) {
         var1.processPacket_2(this.packet);
      }

      this.packetDirection.processPacket(this.packet);
   }
}
