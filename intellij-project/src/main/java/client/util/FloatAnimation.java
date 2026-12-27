package client.util;

public class FloatAnimation {
   public float current;
   public float startValue;
   public float targetValue;
   public float duration;
   public long startTime;

   public FloatAnimation(float var1, float var2) {
      this.current = var1;
      this.startValue = var1;
      this.targetValue = var1;
      this.duration = var2;
      this.startTime = System.currentTimeMillis();
   }

   public void animate() {
      long var2 = System.currentTimeMillis();
      long var4 = var2 - this.startTime;
      float var6 = Math.min(1.0F, (float)var4 / this.duration);
      float var7 = AnimationUtil.easeOutCubic(var6);
      this.current = this.startValue + (this.targetValue - this.startValue) * var7;
      if (var6 >= 1.0F) {
         this.current = this.targetValue;
         this.startValue = this.current;
      }

   }

   public void setValue(float var1) {
      this.current = var1;
      this.startValue = var1;
      this.targetValue = var1;
      this.startTime = System.currentTimeMillis();
   }

   public float getAmount() {
      return this.current;
   }

   public float getAmount_3() {
      return this.targetValue;
   }

   public void setTarget(float var1) {
      if (this.targetValue != var1) {
         this.startValue = this.current;
         this.targetValue = var1;
         this.startTime = System.currentTimeMillis();
      }
   }

   public float getAmount_4() {
      return this.duration;
   }

   public void setDuration(float var1) {
      this.startValue = this.current;
      this.duration = var1;
      this.startTime = System.currentTimeMillis();
   }
}
