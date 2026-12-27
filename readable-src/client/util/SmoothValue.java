package client.util;

public class SmoothValue {
   public double primaryValue;
   public double secondaryValue;
   public long lastUpdateTime;
   public boolean isTransitioning;
   public double startPrimary;
   public double startSecondary;
   public double targetPrimary;
   public double targetSecondary;
   public double durationMs;
   public long transitionStartTime;

   public SmoothValue(double var1, double var3) {
      this.primaryValue = var1;
      this.secondaryValue = var3;
      this.lastUpdateTime = System.currentTimeMillis();
   }

   public void transitionTo(double var1, double var3, float var5) {
      long var6 = System.currentTimeMillis();
      long var8 = var6 - this.lastUpdateTime;
      this.lastUpdateTime = var6;
      if (this.primaryValue != var1 || this.secondaryValue != var3) {
         int var10 = (int)(Math.abs(var1 - this.primaryValue) * (double)var5);
         int var11 = (int)(Math.abs(var3 - this.secondaryValue) * (double)var5);
         this.primaryValue = AnimationUtil.approachDouble(var1, this.primaryValue, var8, (double)var10);
         this.secondaryValue = AnimationUtil.approachDouble(var3, this.secondaryValue, var8, (double)var11);
      }
   }

   public void updateWithSpeed(double var1, double var3, double var5) {
      long var7 = System.currentTimeMillis();
      long var9 = var7 - this.lastUpdateTime;
      this.lastUpdateTime = var7;
      if (this.primaryValue != var1 || this.secondaryValue != var3) {
         this.primaryValue = AnimationUtil.approachDouble(var1, this.primaryValue, var9, var5);
         this.secondaryValue = AnimationUtil.approachDouble(var3, this.secondaryValue, var9, var5);
      }
   }

   public void smoothTo(double var1, double var3, double var5) {
      long var7 = System.currentTimeMillis();
      if (this.primaryValue == var1 && this.secondaryValue == var3) {
         this.isTransitioning = false;
         this.lastUpdateTime = var7;
      } else if (var5 <= (double)0.0F) {
         this.primaryValue = var1;
         this.secondaryValue = var3;
         this.isTransitioning = false;
         this.lastUpdateTime = var7;
      } else {
         boolean var9 = Double.compare(var1, this.targetPrimary) != 0 || Double.compare(var3, this.targetSecondary) != 0;
         boolean var10 = Double.compare(var5, this.durationMs) != 0;
         if (!this.isTransitioning || var9 || var10) {
            this.isTransitioning = true;
            this.startPrimary = this.primaryValue;
            this.startSecondary = this.secondaryValue;
            this.targetPrimary = var1;
            this.targetSecondary = var3;
            this.durationMs = var5;
            this.transitionStartTime = var7;
         }

         double var11 = (double)(var7 - this.transitionStartTime);
         double var13 = Math.min((double)1.0F, var11 / this.durationMs);
         this.primaryValue = this.startPrimary + (this.targetPrimary - this.startPrimary) * var13;
         this.secondaryValue = this.startSecondary + (this.targetSecondary - this.startSecondary) * var13;
         if (var13 >= (double)1.0F) {
            this.isTransitioning = false;
         }

         this.lastUpdateTime = var7;
      }
   }

   public float getPrimaryValue() {
      return (float)this.primaryValue;
   }

   public void setVal(double var1) {
      this.primaryValue = var1;
   }

   public float getSecondaryValue() {
      return (float)this.secondaryValue;
   }

   public void setVal_2(double var1) {
      this.secondaryValue = var1;
   }
}
