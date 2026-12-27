package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockSilverfish$EnumType;
import net.minecraft.block.BlockStoneBrick;
import net.minecraft.init.Blocks;

public class StructureStrongholdPieces$Stones extends StructureComponent$BlockSelector {
   public StructureStrongholdPieces$Stones() {
   }

   public void selectBlocks(Random var1, int var2, int var3, int var4, boolean var5) {
      if (var5) {
         float var7 = var1.nextFloat();
         if (var7 < 0.2F) {
            this.blockstate = Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.CRACKED_META);
         } else if (var7 < 0.5F) {
            this.blockstate = Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.MOSSY_META);
         } else if (var7 < 0.55F) {
            this.blockstate = Blocks.monster_egg.getStateFromMeta(BlockSilverfish$EnumType.STONEBRICK.getMetadata());
         } else {
            this.blockstate = Blocks.stonebrick.getDefaultState();
         }
      } else {
         this.blockstate = Blocks.air.getDefaultState();
      }

   }
}
