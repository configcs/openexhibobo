package client.minecraft;

import client.gui.component.OptionButtonAccessor;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiOptionSlider extends GuiOptionButton implements OptionButtonAccessor {
   public GameSettings$Options options = null;

   public GuiOptionSlider(int var1, int var2, int var3, GameSettings$Options var4, String var5) {
      super(var1, var2, var3, var4, var5);
      this.options = var4;
   }

   public GameSettings$Options getOptions() {
      return this.options;
   }
}
