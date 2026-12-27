package net.minecraft.world.biome;

import net.minecraft.util.BlockPos;

public class BiomeColorHelper$1 implements BiomeColorHelper$ColorResolver {
   public int getColorAtPos(BiomeGenBase var1, BlockPos var2) {
      return var1.getGrassColorAtPos(var2);
   }
}
