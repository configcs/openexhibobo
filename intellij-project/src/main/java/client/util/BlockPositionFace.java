package client.util;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class BlockPositionFace {
   public final BlockPos blockPos;
   public final EnumFacing facing;

   public BlockPositionFace(BlockPos var1, EnumFacing var2) {
      this.blockPos = var1;
      this.facing = var2;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }
}
