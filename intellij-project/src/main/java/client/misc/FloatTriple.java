package client.misc;

public class FloatTriple {
   public float scale = 1.0F;
   public float offsetX = 0.0F;
   public float offsetY = 0.0F;

   public FloatTriple(float var1, float var2, float var3) {
      this.scale = var1;
      this.offsetX = var2;
      this.offsetY = var3;
   }

   public float getAmount() {
      return this.scale;
   }

   public float getAmount_2() {
      return this.offsetX;
   }

   public float getAmount_3() {
      return this.offsetY;
   }

   public String toString() {
      return this.scale + ", " + this.offsetX + ", " + this.offsetY;
   }
}
