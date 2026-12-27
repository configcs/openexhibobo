package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S13PacketDestroyEntities implements Packet {
   public int[] entityIDs;

   public S13PacketDestroyEntities() {
   }

   public S13PacketDestroyEntities(int[] var1) {
      this.entityIDs = var1;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.entityIDs = new int[var1.readVarIntFromBuffer()];
      int var3 = 0;
      if (var3 < this.entityIDs.length) {
         this.entityIDs[var3] = var1.readVarIntFromBuffer();
         ++var3;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.entityIDs.length);
      int var3 = 0;
      if (var3 < this.entityIDs.length) {
         var1.writeVarIntToBuffer(this.entityIDs[var3]);
         ++var3;
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleDestroyEntities(this);
   }

   public int[] getEntityIDs() {
      return this.entityIDs;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
