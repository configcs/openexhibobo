package net.minecraft.dispenser;

public class PositionImpl implements IPosition {
   public final double b;
   public final double D;
   public final double q;

   public PositionImpl(double var1, double var3, double var5) {
      this.b = var1;
      this.D = var3;
      this.q = var5;
   }

   public double E() {
      return this.b;
   }

   public double U() {
      return this.D;
   }

   public double e() {
      return this.q;
   }
}
