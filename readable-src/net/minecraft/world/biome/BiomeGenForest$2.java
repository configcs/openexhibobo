package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenForest$2 extends BiomeGenMutated {
   BiomeGenForest$2(BiomeGenForest var1, int var2, BiomeGenBase var3) {
      super(var2, var3);
   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return var1.nextBoolean() ? BiomeGenForest.Cr : BiomeGenForest.C8;
   }
}
