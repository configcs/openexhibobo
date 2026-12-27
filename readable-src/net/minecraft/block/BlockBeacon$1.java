package net.minecraft.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

public class BlockBeacon$1 implements Runnable {
   final World W;
   final BlockPos S;

   BlockBeacon$1(World var1, BlockPos var2) {
      this.W = var1;
      this.S = var2;
   }

   public void run() {
      Chunk var2 = this.W.getChunkFromBlockCoords(this.S);

      for(int var3 = this.S.getY() - 1; var3 >= 0; --var3) {
         BlockPos var4 = new BlockPos(this.S.getX(), var3, this.S.getZ());
         if (!var2.canSeeSky(var4)) {
            break;
         }

         IBlockState var5 = this.W.getBlockState(var4);
         if (var5.getBlock() == Blocks.beacon) {
            ((WorldServer)this.W).addScheduledTask(new BlockBeacon$1$1(this, var4));
         }
      }

   }
}
