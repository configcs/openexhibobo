package net.minecraft.world.gen.structure;

import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$RoomDefinition {
   int j;
   StructureOceanMonumentPieces$RoomDefinition[] A = new StructureOceanMonumentPieces$RoomDefinition[6];
   boolean[] V = new boolean[6];
   boolean k;
   boolean U;
   int N;

   public StructureOceanMonumentPieces$RoomDefinition(int var1) {
      this.j = var1;
   }

   public void N(EnumFacing var1, StructureOceanMonumentPieces$RoomDefinition var2) {
      this.A[var1.getIndex()] = var2;
      var2.A[var1.getOpposite().getIndex()] = this;
   }

   public void Y() {
      for(int var2 = 0; var2 < 6; ++var2) {
         this.V[var2] = this.A[var2] != null;
      }

   }

   public boolean N(int var1) {
      if (this.U) {
         return true;
      } else {
         this.N = var1;

         for(int var3 = 0; var3 < 6; ++var3) {
            if (this.A[var3] != null && this.V[var3] && this.A[var3].N != var1 && this.A[var3].N(var1)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean d() {
      return this.j >= 75;
   }

   public int z() {
      int var2 = 0;

      for(int var3 = 0; var3 < 6; ++var3) {
         if (this.V[var3]) {
            ++var2;
         }
      }

      return var2;
   }
}
