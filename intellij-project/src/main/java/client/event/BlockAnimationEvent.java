package client.event;

public class BlockAnimationEvent extends Event {
   public boolean active;
   public float partialTicks;

   public void fire(boolean var1, float var2) {
      this.active = var1;
      this.partialTicks = var2;
      super.fire();
   }

   public boolean isActive() {
      return this.active;
   }

   public float getAmount() {
      return this.partialTicks;
   }
}
