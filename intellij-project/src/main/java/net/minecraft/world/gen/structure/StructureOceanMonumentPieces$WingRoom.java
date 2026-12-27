package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$WingRoom extends StructureOceanMonumentPieces$Piece {
   public int S;

   public StructureOceanMonumentPieces$WingRoom() {
   }

   public StructureOceanMonumentPieces$WingRoom(EnumFacing var1, StructureBoundingBox var2, int var3) {
      super(var1, var2);
      this.S = var3 & 1;
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.S == 0) {
         for(int var5 = 0; var5 < 4; ++var5) {
            this.fillWithBlocks(var1, var3, 10 - var5, 3 - var5, 20 - var5, 12 + var5, 3 - var5, 20, P, P, false);
         }

         this.fillWithBlocks(var1, var3, 7, 0, 6, 15, 0, 16, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 0, 6, 6, 3, 20, P, P, false);
         this.fillWithBlocks(var1, var3, 16, 0, 6, 16, 3, 20, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 1, 7, 7, 1, 20, P, P, false);
         this.fillWithBlocks(var1, var3, 15, 1, 7, 15, 1, 20, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 1, 6, 9, 3, 6, P, P, false);
         this.fillWithBlocks(var1, var3, 13, 1, 6, 15, 3, 6, P, P, false);
         this.fillWithBlocks(var1, var3, 8, 1, 7, 9, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 13, 1, 7, 14, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 9, 0, 5, 13, 0, 5, P, P, false);
         this.fillWithBlocks(var1, var3, 10, 0, 7, 12, 0, 7, i, i, false);
         this.fillWithBlocks(var1, var3, 8, 0, 10, 8, 0, 12, i, i, false);
         this.fillWithBlocks(var1, var3, 14, 0, 10, 14, 0, 12, i, i, false);

         for(int var9 = 18; var9 >= 7; var9 -= 3) {
            this.setBlockState(var1, M, 6, 3, var9, var3);
            this.setBlockState(var1, M, 16, 3, var9, var3);
         }

         this.setBlockState(var1, M, 10, 0, 10, var3);
         this.setBlockState(var1, M, 12, 0, 10, var3);
         this.setBlockState(var1, M, 10, 0, 12, var3);
         this.setBlockState(var1, M, 12, 0, 12, var3);
         this.setBlockState(var1, M, 8, 3, 6, var3);
         this.setBlockState(var1, M, 14, 3, 6, var3);
         this.setBlockState(var1, P, 4, 2, 4, var3);
         this.setBlockState(var1, M, 4, 1, 4, var3);
         this.setBlockState(var1, P, 4, 0, 4, var3);
         this.setBlockState(var1, P, 18, 2, 4, var3);
         this.setBlockState(var1, M, 18, 1, 4, var3);
         this.setBlockState(var1, P, 18, 0, 4, var3);
         this.setBlockState(var1, P, 4, 2, 18, var3);
         this.setBlockState(var1, M, 4, 1, 18, var3);
         this.setBlockState(var1, P, 4, 0, 18, var3);
         this.setBlockState(var1, P, 18, 2, 18, var3);
         this.setBlockState(var1, M, 18, 1, 18, var3);
         this.setBlockState(var1, P, 18, 0, 18, var3);
         this.setBlockState(var1, P, 9, 7, 20, var3);
         this.setBlockState(var1, P, 13, 7, 20, var3);
         this.fillWithBlocks(var1, var3, 6, 0, 21, 7, 4, 21, P, P, false);
         this.fillWithBlocks(var1, var3, 15, 0, 21, 16, 4, 21, P, P, false);
         this.u(var1, var3, 11, 2, 16);
      } else if (this.S == 1) {
         this.fillWithBlocks(var1, var3, 9, 3, 18, 13, 3, 20, P, P, false);
         this.fillWithBlocks(var1, var3, 9, 0, 18, 9, 2, 18, P, P, false);
         this.fillWithBlocks(var1, var3, 13, 0, 18, 13, 2, 18, P, P, false);
         byte var10 = 9;
         byte var6 = 20;
         byte var7 = 5;

         for(int var8 = 0; var8 < 2; ++var8) {
            this.setBlockState(var1, P, var10, var7 + 1, var6, var3);
            this.setBlockState(var1, M, var10, var7, var6, var3);
            this.setBlockState(var1, P, var10, var7 - 1, var6, var3);
            var10 = 13;
         }

         this.fillWithBlocks(var1, var3, 7, 3, 7, 15, 3, 14, P, P, false);
         var10 = 10;

         for(int var13 = 0; var13 < 2; ++var13) {
            this.fillWithBlocks(var1, var3, var10, 0, 10, var10, 6, 10, P, P, false);
            this.fillWithBlocks(var1, var3, var10, 0, 12, var10, 6, 12, P, P, false);
            this.setBlockState(var1, M, var10, 0, 10, var3);
            this.setBlockState(var1, M, var10, 0, 12, var3);
            this.setBlockState(var1, M, var10, 4, 10, var3);
            this.setBlockState(var1, M, var10, 4, 12, var3);
            var10 = 12;
         }

         var10 = 8;

         for(int var14 = 0; var14 < 2; ++var14) {
            this.fillWithBlocks(var1, var3, var10, 0, 7, var10, 2, 7, P, P, false);
            this.fillWithBlocks(var1, var3, var10, 0, 14, var10, 2, 14, P, P, false);
            var10 = 14;
         }

         this.fillWithBlocks(var1, var3, 8, 3, 8, 8, 3, 13, i, i, false);
         this.fillWithBlocks(var1, var3, 14, 3, 8, 14, 3, 13, i, i, false);
         this.u(var1, var3, 11, 5, 13);
      }

      return true;
   }
}
