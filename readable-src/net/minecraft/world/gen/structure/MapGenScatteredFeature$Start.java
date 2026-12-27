package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenScatteredFeature$Start extends StructureStart {
   public MapGenScatteredFeature$Start() {
   }

   public MapGenScatteredFeature$Start(World var1, Random var2, int var3, int var4) {
      super(var3, var4);
      BiomeGenBase var6 = var1.getBiomeGenForCoords(new BlockPos(var3 * 16 + 8, 0, var4 * 16 + 8));
      if (var6 != BiomeGenBase.jungle && var6 != BiomeGenBase.jungleHills) {
         if (var6 == BiomeGenBase.swampland) {
            ComponentScatteredFeaturePieces$SwampHut var8 = new ComponentScatteredFeaturePieces$SwampHut(var2, var3 * 16, var4 * 16);
            this.components.add(var8);
         } else if (var6 == BiomeGenBase.desert || var6 == BiomeGenBase.desertHills) {
            ComponentScatteredFeaturePieces$DesertPyramid var9 = new ComponentScatteredFeaturePieces$DesertPyramid(var2, var3 * 16, var4 * 16);
            this.components.add(var9);
         }
      } else {
         ComponentScatteredFeaturePieces$JunglePyramid var7 = new ComponentScatteredFeaturePieces$JunglePyramid(var2, var3 * 16, var4 * 16);
         this.components.add(var7);
      }

      this.updateBoundingBox();
   }
}
