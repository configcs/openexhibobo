package client.event;

public class StrafeEvent extends Event {
   public float strafe;
   public float forward;
   public float friction;
   public float rotationYaw;

   public void dispatch(float var1, float var2, float var3, float var4) {
      this.strafe = var1;
      this.forward = var2;
      this.friction = var3;
      this.rotationYaw = var4;
      super.fire();
   }

   public void setAmount(float var1) {
      this.strafe = var1;
   }

   public void setAmount_2(float var1) {
      this.forward = var1;
   }

   public void setAmount_3(float var1) {
      this.friction = var1;
   }

   public void setAmount_4(float var1) {
      this.rotationYaw = var1;
   }

   public float getAmount() {
      return this.strafe;
   }

   public float getAmount_2() {
      return this.forward;
   }

   public float getAmount_3() {
      return this.friction;
   }

   public float getAmount_4() {
      return this.rotationYaw;
   }
}
