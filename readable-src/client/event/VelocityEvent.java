package client.event;

public class VelocityEvent extends Event {
   public double motionX;
   public double motionY;
   public double motionZ;

   public void dispatch(double var1, double var3, double var5) {
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      super.fire();
   }

   public double getVal() {
      return this.motionX;
   }

   public void setVal(double var1) {
      this.motionX = var1;
   }

   public double getVal_2() {
      return this.motionY;
   }

   public void setVal_2(double var1) {
      this.motionY = var1;
   }

   public double getVal_3() {
      return this.motionZ;
   }

   public void setVal_3(double var1) {
      this.motionZ = var1;
   }
}
