package client.util;

public class SmoothVec2 {
   public float currentX;
   public float currentY;
   public float initialX;
   public float initialY;
   public long lastUpdateTime;

   public SmoothVec2(float var1, float var2, float var3, float var4) {
      this.currentX = var1;
      this.currentY = var2;
      this.initialX = var3;
      this.initialY = var4;
   }

   public void update(float var1, float var2, int var3) {
      long var4 = System.currentTimeMillis();
      long var6 = var4 - this.lastUpdateTime;
      this.lastUpdateTime = var4;
      this.currentX = (float)AnimationUtil.approachDouble((double)var1, (double)this.currentX, var6, (double)var3);
      this.currentY = (float)AnimationUtil.approachDouble((double)var2, (double)this.currentY, var6, (double)var3);
   }

   public float getAmount_3() {
      return this.initialX;
   }

   public float getAmount_4() {
      return this.initialY;
   }

   public float getAmount() {
      return this.currentX;
   }

   public void setAmount(float var1) {
      this.currentX = var1;
   }

   public float getAmount_2() {
      return this.currentY;
   }

   public void setAmount_2(float var1) {
      this.currentY = var1;
   }
}
