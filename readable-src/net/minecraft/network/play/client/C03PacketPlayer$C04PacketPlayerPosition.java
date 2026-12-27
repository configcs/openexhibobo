package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C03PacketPlayer$C04PacketPlayerPosition extends C03PacketPlayer {
   public C03PacketPlayer$C04PacketPlayerPosition() {
      this.moving = true;
   }

   public C03PacketPlayer$C04PacketPlayerPosition(double var1, double var3, double var5, boolean var7) {
      this.E = var1;
      this.O = var3;
      this.a = var5;
      this.onGround = var7;
      this.moving = true;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.E = var1.readDouble();
      this.O = var1.readDouble();
      this.a = var1.readDouble();
      super.readPacketData(var1);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeDouble(this.E);
      var1.writeDouble(this.O);
      var1.writeDouble(this.a);
      super.writePacketData(var1);
   }

   public void processPacket(INetHandler var1) {
      super.processPacket((INetHandlerPlayServer)var1);
   }
}
