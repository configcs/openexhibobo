package client.event;

public class MouseEvent extends Event {
   public int slotOverride;
   public int scrollDelta;

   public void fire(int var1, int var2) {
      this.slotOverride = var1;
      this.scrollDelta = Math.min(Math.max(var2, -1), 1);
      super.fire();
   }

   public int computeSlot(int var1) {
      return this.slotOverride >= 0 && this.slotOverride <= 8 ? this.slotOverride : Math.floorMod(var1 - this.scrollDelta, 9);
   }

   public int getSlotOverride() {
      return this.slotOverride;
   }
}
