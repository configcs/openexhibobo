package client.event;

public class MovementEvent extends Event {
   public double motionY;
   public double motionDelta;
   public boolean modified;
   public boolean preMove;

   public void fire(boolean var1, double var2, double var4) {
      this.preMove = var1;
      this.motionY = var2;
      this.motionDelta = var4;
      super.fire();
   }

   public void fire(boolean var1, double var2) {
      this.modified = false;
      this.preMove = var1;
      this.motionY = var2;
      super.fire();
   }

   public boolean isPreMove() {
      return this.preMove;
   }

   public double getVal() {
      return this.motionY;
   }

   public boolean isModified() {
      return this.modified;
   }

   public void setVal(double var1) {
      this.motionY = var1;
   }

   public void setModified(boolean var1) {
      this.modified = var1;
   }

   public double getVal_2() {
      return this.motionDelta;
   }

   public void setVal_2(double var1) {
      this.motionDelta = var1;
   }
}
