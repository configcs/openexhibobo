package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$XYDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$XYDoubleRoomFitHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      if (var1.V[EnumFacing.EAST.getIndex()] && !var1.A[EnumFacing.EAST.getIndex()].k && var1.V[EnumFacing.UP.getIndex()] && !var1.A[EnumFacing.UP.getIndex()].k) {
         StructureOceanMonumentPieces$RoomDefinition var2 = var1.A[EnumFacing.EAST.getIndex()];
         return var2.V[EnumFacing.UP.getIndex()] && !var2.A[EnumFacing.UP.getIndex()].k;
      } else {
         return false;
      }
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      var2.k = true;
      var2.A[EnumFacing.EAST.getIndex()].k = true;
      var2.A[EnumFacing.UP.getIndex()].k = true;
      var2.A[EnumFacing.EAST.getIndex()].A[EnumFacing.UP.getIndex()].k = true;
      return new StructureOceanMonumentPieces$DoubleXYRoom(var1, var2, var3);
   }
}
