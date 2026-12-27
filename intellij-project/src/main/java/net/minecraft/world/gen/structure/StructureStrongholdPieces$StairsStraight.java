package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureStrongholdPieces$StairsStraight extends StructureStrongholdPieces$Stronghold {
   public StructureStrongholdPieces$StairsStraight() {
   }

   public StructureStrongholdPieces$StairsStraight(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.x = this.getRandomDoor(var2);
      this.boundingBox = var3;
   }

   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      this.E((StructureStrongholdPieces$Stairs2)var1, var2, var3, 1, 1);
   }

   public static StructureStrongholdPieces$StairsStraight e(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5, int var6) {
      StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -1, -7, 0, 5, 11, 8, var5);
      return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(var0, var7) == null ? new StructureStrongholdPieces$StairsStraight(var6, var1, var7, var5) : null;
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      } else {
         this.fillWithRandomizedBlocks(var1, var3, 0, 0, 0, 4, 10, 7, true, var2, StructureStrongholdPieces.strongholdStones);
         this.placeDoor(var1, var2, var3, this.x, 1, 7, 0);
         this.placeDoor(var1, var2, var3, StructureStrongholdPieces$Stronghold$Door.OPENING, 1, 1, 7);
         int var5 = this.getMetadataWithOffset(Blocks.stone_stairs, 2);

         for(int var6 = 0; var6 < 6; ++var6) {
            this.setBlockState(var1, Blocks.stone_stairs.getStateFromMeta(var5), 1, 6 - var6, 1 + var6, var3);
            this.setBlockState(var1, Blocks.stone_stairs.getStateFromMeta(var5), 2, 6 - var6, 1 + var6, var3);
            this.setBlockState(var1, Blocks.stone_stairs.getStateFromMeta(var5), 3, 6 - var6, 1 + var6, var3);
            if (var6 < 5) {
               this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 1, 5 - var6, 1 + var6, var3);
               this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 2, 5 - var6, 1 + var6, var3);
               this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 3, 5 - var6, 1 + var6, var3);
            }
         }

         return true;
      }
   }
}
