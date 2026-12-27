package client.event;

public class MoveEvent extends Event {
   public double x;
   public double y;
   public double z;

   public void fire(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      super.fire();
   }

   public double getVal() {
      return this.x;
   }

   public double getVal_2() {
      return this.y;
   }

   public double getVal_3() {
      return this.z;
   }

   public MoveEvent computeMoveEvent(double var1) {
      this.x = var1;
      return this;
   }

   public MoveEvent computeMoveEvent_2(double var1) {
      this.y = var1;
      return this;
   }

   public MoveEvent computeMoveEvent_3(double var1) {
      this.z = var1;
      return this;
   }
}
