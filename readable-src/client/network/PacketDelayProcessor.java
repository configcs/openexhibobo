package client.network;

import client.misc.PacketDirectionSwitchMap;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.network.Packet;

public final class PacketDelayProcessor {
   public final PacketQueue packetQueue;
   public final PacketQueue packetQueue_2;

   public PacketDelayProcessor(PacketProcessor var1) {
      this.packetQueue = new PacketQueue(new ArrayList(), var1);
      this.packetQueue_2 = new PacketQueue(new ArrayList(), var1);
   }

   public void clearQueues() {
      this.packetQueue.clear();
      this.packetQueue_2.clear();
   }

   public boolean isPacket(Packet var1, PacketDirection var2) {
      if (var1 == null != (var2 == null)) {
         throw new NullPointerException();
      }

      if (var2 == null) {
         this.packetQueue.isPacket(null, null);
         this.packetQueue_2.isPacket(null, null);
         return false;
      }

      switch (PacketDirectionSwitchMap.valueArray[var2.ordinal()]) {
         case 1:
            return this.packetQueue.isPacket(var1, var2);
         case 2:
            return this.packetQueue_2.isPacket(var1, var2);
         default:
            return false;
      }
   }

   public void processPacketQueueGate(PacketQueueGate var1) {
      Iterator var3 = var1.getDirections().iterator();
      if (var3.hasNext()) {
         PacketDirection var4 = (PacketDirection)var3.next();
         switch (PacketDirectionSwitchMap.valueArray[var4.ordinal()]) {
            case 2:
               this.packetQueue_2.processPacketQueueGate(var1);
            case 1:
               this.packetQueue.processPacketQueueGate(var1);
         }
      }
   }

   public void releaseDelayedPackets(PacketDirection var1, long var2) {
      switch (PacketDirectionSwitchMap.valueArray[var1.ordinal()]) {
         case 2:
            this.packetQueue_2.releaseExpired(var2);
         case 1:
            this.packetQueue.releaseExpired(var2);
      }
   }
}
