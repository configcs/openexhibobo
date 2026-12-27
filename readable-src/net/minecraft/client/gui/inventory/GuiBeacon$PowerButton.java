package net.minecraft.client.gui.inventory;

import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;

public class GuiBeacon$PowerButton extends GuiBeacon$Button {
   public final int I;
   public final int Z;
   final GuiBeacon N;
   public static final String b = " II";

   public GuiBeacon$PowerButton(final GuiBeacon var1, int var2, int var3, int var4, int var5, int var6) {
      super(var2, var3, var4, GuiContainer.inventoryBackground, 0 + Potion.potionTypes[var5].getStatusIconIndex() % 8 * 18, 198 + Potion.potionTypes[var5].getStatusIconIndex() / 8 * 18);
      this.N = var1;
      this.I = var5;
      this.Z = var6;
   }

   public void drawButtonForegroundLayer(int var1, int var2) {
      String var3 = I18n.format(Potion.potionTypes[this.I].getName(), new Object[0]);
      if (this.Z >= 3 && this.I != Potion.regeneration.id) {
         var3 = var3 + " II";
      }

      GuiBeacon.q(this.N, var3, var1, var2);
   }
}
