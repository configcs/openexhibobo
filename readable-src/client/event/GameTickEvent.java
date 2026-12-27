package client.event;

public class GameTickEvent extends Event {
   public boolean preTick = false;

   public void fire(Boolean var1) {
      this.preTick = var1;
      super.fire();
   }

   public boolean isPreTick() {
      return this.preTick;
   }
}
