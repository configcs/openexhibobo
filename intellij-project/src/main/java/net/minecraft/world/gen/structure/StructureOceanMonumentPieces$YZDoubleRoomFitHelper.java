package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$YZDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPieces$YZDoubleRoomFitHelper() {
   }

   public boolean d(StructureOceanMonumentPieces$RoomDefinition var1) {
      if (var1.V[EnumFacing.NORTH.getIndex()] && !var1.A[EnumFacing.NORTH.getIndex()].k && var1.V[EnumFacing.UP.getIndex()] && !var1.A[EnumFacing.UP.getIndex()].k) {
         StructureOceanMonumentPieces$RoomDefinition var2 = var1.A[EnumFacing.NORTH.getIndex()];
         return var2.V[EnumFacing.UP.getIndex()] && !var2.A[EnumFacing.UP.getIndex()].k;
      } else {
         return false;
      }
   }

   public StructureOceanMonumentPieces$Piece x(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2, Random var3) {
      var2.k = true;
      var2.A[EnumFacing.NORTH.getIndex()].k = true;
      var2.A[EnumFacing.UP.getIndex()].k = true;
      var2.A[EnumFacing.NORTH.getIndex()].A[EnumFacing.UP.getIndex()].k = true;
      return new StructureOceanMonumentPieces$DoubleYZRoom(var1, var2, var3);
   }
}
