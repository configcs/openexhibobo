package client.event;

import lombok.Generated;

public class SlotClickEvent extends Event {
   public int windowId;
   public int slotId;
   public int mouseButton;
   public int clickType;

   public void dispatch(int var1, int var2, int var3, int var4) {
      this.windowId = var1;
      this.slotId = var2;
      this.mouseButton = var3;
      this.clickType = var4;
      super.fire();
   }

   @Generated
   public int getWindowId() {
      return this.windowId;
   }

   @Generated
   public int getSlotId() {
      return this.slotId;
   }

   @Generated
   public int getMouseButton() {
      return this.mouseButton;
   }

   @Generated
   public int getClickType() {
      return this.clickType;
   }

   @Generated
   public void setWindowId(int var1) {
      this.windowId = var1;
   }

   @Generated
   public void setSlotId(int var1) {
      this.slotId = var1;
   }

   @Generated
   public void setMouseButton(int var1) {
      this.mouseButton = var1;
   }

   @Generated
   public void setClickType(int var1) {
      this.clickType = var1;
   }
}
