package client.util;

public class SmoothFloat {
   public float value;
   public float upSpeed;
   public float downSpeed;
   public long lastUpdateTime;

   public SmoothFloat(float var1, float var2) {
      this(var1, var2, var2);
   }

   public SmoothFloat(float var1, float var2, float var3) {
      this.value = var1;
      this.upSpeed = var2;
      this.downSpeed = var3;
      this.lastUpdateTime = System.currentTimeMillis();
   }

   public float getAmount() {
      return this.value;
   }

   public float getAmount_2() {
      return this.upSpeed;
   }

   public float getAmount_3() {
      return this.downSpeed;
   }

   public long getTime() {
      return this.lastUpdateTime;
   }

   public float update(float var1, float var2, float var3) {
      this.upSpeed = var2;
      this.downSpeed = var3;
      return this.update(var1);
   }

   public float update(float var1) {
      long var2 = System.currentTimeMillis();
      float var4 = this.value;
      long var5 = this.lastUpdateTime;
      float var7 = (float)(var2 - var5) / 1000.0F;
      float var8 = var1 >= var4 ? this.upSpeed : this.downSpeed;
      float var9 = interpolate(var4, var1, var7, var8);
      this.value = var9;
      this.lastUpdateTime = var2;
      return var9;
   }

   public static float interpolate(float var0, float var1, float var2, float var3) {
      if (var2 <= 0.0F) {
         return var0;
      } else {
         float var5 = var1 - var0;
         if (var3 > 0.0F && var2 < var3 && Math.abs(var5) > 1.0E-6F) {
            float var7 = var3 / var2;
            float var8 = 4.61F;
            float var9 = 0.13F;
            float var10 = 10.0F;
            float var11 = var8 - 1.0F / (var9 + var7 / var10);
            float var12 = var2 / var3 * var11;
            var12 = MathHelper.clamp(var12, 0.0F, 1.0F);
            float var10000 = var0 + var5 * var12;
         }

         return var1;
      }
   }
}
