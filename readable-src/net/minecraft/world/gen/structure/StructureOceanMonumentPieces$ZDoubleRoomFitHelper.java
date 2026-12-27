package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$ZDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$ZDoubleRoomFitHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      return var1.V[EnumFacing.NORTH.getIndex()] && !var1.A[EnumFacing.NORTH.getIndex()].k;
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      StructureOceanMonumentPieces$RoomDefinition var4 = var2;
      if (!var2.V[EnumFacing.NORTH.getIndex()] || var2.A[EnumFacing.NORTH.getIndex()].k) {
         var4 = var2.A[EnumFacing.SOUTH.getIndex()];
      }

      var4.k = true;
      var4.A[EnumFacing.NORTH.getIndex()].k = true;
      return new StructureOceanMonumentPieces$DoubleZRoom(var1, var4, var3);
   }
}
