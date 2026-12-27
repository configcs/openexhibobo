package client.event;

public class MotionUpdateEvent extends Event {
   public boolean pre;

   public void fire(boolean var1) {
      this.pre = var1;
      super.fire();
   }

   public boolean isPre() {
      return this.pre;
   }

   public boolean isPost() {
      return !this.pre;
   }
}
