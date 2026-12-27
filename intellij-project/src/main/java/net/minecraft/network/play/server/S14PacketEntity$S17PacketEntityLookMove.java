package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S14PacketEntity$S17PacketEntityLookMove extends S14PacketEntity {
   public S14PacketEntity$S17PacketEntityLookMove() {
      this.w = true;
   }

   public S14PacketEntity$S17PacketEntityLookMove(int var1, byte var2, byte var3, byte var4, byte var5, byte var6, boolean var7) {
      super(var1);
      this.T = var2;
      this.A = var3;
      this.X = var4;
      this.s = var5;
      this.L = var6;
      this.b = var7;
      this.w = true;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      super.readPacketData(var1);
      this.T = var1.readByte();
      this.A = var1.readByte();
      this.X = var1.readByte();
      this.s = var1.readByte();
      this.L = var1.readByte();
      this.b = var1.readBoolean();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      super.writePacketData(var1);
      var1.writeByte(this.T);
      var1.writeByte(this.A);
      var1.writeByte(this.X);
      var1.writeByte(this.s);
      var1.writeByte(this.L);
      var1.writeBoolean(this.b);
   }

   public void processPacket(INetHandler var1) {
      super.processPacket((INetHandlerPlayClient)var1);
   }
}
