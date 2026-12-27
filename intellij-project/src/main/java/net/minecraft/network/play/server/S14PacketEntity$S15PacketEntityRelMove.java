package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S14PacketEntity$S15PacketEntityRelMove extends S14PacketEntity {
   public S14PacketEntity$S15PacketEntityRelMove() {
   }

   public S14PacketEntity$S15PacketEntityRelMove(int var1, byte var2, byte var3, byte var4, boolean var5) {
      super(var1);
      this.T = var2;
      this.A = var3;
      this.X = var4;
      this.b = var5;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      super.readPacketData(var1);
      this.T = var1.readByte();
      this.A = var1.readByte();
      this.X = var1.readByte();
      this.b = var1.readBoolean();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      super.writePacketData(var1);
      var1.writeByte(this.T);
      var1.writeByte(this.A);
      var1.writeByte(this.X);
      var1.writeBoolean(this.b);
   }

   public void processPacket(INetHandler var1) {
      super.processPacket((INetHandlerPlayClient)var1);
   }
}
