package net.minecraft.network.play.server;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.chunk.Chunk;

public class S22PacketMultiBlockChange$BlockUpdateData {
   public final short chunkPosCrammed;
   public final IBlockState blockState;
   final S22PacketMultiBlockChange P;

   public S22PacketMultiBlockChange$BlockUpdateData(final S22PacketMultiBlockChange var1, short var2, IBlockState var3) {
      this.P = var1;
      this.chunkPosCrammed = var2;
      this.blockState = var3;
   }

   public S22PacketMultiBlockChange$BlockUpdateData(final S22PacketMultiBlockChange var1, short var2, Chunk var3) {
      this.P = var1;
      this.chunkPosCrammed = var2;
      this.blockState = var3.getBlockState(this.getPos());
   }

   public BlockPos getPos() {
      return new BlockPos(this.P.chunkPosCoord.getBlock(this.chunkPosCrammed >> 12 & 15, this.chunkPosCrammed & 255, this.chunkPosCrammed >> 8 & 15));
   }

   public short C() {
      return this.chunkPosCrammed;
   }

   public IBlockState getBlockState() {
      return this.blockState;
   }
}
