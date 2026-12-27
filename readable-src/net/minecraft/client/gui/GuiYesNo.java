package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.resources.I18n;

public class GuiYesNo extends GuiScreen {
   public GuiYesNoCallback parentScreen;
   public String messageLine1;
   public String messageLine2;
   public final List L = Lists.newArrayList();
   public String confirmButtonText;
   public String cancelButtonText;
   public int parentButtonClickedId;
   public int ticksUntilEnable;

   public GuiYesNo(GuiYesNoCallback var1, String var2, String var3, int var4) {
      this.parentScreen = var1;
      this.messageLine1 = var2;
      this.messageLine2 = var3;
      this.parentButtonClickedId = var4;
      this.confirmButtonText = I18n.format("gui.yes", new Object[0]);
      this.cancelButtonText = I18n.format("gui.no", new Object[0]);
   }

   public GuiYesNo(GuiYesNoCallback var1, String var2, String var3, String var4, String var5, int var6) {
      this.parentScreen = var1;
      this.messageLine1 = var2;
      this.messageLine2 = var3;
      this.confirmButtonText = var4;
      this.cancelButtonText = var5;
      this.parentButtonClickedId = var6;
   }

   public void initGui() {
      this.buttonList.add(new GuiOptionButton(0, this.width / 2 - 155, this.height / 6 + 96, this.confirmButtonText));
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.cancelButtonText));
      this.L.clear();
      this.L.addAll(this.fontRendererObj.listFormattedStringToWidth(this.messageLine2, this.width - 50));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      this.parentScreen.confirmClicked(var1.id == 0, this.parentButtonClickedId);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.messageLine1, this.width / 2, 70, 16777215);
      int var5 = 90;

      for(String var7 : client.util.DecompilerRuntime.<String>asIterable(this.L)) {
         this.drawCenteredString(this.fontRendererObj, var7, this.width / 2, var5, 16777215);
         var5 += this.fontRendererObj.FONT_HEIGHT;
      }

      super.drawScreen(var1, var2, var3);
   }

   public void setButtonDelay(int var1) {
      this.ticksUntilEnable = var1;

      for(GuiButton var4 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
         var4.enabled = false;
      }

   }

   public void updateScreen() {
      super.updateScreen();
      if (--this.ticksUntilEnable == 0) {
         for(GuiButton var3 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
            var3.enabled = true;
         }
      }

   }
}
