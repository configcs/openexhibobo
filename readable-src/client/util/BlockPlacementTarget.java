package client.util;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;

public final class BlockPlacementTarget {
   public final BlockPos blockPos;
   public final Vec3 vec3;
   public final EnumFacing facing;

   public BlockPlacementTarget(BlockPos var1, Vec3 var2, EnumFacing var3) {
      this.blockPos = var1;
      this.vec3 = var2;
      this.facing = var3;
   }
}
