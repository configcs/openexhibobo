package net.minecraft.world;

import net.minecraft.util.BlockPos;

public class Teleporter$PortalPosition extends BlockPos {
   public long lastUpdateTime;

   public Teleporter$PortalPosition(final Teleporter var1, BlockPos var2, long var3) {
      super(var2.getX(), var2.getY(), var2.getZ());
      this.lastUpdateTime = var3;
   }
}
