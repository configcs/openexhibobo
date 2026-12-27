package client.network;

import java.util.Set;

public final class PacketQueueGate {
   public final Set directions;
   public final IPacketCondition iPacketCondition;

   public PacketQueueGate(Set var1, IPacketCondition var2) {
      this.directions = var1;
      this.iPacketCondition = var2;
   }

   public Set getDirections() {
      return this.directions;
   }

   public IPacketCondition getIPacketCondition() {
      return this.iPacketCondition;
   }
}
