package net.minecraft.client.gui.inventory;

import net.minecraft.client.resources.I18n;

public class GuiBeacon$ConfirmButton extends GuiBeacon$Button {
   final GuiBeacon v;
   public static final String b = "gui.done";

   public GuiBeacon$ConfirmButton(final GuiBeacon var1, int var2, int var3, int var4) {
      super(var2, var3, var4, GuiBeacon.beaconGuiTextures, 90, 220);
      this.v = var1;
   }

   public void drawButtonForegroundLayer(int var1, int var2) {
      GuiBeacon.P(this.v, I18n.format("gui.done", new Object[0]), var1, var2);
   }
}
