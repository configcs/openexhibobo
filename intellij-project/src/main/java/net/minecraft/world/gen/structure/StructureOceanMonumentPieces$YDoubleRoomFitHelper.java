package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$YDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$YDoubleRoomFitHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      return var1.V[EnumFacing.UP.getIndex()] && !var1.A[EnumFacing.UP.getIndex()].k;
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      var2.k = true;
      var2.A[EnumFacing.UP.getIndex()].k = true;
      return new StructureOceanMonumentPieces$DoubleYRoom(var1, var2, var3);
   }
}
