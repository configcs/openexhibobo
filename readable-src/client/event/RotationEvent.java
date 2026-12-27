package client.event;

public class RotationEvent extends Event {
   public float motionY;
   public float rotationYaw;

   public void dispatch(float var1, float var2) {
      this.motionY = var1;
      this.rotationYaw = var2;
      super.fire();
   }

   public float getAmount() {
      return this.motionY;
   }

   public float getAmount_2() {
      return this.rotationYaw;
   }

   public void setAmount(float var1) {
      this.motionY = var1;
   }

   public void setAmount_2(float var1) {
      this.rotationYaw = var1;
   }
}
