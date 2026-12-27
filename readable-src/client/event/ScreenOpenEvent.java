package client.event;

import net.minecraft.client.gui.GuiScreen;

public class ScreenOpenEvent extends Event {
   public GuiScreen screen;

   public void processGuiScreen(GuiScreen var1) {
      this.screen = var1;
      super.fire();
   }

   public GuiScreen getScreen() {
      return this.screen;
   }
}
