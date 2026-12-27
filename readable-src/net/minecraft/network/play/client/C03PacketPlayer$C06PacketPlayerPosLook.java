package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C03PacketPlayer$C06PacketPlayerPosLook extends C03PacketPlayer {
   public C03PacketPlayer$C06PacketPlayerPosLook() {
      this.moving = true;
      this.k = true;
   }

   public C03PacketPlayer$C06PacketPlayerPosLook(double var1, double var3, double var5, float var7, float var8, boolean var9) {
      this.E = var1;
      this.O = var3;
      this.a = var5;
      this.V = var7;
      this.R = var8;
      this.onGround = var9;
      this.k = true;
      this.moving = true;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.E = var1.readDouble();
      this.O = var1.readDouble();
      this.a = var1.readDouble();
      this.V = var1.readFloat();
      this.R = var1.readFloat();
      super.readPacketData(var1);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeDouble(this.E);
      var1.writeDouble(this.O);
      var1.writeDouble(this.a);
      var1.writeFloat(this.V);
      var1.writeFloat(this.R);
      super.writePacketData(var1);
   }

   public void processPacket(INetHandler var1) {
      super.processPacket((INetHandlerPlayServer)var1);
   }
}
