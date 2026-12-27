package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S14PacketEntity$S16PacketEntityLook extends S14PacketEntity {
   public S14PacketEntity$S16PacketEntityLook() {
      this.w = true;
   }

   public S14PacketEntity$S16PacketEntityLook(int var1, byte var2, byte var3, boolean var4) {
      super(var1);
      this.s = var2;
      this.L = var3;
      this.w = true;
      this.b = var4;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      super.readPacketData(var1);
      this.s = var1.readByte();
      this.L = var1.readByte();
      this.b = var1.readBoolean();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      super.writePacketData(var1);
      var1.writeByte(this.s);
      var1.writeByte(this.L);
      var1.writeBoolean(this.b);
   }

   public void processPacket(INetHandler var1) {
      super.processPacket((INetHandlerPlayClient)var1);
   }
}
