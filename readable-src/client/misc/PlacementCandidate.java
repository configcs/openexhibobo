package client.misc;

import net.minecraft.util.BlockPos;

public class PlacementCandidate {
   public final BlockPos blockPos;
   public final double distanceSq;

   public PlacementCandidate(BlockPos var1, double var2) {
      this.blockPos = var1;
      this.distanceSq = var2;
   }
}
