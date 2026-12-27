package client.util;

public class SmoothAnimation {
   public float startX;
   public float startY;
   public float currentX;
   public float currentY;
   public long lastUpdateTime;

   public SmoothAnimation(float var1, float var2, float var3, float var4) {
      this.startX = var1;
      this.startY = var2;
      this.currentY = var4;
      this.currentX = var3;
      this.lastUpdateTime = System.currentTimeMillis();
   }

   public void update(float var1, float var2, int var3) {
      long var5 = System.currentTimeMillis();
      long var7 = var5 - this.lastUpdateTime;
      this.lastUpdateTime = var5;
      float var9 = this.currentX - var1;
      if (var9 > (float)var3) {
         this.currentX -= (float)((long)var3 * var7 / 16L);
      }

      if (var9 < (float)(-var3)) {
         this.currentX += (float)((long)var3 * var7 / 16L);
      }

      this.currentX = var1;
      float var10 = this.currentY - var2;
      if (var10 > (float)var3) {
         this.currentY -= (float)((long)var3 * var7 / 16L);
      }

      if (var10 < (float)(-var3)) {
         this.currentY += (float)((long)var3 * var7 / 16L);
      }

      this.currentY = var2;
   }

   public float getAmount() {
      return this.startX;
   }

   public float getAmount_2() {
      return this.startY;
   }

   public float getAmount_3() {
      return this.currentX;
   }

   public float getAmount_4() {
      return this.currentY;
   }
}
