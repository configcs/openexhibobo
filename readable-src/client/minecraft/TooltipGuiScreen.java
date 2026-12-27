package client.minecraft;

import java.io.IOException;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;

public class TooltipGuiScreen extends GuiScreen {
   public void actionPerformedRightClick(GuiButton var1) throws IOException {
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      if (var3 == 1) {
         GuiButton var4 = computeGuiButton(var1, var2, this.buttonList);
         if (var4 != null && var4.enabled) {
            var4.playPressSound(this.mc.getSoundHandler());
            this.actionPerformedRightClick(var4);
         }
      }

   }

   public static GuiButton computeGuiButton(int var0, int var1, List var2) {
      for(int var4 = 0; var4 < var2.size(); ++var4) {
         GuiButton var5 = (GuiButton)var2.get(var4);
         if (var5.visible) {
            int var6 = GuiVideoSettings.getButtonWidth(var5);
            int var7 = GuiVideoSettings.getButtonHeight(var5);
            if (var0 >= var5.xPosition && var1 >= var5.yPosition && var0 < var5.xPosition + var6 && var1 < var5.yPosition + var7) {
               return var5;
            }
         }
      }

      return null;
   }
}
