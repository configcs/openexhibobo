package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$XDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$XDoubleRoomFitHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      return var1.V[EnumFacing.EAST.getIndex()] && !var1.A[EnumFacing.EAST.getIndex()].k;
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      var2.k = true;
      var2.A[EnumFacing.EAST.getIndex()].k = true;
      return new StructureOceanMonumentPieces$DoubleXRoom(var1, var2, var3);
   }
}
