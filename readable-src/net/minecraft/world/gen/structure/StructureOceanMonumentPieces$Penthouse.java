package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$Penthouse extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$Penthouse() {
   }

   public StructureOceanMonumentPieces$Penthouse(EnumFacing var1, StructureBoundingBox var2) {
      super(var1, var2);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      this.fillWithBlocks(var1, var3, 2, -1, 2, 11, -1, 11, P, P, false);
      this.fillWithBlocks(var1, var3, 0, -1, 0, 1, -1, 11, c, c, false);
      this.fillWithBlocks(var1, var3, 12, -1, 0, 13, -1, 11, c, c, false);
      this.fillWithBlocks(var1, var3, 2, -1, 0, 11, -1, 1, c, c, false);
      this.fillWithBlocks(var1, var3, 2, -1, 12, 11, -1, 13, c, c, false);
      this.fillWithBlocks(var1, var3, 0, 0, 0, 0, 0, 13, P, P, false);
      this.fillWithBlocks(var1, var3, 13, 0, 0, 13, 0, 13, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 0, 0, 12, 0, 0, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 0, 13, 12, 0, 13, P, P, false);

      for(int var5 = 2; var5 <= 11; var5 += 3) {
         this.setBlockState(var1, M, 0, 0, var5, var3);
         this.setBlockState(var1, M, 13, 0, var5, var3);
         this.setBlockState(var1, M, var5, 0, 0, var3);
      }

      this.fillWithBlocks(var1, var3, 2, 0, 3, 4, 0, 9, P, P, false);
      this.fillWithBlocks(var1, var3, 9, 0, 3, 11, 0, 9, P, P, false);
      this.fillWithBlocks(var1, var3, 4, 0, 9, 9, 0, 11, P, P, false);
      this.setBlockState(var1, P, 5, 0, 8, var3);
      this.setBlockState(var1, P, 8, 0, 8, var3);
      this.setBlockState(var1, P, 10, 0, 10, var3);
      this.setBlockState(var1, P, 3, 0, 10, var3);
      this.fillWithBlocks(var1, var3, 3, 0, 3, 3, 0, 7, i, i, false);
      this.fillWithBlocks(var1, var3, 10, 0, 3, 10, 0, 7, i, i, false);
      this.fillWithBlocks(var1, var3, 6, 0, 10, 7, 0, 10, i, i, false);
      byte var8 = 3;

      for(int var6 = 0; var6 < 2; ++var6) {
         for(int var7 = 2; var7 <= 8; var7 += 3) {
            this.fillWithBlocks(var1, var3, var8, 0, var7, var8, 2, var7, P, P, false);
         }

         var8 = 10;
      }

      this.fillWithBlocks(var1, var3, 5, 0, 10, 5, 2, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 8, 0, 10, 8, 2, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 6, -1, 7, 7, -1, 8, i, i, false);
      this.L(var1, var3, 6, -1, 3, 7, -1, 4, false);
      this.u(var1, var3, 6, 1, 6);
      return true;
   }
}
