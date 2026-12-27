package net.minecraft.util;

public class MouseFilter {
   public float g;
   public float U;
   public float t;

   public float smooth(float var1, float var2) {
      this.g += var1;
      var1 = (this.g - this.U) * var2;
      this.t += (var1 - this.t) * 0.5F;
      if (var1 > 0.0F && var1 > this.t || var1 < 0.0F && var1 < this.t) {
         var1 = this.t;
      }

      this.U += var1;
      return var1;
   }

   public void reset() {
      this.g = 0.0F;
      this.U = 0.0F;
      this.t = 0.0F;
   }
}
