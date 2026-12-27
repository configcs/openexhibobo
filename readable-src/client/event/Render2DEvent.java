package client.event;

public class Render2DEvent extends Event {
   public float partialTicks;

   public Render2DEvent(float var1) {
      this.partialTicks = var1;
   }

   public float getAmount() {
      return this.partialTicks;
   }
}
