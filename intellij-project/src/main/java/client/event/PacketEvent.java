package client.event;

import net.minecraft.network.Packet;

public class PacketEvent extends Event {
   public Packet packet;
   public boolean outbound;

   public void fire(Packet var1, boolean var2) {
      this.packet = var1;
      this.outbound = var2;
      super.fire();
   }

   public Packet getPacket() {
      return this.packet;
   }

   public void setPacket(Packet var1) {
      this.packet = var1;
   }

   public boolean isOutbound() {
      return this.outbound;
   }

   public boolean isInbound() {
      return !this.outbound;
   }
}
