package net.minecraft.world.gen.feature;

import net.minecraft.util.BlockPos;

public class WorldGenBigTree$FoliageCoordinates extends BlockPos {
   public final int v;

   public WorldGenBigTree$FoliageCoordinates(BlockPos var1, int var2) {
      super(var1.getX(), var1.getY(), var1.getZ());
      this.v = var2;
   }

   public int a() {
      return this.v;
   }
}
