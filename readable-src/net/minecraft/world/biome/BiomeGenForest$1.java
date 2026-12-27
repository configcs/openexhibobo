package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BiomeGenForest$1 extends BiomeGenMutated {
   BiomeGenForest$1(BiomeGenForest var1, int var2, BiomeGenBase var3) {
      super(var2, var3);
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      this.baseBiome.decorate(var1, var2, var3);
   }
}
