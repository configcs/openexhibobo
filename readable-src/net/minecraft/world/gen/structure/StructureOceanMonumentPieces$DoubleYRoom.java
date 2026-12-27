package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$DoubleYRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$DoubleYRoom() {
   }

   public StructureOceanMonumentPieces$DoubleYRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 1, 2, 1);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.R.j / 25 > 0) {
         this.L(var1, var3, 0, 0, this.R.V[EnumFacing.DOWN.getIndex()]);
      }

      StructureOceanMonumentPieces$RoomDefinition var5 = this.R.A[EnumFacing.UP.getIndex()];
      if (var5.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 8, 1, 6, 8, 6, c);
      }

      this.fillWithBlocks(var1, var3, 0, 4, 0, 0, 4, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 7, 4, 0, 7, 4, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 4, 0, 6, 4, 0, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 4, 7, 6, 4, 7, P, P, false);
      this.fillWithBlocks(var1, var3, 2, 4, 1, 2, 4, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 4, 2, 1, 4, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 4, 1, 5, 4, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 6, 4, 2, 6, 4, 2, P, P, false);
      this.fillWithBlocks(var1, var3, 2, 4, 5, 2, 4, 6, P, P, false);
      this.fillWithBlocks(var1, var3, 1, 4, 5, 1, 4, 5, P, P, false);
      this.fillWithBlocks(var1, var3, 5, 4, 5, 5, 4, 6, P, P, false);
      this.fillWithBlocks(var1, var3, 6, 4, 5, 6, 4, 5, P, P, false);
      StructureOceanMonumentPieces$RoomDefinition var6 = this.R;

      for(int var7 = 1; var7 <= 5; var7 += 4) {
         byte var8 = 0;
         if (var6.V[EnumFacing.SOUTH.getIndex()]) {
            this.fillWithBlocks(var1, var3, 2, var7, var8, 2, var7 + 2, var8, P, P, false);
            this.fillWithBlocks(var1, var3, 5, var7, var8, 5, var7 + 2, var8, P, P, false);
            this.fillWithBlocks(var1, var3, 3, var7 + 2, var8, 4, var7 + 2, var8, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, 0, var7, var8, 7, var7 + 2, var8, P, P, false);
            this.fillWithBlocks(var1, var3, 0, var7 + 1, var8, 7, var7 + 1, var8, c, c, false);
         }

         var8 = 7;
         if (var6.V[EnumFacing.NORTH.getIndex()]) {
            this.fillWithBlocks(var1, var3, 2, var7, var8, 2, var7 + 2, var8, P, P, false);
            this.fillWithBlocks(var1, var3, 5, var7, var8, 5, var7 + 2, var8, P, P, false);
            this.fillWithBlocks(var1, var3, 3, var7 + 2, var8, 4, var7 + 2, var8, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, 0, var7, var8, 7, var7 + 2, var8, P, P, false);
            this.fillWithBlocks(var1, var3, 0, var7 + 1, var8, 7, var7 + 1, var8, c, c, false);
         }

         byte var9 = 0;
         if (var6.V[EnumFacing.WEST.getIndex()]) {
            this.fillWithBlocks(var1, var3, var9, var7, 2, var9, var7 + 2, 2, P, P, false);
            this.fillWithBlocks(var1, var3, var9, var7, 5, var9, var7 + 2, 5, P, P, false);
            this.fillWithBlocks(var1, var3, var9, var7 + 2, 3, var9, var7 + 2, 4, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, var9, var7, 0, var9, var7 + 2, 7, P, P, false);
            this.fillWithBlocks(var1, var3, var9, var7 + 1, 0, var9, var7 + 1, 7, c, c, false);
         }

         var9 = 7;
         if (var6.V[EnumFacing.EAST.getIndex()]) {
            this.fillWithBlocks(var1, var3, var9, var7, 2, var9, var7 + 2, 2, P, P, false);
            this.fillWithBlocks(var1, var3, var9, var7, 5, var9, var7 + 2, 5, P, P, false);
            this.fillWithBlocks(var1, var3, var9, var7 + 2, 3, var9, var7 + 2, 4, P, P, false);
         } else {
            this.fillWithBlocks(var1, var3, var9, var7, 0, var9, var7 + 2, 7, P, P, false);
            this.fillWithBlocks(var1, var3, var9, var7 + 1, 0, var9, var7 + 1, 7, c, c, false);
         }

         var6 = var5;
      }

      return true;
   }
}
