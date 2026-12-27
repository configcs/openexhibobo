package client.util;

public class SmoothTransition {
   public float value;
   public long lastUpdateTime;
   public boolean isTransitioning;
   public float startValue;
   public float targetValue;
   public float durationMs;
   public long transitionStartTime;

   public SmoothTransition(float var1) {
      this.value = var1;
      this.lastUpdateTime = System.currentTimeMillis();
   }

   public void update(float var1) {
      long var2 = System.currentTimeMillis();
      long var4 = var2 - this.lastUpdateTime;
      this.lastUpdateTime = var2;
      this.value = (float)AnimationUtil.approachDouble((double)var1, (double)this.value, var4, (double)20.0F);
   }

   public void update(float var1, int var2) {
      long var3 = System.currentTimeMillis();
      long var5 = var3 - this.lastUpdateTime;
      this.lastUpdateTime = var3;
      this.value = (float)AnimationUtil.approachDouble((double)var1, (double)this.value, var5, (double)var2);
   }

   public void transitionTo(float var1, float var2) {
      long var3 = System.currentTimeMillis();
      if (this.value == var1) {
         this.isTransitioning = false;
         this.lastUpdateTime = var3;
      } else if (var2 <= 0.0F) {
         this.value = var1;
         this.isTransitioning = false;
         this.lastUpdateTime = var3;
      } else {
         boolean var5 = Float.compare(var1, this.targetValue) != 0;
         boolean var6 = Float.compare(var2, this.durationMs) != 0;
         if (!this.isTransitioning || var5 || var6) {
            this.isTransitioning = true;
            this.startValue = this.value;
            this.targetValue = var1;
            this.durationMs = var2;
            this.transitionStartTime = var3;
         }

         float var7 = (float)(var3 - this.transitionStartTime);
         float var8 = Math.min(1.0F, var7 / this.durationMs);
         this.value = this.startValue + (this.targetValue - this.startValue) * var8;
         if (var8 >= 1.0F) {
            this.isTransitioning = false;
         }

         this.lastUpdateTime = var3;
      }
   }

   public float getIntValue() {
      return (float)((int)this.value);
   }

   public void setAmount(float var1) {
      this.value = var1;
   }

   public float getNormalizedValue() {
      if (this.value > 255.0F) {
         return 1.0F;
      } else {
         return this.value < 0.0F ? 0.0F : this.value / 255.0F;
      }
   }
}
