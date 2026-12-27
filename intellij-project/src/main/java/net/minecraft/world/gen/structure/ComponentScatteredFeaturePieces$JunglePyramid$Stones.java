package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.init.Blocks;

public class ComponentScatteredFeaturePieces$JunglePyramid$Stones extends StructureComponent$BlockSelector {
   public ComponentScatteredFeaturePieces$JunglePyramid$Stones() {
   }

   public void selectBlocks(Random var1, int var2, int var3, int var4, boolean var5) {
      if (var1.nextFloat() < 0.4F) {
         this.blockstate = Blocks.cobblestone.getDefaultState();
      } else {
         this.blockstate = Blocks.mossy_cobblestone.getDefaultState();
      }

   }
}
