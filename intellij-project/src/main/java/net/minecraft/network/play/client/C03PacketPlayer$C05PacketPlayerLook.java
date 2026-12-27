package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C03PacketPlayer$C05PacketPlayerLook extends C03PacketPlayer {
   public C03PacketPlayer$C05PacketPlayerLook() {
      this.k = true;
   }

   public C03PacketPlayer$C05PacketPlayerLook(float var1, float var2, boolean var3) {
      this.V = var1;
      this.R = var2;
      this.onGround = var3;
      this.k = true;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.V = var1.readFloat();
      this.R = var1.readFloat();
      super.readPacketData(var1);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeFloat(this.V);
      var1.writeFloat(this.R);
      super.writePacketData(var1);
   }

   public void processPacket(INetHandler var1) {
      super.processPacket((INetHandlerPlayServer)var1);
   }
}
