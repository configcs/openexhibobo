package client.minecraft;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class BlockPosFacing {
   public final BlockPos blockPos;
   public final EnumFacing facing;

   public BlockPosFacing(BlockPos var1, EnumFacing var2) {
      this.blockPos = var1;
      this.facing = var2;
   }
}
