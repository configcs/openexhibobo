package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$DoubleXRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$DoubleXRoom() {
   }

   public StructureOceanMonumentPieces$DoubleXRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 2, 1, 1);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      StructureOceanMonumentPieces$RoomDefinition var4 = this.R.A[EnumFacing.EAST.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition var5 = this.R;
      if (this.R.j / 25 > 0) {
         this.L(var1, var3, 8, 0, var4.V[EnumFacing.DOWN.getIndex()]);
         this.L(var1, var3, 0, 0, var5.V[EnumFacing.DOWN.getIndex()]);
      }

      if (var5.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 4, 1, 7, 4, 6, c);
      }

      if (var4.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 8, 4, 1, 14, 4, 6, c);
      }

      this.fillWithBlocks(var1, var3, 0, 3, 0, 0, 3, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 15, 3, 0, 15, 3, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 3, 0, 15, 3, 0, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 3, 7, 14, 3, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 0, 2, 0, 0, 2, 7, c, c, false);
      this.fillWithBlocks(var1, var3, 15, 2, 0, 15, 2, 7, c, c, false);
      this.fillWithBlocks(var1, var3, 1, 2, 0, 15, 2, 0, c, c, false);
      this.fillWithBlocks(var1, var3, 1, 2, 7, 14, 2, 7, c, c, false);
      this.fillWithBlocks(var1, var3, 0, 1, 0, 0, 1, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 15, 1, 0, 15, 1, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 1, 0, 15, 1, 0, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 1, 7, 14, 1, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 1, 0, 10, 1, 4, P, P, false);
      this.fillWithBlocks(var1, var3, 6, 2, 0, 9, 2, 3, c, c, false);
      this.fillWithBlocks(var1, var3, 5, 3, 0, 10, 3, 4, P, P, false);
      this.setBlockState(var1, M, 6, 2, 3, var3);
      this.setBlockState(var1, M, 9, 2, 3, var3);
      if (var5.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 3, 1, 0, 4, 2, 0, false);
      }

      if (var5.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 3, 1, 7, 4, 2, 7, false);
      }

      if (var5.V[EnumFacing.WEST.getIndex()]) {
         this.L(var1, var3, 0, 1, 3, 0, 2, 4, false);
      }

      if (var4.V[EnumFacing.SOUTH.getIndex()]) {
         this.L(var1, var3, 11, 1, 0, 12, 2, 0, false);
      }

      if (var4.V[EnumFacing.NORTH.getIndex()]) {
         this.L(var1, var3, 11, 1, 7, 12, 2, 7, false);
      }

      if (var4.V[EnumFacing.EAST.getIndex()]) {
         this.L(var1, var3, 15, 1, 3, 15, 2, 4, false);
      }

      return true;
   }
}
