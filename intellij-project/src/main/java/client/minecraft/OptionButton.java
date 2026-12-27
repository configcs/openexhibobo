package client.minecraft;

import client.gui.component.OptionButtonAccessor;
import net.minecraft.client.settings.GameSettings$Options;

public class OptionButton extends net.minecraft.client.gui.GuiOptionSlider implements OptionButtonAccessor {
   public GameSettings$Options options = null;

   public OptionButton(int var1, int var2, int var3, GameSettings$Options var4) {
      super(var1, var2, var3, var4);
      this.options = var4;
   }

   public GameSettings$Options getOptions() {
      return this.options;
   }
}
