package client.event;

public class DoubleValueEvent extends Event {
   public double distance;

   public void fire(double var1) {
      this.distance = var1;
      super.fire();
   }

   public double getVal() {
      return this.distance;
   }

   public void setVal(double var1) {
      this.distance = var1;
   }
}
