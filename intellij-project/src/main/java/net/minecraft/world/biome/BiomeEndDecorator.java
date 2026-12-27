package net.minecraft.world.biome;

import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.feature.WorldGenSpikes;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeEndDecorator extends BiomeDecorator {
   public WorldGenerator spikeGen;

   public BiomeEndDecorator() {
      this.spikeGen = new WorldGenSpikes(Blocks.end_stone);
   }

   public void genDecorations(BiomeGenBase var1) {
      this.generateOres();
      if (this.randomGenerator.nextInt(5) == 0) {
         int var2 = this.randomGenerator.nextInt(16) + 8;
         int var3 = this.randomGenerator.nextInt(16) + 8;
         this.spikeGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.g.add(var2, 0, var3)));
      }

      if (this.g.getX() == 0 && this.g.getZ() == 0) {
         EntityDragon var4 = new EntityDragon(this.currentWorld);
         var4.setLocationAndAngles((double)0.0F, (double)128.0F, (double)0.0F, this.randomGenerator.nextFloat() * 360.0F, 0.0F);
         this.currentWorld.spawnEntityInWorld(var4);
      }

   }
}
