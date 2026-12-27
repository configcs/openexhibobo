package net.minecraft.world.gen.structure;

public class StructureNetherBridgePieces$PieceWeight {
   public Class weightClass;
   public final int J;
   public int h;
   public int E;
   public boolean x;

   public StructureNetherBridgePieces$PieceWeight(Class var1, int var2, int var3, boolean var4) {
      this.weightClass = var1;
      this.J = var2;
      this.E = var3;
      this.x = var4;
   }

   public StructureNetherBridgePieces$PieceWeight(Class var1, int var2, int var3) {
      this(var1, var2, var3, false);
   }

   public boolean v(int var1) {
      return this.E == 0 || this.h < this.E;
   }

   public boolean I() {
      return this.E == 0 || this.h < this.E;
   }
}
