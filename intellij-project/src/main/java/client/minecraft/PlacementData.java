package client.minecraft;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class PlacementData {
   public final float targetYaw;
   public final float targetPitch;
   final BlockPos blockPos;
   final EnumFacing facing;

   public PlacementData(float var1, float var2, BlockPos var3, EnumFacing var4) {
      this.targetYaw = var1;
      this.targetPitch = var2;
      this.blockPos = var3;
      this.facing = var4;
   }
}
