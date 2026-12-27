package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenIcePath;
import net.minecraft.world.gen.feature.WorldGenIceSpike;
import net.minecraft.world.gen.feature.WorldGenTaiga2;

public class BiomeGenSnow extends BiomeGenBase {
   public boolean Kq;
   public WorldGenIceSpike K_ = new WorldGenIceSpike();
   public WorldGenIcePath K2 = new WorldGenIcePath(4);
   public static final String bb = " Spikes";
   public static final long eb = -7439293478790299649L;

   public BiomeGenSnow(int var1, boolean var2) {
      super(var1);
      this.Kq = var2;
      if (var2) {
         this.topBlock = Blocks.snow.getDefaultState();
      }

      this.spawnableCreatureList.clear();
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      if (this.Kq) {
         for(int var5 = 0; var5 < 3; ++var5) {
            int var6 = var2.nextInt(16) + 8;
            int var7 = var2.nextInt(16) + 8;
            this.K_.generate(var1, var2, var1.getHeight(var3.add(var6, 0, var7)));
         }

         for(int var8 = 0; var8 < 2; ++var8) {
            int var9 = var2.nextInt(16) + 8;
            int var10 = var2.nextInt(16) + 8;
            this.K2.generate(var1, var2, var1.getHeight(var3.add(var9, 0, var10)));
         }
      }

      super.decorate(var1, var2, var3);
   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return new WorldGenTaiga2(false);
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      BiomeGenBase var2 = (new BiomeGenSnow(var1, true)).E((int)eb, true).setBiomeName(this.biomeName + bb).setEnableSnow().setTemperatureRainfall(0.0F, 0.5F).setHeight(new BiomeGenBase$Height(this.minHeight + 0.1F, this.maxHeight + 0.1F));
      var2.minHeight = this.minHeight + 0.3F;
      var2.maxHeight = this.maxHeight + 0.4F;
      return var2;
   }
}
