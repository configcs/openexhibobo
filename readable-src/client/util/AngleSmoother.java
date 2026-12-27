package client.util;

public class AngleSmoother {
   public float angle;

   public AngleSmoother(float var1) {
      this.angle = var1;
   }

   public void updateAngle(float var1) {
      float var2 = (this.angle - var1) * 0.6F;
      float var3 = this.angle + var2;
      var3 %= 360.0F;
      if (var3 >= 180.0F) {
         var3 -= 360.0F;
      }

      if (var3 < -180.0F) {
         var3 += 360.0F;
      }

      this.angle = var3;
   }

   public float getAmount() {
      return this.angle;
   }
}
