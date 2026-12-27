package client.util;

public class AnimatedFloat {
   public float current;
   public float startValue;
   public float targetValue;
   public float speed;
   public long startTime;

   public AnimatedFloat(float var1, float var2) {
      this.current = var1;
      this.startValue = var1;
      this.targetValue = var1;
      this.speed = var2;
      this.startTime = System.currentTimeMillis();
   }

   public void animate() {
      long var1 = System.currentTimeMillis();
      long var3 = var1 - this.startTime;
      this.current = AnimationUtil.interpolate(this.startValue, this.targetValue, var3, this.speed);
      if (this.current == this.targetValue) {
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
      return this.speed;
   }

   public void setSpeed(float var1) {
      this.startValue = this.current;
      this.speed = var1;
      this.startTime = System.currentTimeMillis();
   }
}
