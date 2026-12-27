package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$SimpleTopRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$SimpleTopRoom() {
   }

   public StructureOceanMonumentPieces$SimpleTopRoom(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      super(1, var1, var2, 1, 1, 1);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.R.j / 25 > 0) {
         this.L(var1, var3, 0, 0, this.R.V[EnumFacing.DOWN.getIndex()]);
      }

      if (this.R.A[EnumFacing.UP.getIndex()] == null) {
         this.b(var1, var3, 1, 4, 1, 6, 4, 6, c);
      }

      for(int var5 = 1; var5 <= 6; ++var5) {
         for(int var6 = 1; var6 <= 6; ++var6) {
            if (var2.nextInt(3) != 0) {
               int var7 = 2 + (var2.nextInt(4) == 0 ? 0 : 1);
               this.fillWithBlocks(var1, var3, var5, var7, var6, var5, 3, var6, Blocks.sponge.getStateFromMeta(1), Blocks.sponge.getStateFromMeta(1), false);
            }
         }
      }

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

      return true;
   }
}
