package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$FitSimpleRoomHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$FitSimpleRoomHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      return true;
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      var2.k = true;
      return new StructureOceanMonumentPieces$SimpleRoom(var1, var2, var3);
   }
}
