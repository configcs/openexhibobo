package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$DoubleXYRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$DoubleXYRoom() {
   }

   public StructureOceanMonumentPieces$DoubleXYRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 2, 2, 1);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      StructureOceanMonumentPieces$RoomDefinition var5 = this.R.A[EnumFacing.EAST.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition var6 = this.R;
      StructureOceanMonumentPieces$RoomDefinition var7 = var6.A[EnumFacing.UP.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition var8 = var5.A[EnumFacing.UP.getIndex()];
      if (this.R.j / 25 > 0) {
         this.L(var1, var3, 8, 0, var5.V[EnumFacing.DOWN.getIndex()]);
         this.L(var1, var3, 0, 0, var6.V[EnumFacing.DOWN.getIndex()]);
      }

      if (var7.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 8, 1, 7, 8, 6, c);
      }

      if (var8.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 8, 8, 1, 14, 8, 6, c);
      }

      for(int var9 = 1; var9 <= 7; ++var9) {
         IBlockState var10 = P;
         if (var9 == 2 || var9 == 6) {
            var10 = c;
         }

         this.fillWithBlocks(var1, var3, 0, var9, 0, 0, var9, 7, var10, var10, false);
         this.fillWithBlocks(var1, var3, 15, var9, 0, 15, var9, 7, var10, var10, false);
         this.fillWithBlocks(var1, var3, 1, var9, 0, 15, var9, 0, var10, var10, false);
         this.fillWithBlocks(var1, var3, 1, var9, 7, 14, var9, 7, var10, var10, false);
      }

      this.fillWithBlocks(var1, var3, 2, 1, 3, 2, 7, 4, P, P, false);
      this.fillWithBlocks(var1, var3, 3, 1, 2, 4, 7, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 3, 1, 5, 4, 7, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 13, 1, 3, 13, 7, 4, P, P, false);
      this.fillWithBlocks(var1, var3, 11, 1, 2, 12, 7, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 11, 1, 5, 12, 7, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 1, 3, 5, 3, 4, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 1, 3, 10, 3, 4, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 7, 2, 10, 7, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 5, 2, 5, 7, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 5, 2, 10, 7, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 5, 5, 5, 7, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 10, 5, 5, 10, 7, 5, P, P, false);
      this.setBlockState(var1, P, 6, 6, 2, var3);
      this.setBlockState(var1, P, 9, 6, 2, var3);
      this.setBlockState(var1, P, 6, 6, 5, var3);
      this.setBlockState(var1, P, 9, 6, 5, var3);
      this.fillWithBlocks(var1, var3, 5, 4, 3, 6, 4, 4, P, P, false);
      this.fillWithBlocks(var1, var3, 9, 4, 3, 10, 4, 4, P, P, false);
      this.setBlockState(var1, M, 5, 4, 2, var3);
      this.setBlockState(var1, M, 5, 4, 5, var3);
      this.setBlockState(var1, M, 10, 4, 2, var3);
      this.setBlockState(var1, M, 10, 4, 5, var3);
      if (var6.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 3, 1, 0, 4, 2, 0, false);
      }

      if (var6.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 3, 1, 7, 4, 2, 7, false);
      }

      if (var6.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 1, 3, 0, 2, 4, false);
      }

      if (var5.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 11, 1, 0, 12, 2, 0, false);
      }

      if (var5.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 11, 1, 7, 12, 2, 7, false);
      }

      if (var5.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 15, 1, 3, 15, 2, 4, false);
      }

      if (var7.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 3, 5, 0, 4, 6, 0, false);
      }

      if (var7.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 3, 5, 7, 4, 6, 7, false);
      }

      if (var7.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 5, 3, 0, 6, 4, false);
      }

      if (var8.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 11, 5, 0, 12, 6, 0, false);
      }

      if (var8.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 11, 5, 7, 12, 6, 7, false);
      }

      if (var8.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 15, 5, 3, 15, 6, 4, false);
      }

      return true;
   }
}
