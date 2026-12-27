package net.minecraft.network;

public class PacketThreadUtil$1 implements Runnable {
   final Packet c;
   final INetHandler p;

   PacketThreadUtil$1(Packet var1, INetHandler var2) {
      this.c = var1;
      this.p = var2;
   }

   public void run() {
      PacketThreadUtil.A(this.c);
      this.c.processPacket(this.p);
   }
}
