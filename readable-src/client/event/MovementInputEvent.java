package client.event;

import lombok.Generated;

public class MovementInputEvent extends Event {
   public float moveForward;
   public float moveStrafe;
   public boolean jump;
   public boolean sneak;
   public double slowdown;

   public void fire(float var1, float var2, boolean var3, boolean var4, double var5) {
      this.moveForward = var1;
      this.moveStrafe = var2;
      this.jump = var3;
      this.sneak = var4;
      this.slowdown = var5;
      super.fire();
   }

   @Generated
   public void setAmount(float var1) {
      this.moveForward = var1;
   }

   @Generated
   public void setAmount_2(float var1) {
      this.moveStrafe = var1;
   }

   @Generated
   public void setJump(boolean var1) {
      this.jump = var1;
   }

   @Generated
   public void setSneak(boolean var1) {
      this.sneak = var1;
   }

   @Generated
   public void setVal(double var1) {
      this.slowdown = var1;
   }

   @Generated
   public float getAmount() {
      return this.moveForward;
   }

   @Generated
   public float getAmount_2() {
      return this.moveStrafe;
   }

   @Generated
   public boolean isJump() {
      return this.jump;
   }

   @Generated
   public boolean isSneak() {
      return this.sneak;
   }

   @Generated
   public double getVal() {
      return this.slowdown;
   }
}
