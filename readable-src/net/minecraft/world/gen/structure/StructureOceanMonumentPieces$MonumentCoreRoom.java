package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$MonumentCoreRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$MonumentCoreRoom() {
   }

   public StructureOceanMonumentPieces$MonumentCoreRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 2, 2, 2);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      this.b(var1, var3, 1, 8, 0, 14, 8, 14, c);
      byte var5 = 7;
      IBlockState var6 = P;
      this.fillWithBlocks(var1, var3, 0, var5, 0, 0, var5, 15, var6, var6, false);
      this.fillWithBlocks(var1, var3, 15, var5, 0, 15, var5, 15, var6, var6, false);
      this.fillWithBlocks(var1, var3, 1, var5, 0, 15, var5, 0, var6, var6, false);
      this.fillWithBlocks(var1, var3, 1, var5, 15, 14, var5, 15, var6, var6, false);

      for(int var8 = 1; var8 <= 6; ++var8) {
         var6 = P;
         if (var8 == 2 || var8 == 6) {
            var6 = c;
         }

         for(int var7 = 0; var7 <= 15; var7 += 15) {
            this.fillWithBlocks(var1, var3, var7, var8, 0, var7, var8, 1, var6, var6, false);
            this.fillWithBlocks(var1, var3, var7, var8, 6, var7, var8, 9, var6, var6, false);
            this.fillWithBlocks(var1, var3, var7, var8, 14, var7, var8, 15, var6, var6, false);
         }

         this.fillWithBlocks(var1, var3, 1, var8, 0, 1, var8, 0, var6, var6, false);
         this.fillWithBlocks(var1, var3, 6, var8, 0, 9, var8, 0, var6, var6, false);
         this.fillWithBlocks(var1, var3, 14, var8, 0, 14, var8, 0, var6, var6, false);
         this.fillWithBlocks(var1, var3, 1, var8, 15, 14, var8, 15, var6, var6, false);
      }

      this.fillWithBlocks(var1, var3, 6, 3, 6, 9, 6, 9, i, i, false);
      this.fillWithBlocks(var1, var3, 7, 4, 7, 8, 5, 8, Blocks.gold_block.getDefaultState(), Blocks.gold_block.getDefaultState(), false);

      for(int var9 = 3; var9 <= 6; var9 += 3) {
         for(int var11 = 6; var11 <= 9; var11 += 3) {
            this.setBlockState(var1, M, var11, var9, 6, var3);
            this.setBlockState(var1, M, var11, var9, 9, var3);
         }
      }

      this.fillWithBlocks(var1, var3, 5, 1, 6, 5, 2, 6, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 1, 9, 5, 2, 9, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 1, 6, 10, 2, 6, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 1, 9, 10, 2, 9, P, P, false);
      this.fillWithBlocks(var1, var3, 6, 1, 5, 6, 2, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 9, 1, 5, 9, 2, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 6, 1, 10, 6, 2, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 9, 1, 10, 9, 2, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 2, 5, 5, 6, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 2, 10, 5, 6, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 2, 5, 10, 6, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 2, 10, 10, 6, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 7, 1, 5, 7, 6, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 7, 1, 10, 7, 6, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 7, 9, 5, 7, 14, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 7, 9, 10, 7, 14, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 7, 5, 6, 7, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 7, 10, 6, 7, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 9, 7, 5, 14, 7, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 9, 7, 10, 14, 7, 10, P, P, false);
      this.fillWithBlocks(var1, var3, 2, 1, 2, 2, 1, 3, P, P, false);
      this.fillWithBlocks(var1, var3, 3, 1, 2, 3, 1, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 13, 1, 2, 13, 1, 3, P, P, false);
      this.fillWithBlocks(var1, var3, 12, 1, 2, 12, 1, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 2, 1, 12, 2, 1, 13, P, P, false);
      this.fillWithBlocks(var1, var3, 3, 1, 13, 3, 1, 13, P, P, false);
      this.fillWithBlocks(var1, var3, 13, 1, 12, 13, 1, 13, P, P, false);
      this.fillWithBlocks(var1, var3, 12, 1, 13, 12, 1, 13, P, P, false);
      return true;
   }
}
