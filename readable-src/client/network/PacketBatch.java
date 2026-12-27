package client.network;

public final class PacketBatch extends PacketTask {
   public final PacketQueueGate packetQueueGate;

   public PacketBatch(PacketQueueGate var1) {
      this.packetQueueGate = var1;
   }

   public PacketQueueGate getPacketQueueGate() {
      return this.packetQueueGate;
   }
}
