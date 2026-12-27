package client.minecraft;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.src.Config;

public class GuiMessageScreen extends GuiScreen {
   public final GuiScreen screen;
   public final String title;
   public final String message;
   public final List messageLines = Lists.newArrayList();
   public String doneButtonText;
   public int enableDelayTicks;
   public static final String DONE_TRANSLATION_KEY = "gui.done";

   public GuiMessageScreen(GuiScreen var1, String var2, String var3) {
      this.screen = var1;
      this.title = var2;
      this.message = var3;
      this.doneButtonText = I18n.format("gui.done", new Object[0]);
   }

   public void initGui() {
      this.buttonList.add(new GuiOptionButton(0, this.width / 2 - 74, this.height / 6 + 96, this.doneButtonText));
      this.messageLines.clear();
      this.messageLines.addAll(this.fontRendererObj.listFormattedStringToWidth(this.message, this.width - 50));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      Config.getMinecraft().displayGuiScreen(this.screen);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 70, 16777215);
      int var5 = 90;

      for(Object var7 : this.messageLines) {
         this.drawCenteredString(this.fontRendererObj, (String)var7, this.width / 2, var5, 16777215);
         var5 += this.fontRendererObj.FONT_HEIGHT;
      }

      super.drawScreen(var1, var2, var3);
   }

   public void setEnableDelay(int var1) {
      this.enableDelayTicks = var1;

      for(GuiButton var4 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
         var4.enabled = false;
      }

   }

   public void updateScreen() {
      super.updateScreen();
      if (--this.enableDelayTicks == 0) {
         for(GuiButton var3 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
            var3.enabled = true;
         }
      }

   }
}
