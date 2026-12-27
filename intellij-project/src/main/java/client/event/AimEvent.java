package client.event;

public class AimEvent extends Event {
   public float yaw;
   public float pitch;
   public float prevYaw;
   public float prevPitch;

   public void fire(float var1, float var2, float var3, float var4) {
      this.yaw = var1;
      this.pitch = var2;
      this.prevYaw = var3;
      this.prevPitch = var4;
      super.fire();
   }

   public float getAmount() {
      return this.yaw;
   }

   public float getAmount_2() {
      return this.pitch;
   }

   public void setAmount_2(float var1) {
      this.pitch = var1;
   }

   public void setAmount(float var1) {
      this.yaw = var1;
   }

   public float getAmount_3() {
      return this.prevYaw;
   }

   public float getAmount_4() {
      return this.prevPitch;
   }

   public void setAmount_3(float var1) {
      this.prevYaw = var1;
   }

   public void setAmount_4(float var1) {
      this.prevPitch = var1;
   }
}
