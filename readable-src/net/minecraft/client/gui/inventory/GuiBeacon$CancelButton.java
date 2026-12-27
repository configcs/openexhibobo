package net.minecraft.client.gui.inventory;

import net.minecraft.client.resources.I18n;

public class GuiBeacon$CancelButton extends GuiBeacon$Button {
   final GuiBeacon b;
   public static final String c = "gui.cancel";

   public GuiBeacon$CancelButton(final GuiBeacon var1, int var2, int var3, int var4) {
      super(var2, var3, var4, GuiBeacon.beaconGuiTextures, 112, 220);
      this.b = var1;
   }

   public void drawButtonForegroundLayer(int var1, int var2) {
      GuiBeacon.V(this.b, I18n.format("gui.cancel", new Object[0]), var1, var2);
   }
}
