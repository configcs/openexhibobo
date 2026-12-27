package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$SimpleRoom extends StructureOceanMonumentPieces$Piece {
   public int o;

   public StructureOceanMonumentPieces$SimpleRoom() {
   }

   public StructureOceanMonumentPieces$SimpleRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 1, 1, 1);
      this.o = var3.nextInt(3);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.R.j / 25 > 0) {
         this.L(var1, var3, 0, 0, this.R.V[EnumFacing.DOWN.getIndex()]);
      }

      if (this.R.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 4, 1, 6, 4, 6, c);
      }

      boolean var5 = this.o != 0 && var2.nextBoolean() && !this.R.V[EnumFacing.DOWN.getIndex()] && !this.R.V[EnumFacing.UP.getIndex()] && this.R.z() > 1;
      if (this.o == 0) {
         this.fillWithBlocks(var1, var3, 0, 1, 0, 2, 1, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 3, 0, 2, 3, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 2, 0, 0, 2, 2, c, c, false);
         this.fillWithBlocks(var1, var3, 1, 2, 0, 2, 2, 0, c, c, false);
         this.setBlockState(var1, M, 1, 2, 1, var3);
         this.fillWithBlocks(var1, var3, 5, 1, 0, 7, 1, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 5, 3, 0, 7, 3, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 2, 0, 7, 2, 2, c, c, false);
         this.fillWithBlocks(var1, var3, 5, 2, 0, 6, 2, 0, c, c, false);
         this.setBlockState(var1, M, 6, 2, 1, var3);
         this.fillWithBlocks(var1, var3, 0, 1, 5, 2, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 3, 5, 2, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 2, 5, 0, 2, 7, c, c, false);
         this.fillWithBlocks(var1, var3, 1, 2, 7, 2, 2, 7, c, c, false);
         this.setBlockState(var1, M, 1, 2, 6, var3);
         this.fillWithBlocks(var1, var3, 5, 1, 5, 7, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 5, 3, 5, 7, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 2, 5, 7, 2, 7, c, c, false);
         this.fillWithBlocks(var1, var3, 5, 2, 7, 6, 2, 7, c, c, false);
         this.setBlockState(var1, M, 6, 2, 6, var3);
         if (this.R.V[EnumFacing.SOUTH.getIndex()]) {
            this.fillWithBlocks(var1, var3, 3, 3, 0, 4, 3, 0, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, 3, 3, 0, 4, 3, 1, P, P, false);
            this.fillWithBlocks(var1, var3, 3, 2, 0, 4, 2, 0, c, c, false);
            this.fillWithBlocks(var1, var3, 3, 1, 0, 4, 1, 1, P, P, false);
         }

         if (this.R.V[EnumFacing.NORTH.getIndex()]) {
            this.fillWithBlocks(var1, var3, 3, 3, 7, 4, 3, 7, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, 3, 3, 6, 4, 3, 7, P, P, false);
            this.fillWithBlocks(var1, var3, 3, 2, 7, 4, 2, 7, c, c, false);
            this.fillWithBlocks(var1, var3, 3, 1, 6, 4, 1, 7, P, P, false);
         }

         if (this.R.V[EnumFacing.WEST.getIndex()]) {
            this.fillWithBlocks(var1, var3, 0, 3, 3, 0, 3, 4, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, 0, 3, 3, 1, 3, 4, P, P, false);
            this.fillWithBlocks(var1, var3, 0, 2, 3, 0, 2, 4, c, c, false);
            this.fillWithBlocks(var1, var3, 0, 1, 3, 1, 1, 4, P, P, false);
         }

         if (this.R.V[EnumFacing.EAST.getIndex()]) {
            this.fillWithBlocks(var1, var3, 7, 3, 3, 7, 3, 4, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, 6, 3, 3, 7, 3, 4, P, P, false);
            this.fillWithBlocks(var1, var3, 7, 2, 3, 7, 2, 4, c, c, false);
            this.fillWithBlocks(var1, var3, 6, 1, 3, 7, 1, 4, P, P, false);
         }
      } else if (this.o == 1) {
         this.fillWithBlocks(var1, var3, 2, 1, 2, 2, 3, 2, P, P, false);
         this.fillWithBlocks(var1, var3, 2, 1, 5, 2, 3, 5, P, P, false);
         this.fillWithBlocks(var1, var3, 5, 1, 5, 5, 3, 5, P, P, false);
         this.fillWithBlocks(var1, var3, 5, 1, 2, 5, 3, 2, P, P, false);
         this.setBlockState(var1, M, 2, 2, 2, var3);
         this.setBlockState(var1, M, 2, 2, 5, var3);
         this.setBlockState(var1, M, 5, 2, 5, var3);
         this.setBlockState(var1, M, 5, 2, 2, var3);
         this.fillWithBlocks(var1, var3, 0, 1, 0, 1, 3, 0, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 1, 1, 0, 3, 1, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 1, 7, 1, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 1, 6, 0, 3, 6, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 1, 7, 7, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 1, 6, 7, 3, 6, P, P, false);
         this.fillWithBlocks(var1, var3, 6, 1, 0, 7, 3, 0, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 1, 1, 7, 3, 1, P, P, false);
         this.setBlockState(var1, c, 1, 2, 0, var3);
         this.setBlockState(var1, c, 0, 2, 1, var3);
         this.setBlockState(var1, c, 1, 2, 7, var3);
         this.setBlockState(var1, c, 0, 2, 6, var3);
         this.setBlockState(var1, c, 6, 2, 7, var3);
         this.setBlockState(var1, c, 7, 2, 6, var3);
         this.setBlockState(var1, c, 6, 2, 0, var3);
         this.setBlockState(var1, c, 7, 2, 1, var3);
         if (!this.R.V[EnumFacing.SOUTH.getIndex()]) {
            this.fillWithBlocks(var1, var3, 1, 3, 0, 6, 3, 0, P, P, false);
            this.fillWithBlocks(var1, var3, 1, 2, 0, 6, 2, 0, c, c, false);
            this.fillWithBlocks(var1, var3, 1, 1, 0, 6, 1, 0, P, P, false);
         }

         if (!this.R.V[EnumFacing.NORTH.getIndex()]) {
            this.fillWithBlocks(var1, var3, 1, 3, 7, 6, 3, 7, P, P, false);
            this.fillWithBlocks(var1, var3, 1, 2, 7, 6, 2, 7, c, c, false);
            this.fillWithBlocks(var1, var3, 1, 1, 7, 6, 1, 7, P, P, false);
         }

         if (!this.R.V[EnumFacing.WEST.getIndex()]) {
            this.fillWithBlocks(var1, var3, 0, 3, 1, 0, 3, 6, P, P, false);
            this.fillWithBlocks(var1, var3, 0, 2, 1, 0, 2, 6, c, c, false);
            this.fillWithBlocks(var1, var3, 0, 1, 1, 0, 1, 6, P, P, false);
         }

         if (!this.R.V[EnumFacing.EAST.getIndex()]) {
            this.fillWithBlocks(var1, var3, 7, 3, 1, 7, 3, 6, P, P, false);
            this.fillWithBlocks(var1, var3, 7, 2, 1, 7, 2, 6, c, c, false);
            this.fillWithBlocks(var1, var3, 7, 1, 1, 7, 1, 6, P, P, false);
         }
      } else if (this.o == 2) {
         this.fillWithBlocks(var1, var3, 0, 1, 0, 0, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 1, 0, 7, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 1, 0, 6, 1, 0, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 1, 7, 6, 1, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 2, 0, 0, 2, 7, i, i, false);
         this.fillWithBlocks(var1, var3, 7, 2, 0, 7, 2, 7, i, i, false);
         this.fillWithBlocks(var1, var3, 1, 2, 0, 6, 2, 0, i, i, false);
         this.fillWithBlocks(var1, var3, 1, 2, 7, 6, 2, 7, i, i, false);
         this.fillWithBlocks(var1, var3, 0, 3, 0, 0, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 7, 3, 0, 7, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 3, 0, 6, 3, 0, P, P, false);
         this.fillWithBlocks(var1, var3, 1, 3, 7, 6, 3, 7, P, P, false);
         this.fillWithBlocks(var1, var3, 0, 1, 3, 0, 2, 4, i, i, false);
         this.fillWithBlocks(var1, var3, 7, 1, 3, 7, 2, 4, i, i, false);
         this.fillWithBlocks(var1, var3, 3, 1, 0, 4, 2, 0, i, i, false);
         this.fillWithBlocks(var1, var3, 3, 1, 7, 4, 2, 7, i, i, false);
         if (this.R.V[EnumFacing.SOUTH.getIndex()]) {
            this.L(var1, var3, 3, 1, 0, 4, 2, 0, false);
         }

         if (this.R.V[EnumFacing.NORTH.getIndex()]) {
            this.L(var1, var3, 3, 1, 7, 4, 2, 7, false);
         }

         if (this.R.V[EnumFacing.WEST.getIndex()]) {
            this.L(var1, var3, 0, 1, 3, 0, 2, 4, false);
         }

         if (this.R.V[EnumFacing.EAST.getIndex()]) {
            this.L(var1, var3, 7, 1, 3, 7, 2, 4, false);
         }
      }

      if (var5) {
         this.fillWithBlocks(var1, var3, 3, 1, 3, 4, 1, 4, P, P, false);
         this.fillWithBlocks(var1, var3, 3, 2, 3, 4, 2, 4, c, c, false);
         this.fillWithBlocks(var1, var3, 3, 3, 3, 4, 3, 4, P, P, false);
      }

      return true;
   }
}
