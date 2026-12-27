package net.minecraft.client.gui;

import client.minecraft.GuiCapeOF;
import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EnumPlayerModelParts;

public class GuiCustomizeSkin extends GuiScreen {
   public final GuiScreen parentScreen;
   public String title;
   public static final long c = 7327267593436266495L;

   public GuiCustomizeSkin(GuiScreen var1) {
      this.parentScreen = var1;
   }

   public void initGui() {
      int var2 = 0;
      this.title = I18n.format("options.skinCustomisation.title", new Object[0]);

      for(EnumPlayerModelParts var6 : EnumPlayerModelParts.values()) {
         this.buttonList.add(new GuiCustomizeSkin$ButtonPart(this, var6.o(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), 150, 20, var6));
         ++var2;
      }

      if (var2 % 2 == 1) {
         ++var2;
      }

      this.buttonList.add(new client.gui.GuiOptionButton(210, this.width / 2 - 100, this.height / 6 + 24 * (var2 >> 1), I18n.format("of.options.skinCustomisation.ofCape", new Object[0])));
      var2 += 2;
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 24 * (var2 >> 1), I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 210) {
            this.mc.displayGuiScreen(new GuiCapeOF(this));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (var1 instanceof GuiCustomizeSkin$ButtonPart) {
            EnumPlayerModelParts var3 = ((GuiCustomizeSkin$ButtonPart)var1).playerModelParts;
            this.mc.gameSettings.switchModelPartEnabled(var3);
            var1.displayString = this.p(var3);
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 20, (int)c);
      super.drawScreen(var1, var2, var3);
   }

   public String p(EnumPlayerModelParts var1) {
      String var3;
      if (this.mc.gameSettings.getModelParts().contains(var1)) {
         var3 = I18n.format("options.on", new Object[0]);
      } else {
         var3 = I18n.format("options.off", new Object[0]);
      }

      String var10000 = var1.X().getFormattedText();
      return var10000 + ": " + var3;
   }
}
