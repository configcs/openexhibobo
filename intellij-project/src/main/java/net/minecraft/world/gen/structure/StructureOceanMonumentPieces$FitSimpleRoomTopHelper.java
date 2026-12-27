package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$FitSimpleRoomTopHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$FitSimpleRoomTopHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      return !var1.V[EnumFacing.WEST.getIndex()] && !var1.V[EnumFacing.EAST.getIndex()] && !var1.V[EnumFacing.NORTH.getIndex()] && !var1.V[EnumFacing.SOUTH.getIndex()] && !var1.V[EnumFacing.UP.getIndex()];
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      var2.k = true;
      return new StructureOceanMonumentPieces$SimpleTopRoom(var1, var2, var3);
   }
}
