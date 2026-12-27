package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent$Serializer;

public class C12PacketUpdateSign implements Packet {
   public BlockPos pos;
   public IChatComponent[] lines;

   public C12PacketUpdateSign() {
   }

   public C12PacketUpdateSign(BlockPos var1, IChatComponent[] var2) {
      this.pos = var1;
      this.lines = new IChatComponent[]{var2[0], var2[1], var2[2], var2[3]};
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.pos = var1.readBlockPos();
      this.lines = new IChatComponent[4];

      for(int var3 = 0; var3 < 4; ++var3) {
         String var4 = var1.readStringFromBuffer(384);
         IChatComponent var5 = IChatComponent$Serializer.jsonToComponent(var4);
         this.lines[var3] = var5;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeBlockPos(this.pos);

      for(int var3 = 0; var3 < 4; ++var3) {
         IChatComponent var4 = this.lines[var3];
         String var5 = IChatComponent$Serializer.componentToJson(var4);
         var1.writeString(var5);
      }

   }

   public void processPacket(INetHandlerPlayServer var1) {
      var1.processUpdateSign(this);
   }

   public BlockPos getPosition() {
      return this.pos;
   }

   public IChatComponent[] getLines() {
      return this.lines;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
