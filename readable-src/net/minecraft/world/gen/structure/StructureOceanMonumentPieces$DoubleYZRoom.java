package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$DoubleYZRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$DoubleYZRoom() {
   }

   public StructureOceanMonumentPieces$DoubleYZRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 1, 2, 2);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      StructureOceanMonumentPieces$RoomDefinition var5 = this.R.A[EnumFacing.NORTH.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition var6 = this.R;
      StructureOceanMonumentPieces$RoomDefinition var7 = var5.A[EnumFacing.UP.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition var8 = var6.A[EnumFacing.UP.getIndex()];
      if (this.R.j / 25 > 0) {
         this.L(var1, var3, 0, 8, var5.V[EnumFacing.DOWN.getIndex()]);
         this.L(var1, var3, 0, 0, var6.V[EnumFacing.DOWN.getIndex()]);
      }

      if (var8.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 8, 1, 6, 8, 7, c);
      }

      if (var7.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 8, 8, 6, 8, 14, c);
      }

      for(int var9 = 1; var9 <= 7; ++var9) {
         IBlockState var10 = P;
         if (var9 == 2 || var9 == 6) {
            var10 = c;
         }

         this.fillWithBlocks(var1, var3, 0, var9, 0, 0, var9, 15, var10, var10, false);
         this.fillWithBlocks(var1, var3, 7, var9, 0, 7, var9, 15, var10, var10, false);
         this.fillWithBlocks(var1, var3, 1, var9, 0, 6, var9, 0, var10, var10, false);
         this.fillWithBlocks(var1, var3, 1, var9, 15, 6, var9, 15, var10, var10, false);
      }

      for(int var11 = 1; var11 <= 7; ++var11) {
         IBlockState var12 = i;
         if (var11 == 2 || var11 == 6) {
            var12 = M;
         }

         this.fillWithBlocks(var1, var3, 3, var11, 7, 4, var11, 8, var12, var12, false);
      }

      if (var6.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 3, 1, 0, 4, 2, 0, false);
      }

      if (var6.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 7, 1, 3, 7, 2, 4, false);
      }

      if (var6.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 1, 3, 0, 2, 4, false);
      }

      if (var5.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 3, 1, 15, 4, 2, 15, false);
      }

      if (var5.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 1, 11, 0, 2, 12, false);
      }

      if (var5.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 7, 1, 11, 7, 2, 12, false);
      }

      if (var8.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 3, 5, 0, 4, 6, 0, false);
      }

      if (var8.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 7, 5, 3, 7, 6, 4, false);
         this.fillWithBlocks(var1, var3, 5, 4, 2, 6, 4, 5, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 1, 2, 6, 3, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 1, 5, 6, 3, 5, P, P, false);
      }

      if (var8.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 5, 3, 0, 6, 4, false);
         this.fillWithBlocks(var1, var3, 1, 4, 2, 2, 4, 5, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 1, 2, 1, 3, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 1, 5, 1, 3, 5, P, P, false);
      }

      if (var7.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 3, 5, 15, 4, 6, 15, false);
      }

      if (var7.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 5, 11, 0, 6, 12, false);
         this.fillWithBlocks(var1, var3, 1, 4, 10, 2, 4, 13, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 1, 10, 1, 3, 10, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 1, 13, 1, 3, 13, P, P, false);
      }

      if (var7.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 7, 5, 11, 7, 6, 12, false);
         this.fillWithBlocks(var1, var3, 5, 4, 10, 6, 4, 13, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 1, 10, 6, 3, 10, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 1, 13, 6, 3, 13, P, P, false);
      }

      return true;
   }
}
