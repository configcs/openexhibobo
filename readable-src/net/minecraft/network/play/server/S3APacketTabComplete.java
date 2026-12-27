package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S3APacketTabComplete implements Packet {
   public String[] matches;

   public S3APacketTabComplete() {
   }

   public S3APacketTabComplete(String[] var1) {
      this.matches = var1;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.matches = new String[var1.readVarIntFromBuffer()];
      int var3 = 0;
      if (var3 < this.matches.length) {
         this.matches[var3] = var1.readStringFromBuffer(32767);
         ++var3;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.matches.length);
      String[] var3 = this.matches;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         String var6 = var3[var5];
         var1.writeString(var6);
         ++var5;
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleTabComplete(this);
   }

   public String[] o() {
      return this.matches;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
