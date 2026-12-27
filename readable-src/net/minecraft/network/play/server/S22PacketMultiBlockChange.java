package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;

public class S22PacketMultiBlockChange implements Packet {
   public ChunkCoordIntPair chunkPosCoord;
   public S22PacketMultiBlockChange$BlockUpdateData[] changedBlocks;

   public S22PacketMultiBlockChange() {
   }

   public S22PacketMultiBlockChange(int var1, short[] var2, Chunk var3) {
      this.chunkPosCoord = new ChunkCoordIntPair(var3.xPosition, var3.zPosition);
      this.changedBlocks = new S22PacketMultiBlockChange$BlockUpdateData[var1];
      int var5 = 0;
      if (var5 < this.changedBlocks.length) {
         this.changedBlocks[var5] = new S22PacketMultiBlockChange$BlockUpdateData(this, var2[var5], var3);
         ++var5;
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.chunkPosCoord = new ChunkCoordIntPair(var1.readInt(), var1.readInt());
      this.changedBlocks = new S22PacketMultiBlockChange$BlockUpdateData[var1.readVarIntFromBuffer()];
      int var3 = 0;
      if (var3 < this.changedBlocks.length) {
         this.changedBlocks[var3] = new S22PacketMultiBlockChange$BlockUpdateData(this, var1.readShort(), (IBlockState)Block.BLOCK_STATE_IDS.getByValue(var1.readVarIntFromBuffer()));
         ++var3;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeInt(this.chunkPosCoord.chunkXPos);
      var1.writeInt(this.chunkPosCoord.chunkZPos);
      var1.writeVarIntToBuffer(this.changedBlocks.length);
      S22PacketMultiBlockChange$BlockUpdateData[] var3 = this.changedBlocks;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         S22PacketMultiBlockChange$BlockUpdateData var6 = var3[var5];
         var1.writeShort(var6.C());
         var1.writeVarIntToBuffer(Block.BLOCK_STATE_IDS.get(var6.getBlockState()));
         ++var5;
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleMultiBlockChange(this);
   }

   public S22PacketMultiBlockChange$BlockUpdateData[] getChangedBlocks() {
      return this.changedBlocks;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
