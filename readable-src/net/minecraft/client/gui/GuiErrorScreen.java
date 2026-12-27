package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;

public class GuiErrorScreen extends GuiScreen {
   public String n;
   public String R;
   public static final String b = "gui.cancel";

   public GuiErrorScreen(String var1, String var2) {
      this.n = var1;
      this.R = var2;
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, 140, I18n.format("gui.cancel", new Object[0])));
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawGradientRect(0, 0, this.width, this.height, -12574688, -11530224);
      this.drawCenteredString(this.fontRendererObj, this.n, this.width / 2, 90, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.R, this.width / 2, 110, 16777215);
      super.drawScreen(var1, var2, var3);
   }

   public void keyTyped(char var1, int var2) throws IOException {
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      this.mc.displayGuiScreen((GuiScreen)null);
   }
}
