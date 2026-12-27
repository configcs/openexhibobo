package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class S33PacketUpdateSign implements Packet {
   public World world;
   public BlockPos blockPos;
   public IChatComponent[] lines;

   public S33PacketUpdateSign() {
   }

   public S33PacketUpdateSign(World var1, BlockPos var2, IChatComponent[] var3) {
      this.world = var1;
      this.blockPos = var2;
      this.lines = new IChatComponent[]{var3[0], var3[1], var3[2], var3[3]};
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.blockPos = var1.readBlockPos();
      this.lines = new IChatComponent[4];
      int var3 = 0;
      if (var3 < 4) {
         this.lines[var3] = var1.readChatComponent();
         ++var3;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeBlockPos(this.blockPos);
      int var3 = 0;
      if (var3 < 4) {
         var1.writeChatComponent(this.lines[var3]);
         ++var3;
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleUpdateSign(this);
   }

   public BlockPos getPos() {
      return this.blockPos;
   }

   public IChatComponent[] getLines() {
      return this.lines;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
