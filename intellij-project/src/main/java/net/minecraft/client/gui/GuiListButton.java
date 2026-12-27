package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public class GuiListButton extends GuiButton {
   public boolean h;
   public String localizationStr;
   public final GuiPageButtonList$GuiResponder guiResponder;

   public GuiListButton(GuiPageButtonList$GuiResponder var1, int var2, int var3, int var4, String var5, boolean var6) {
      super(var2, var3, var4, 150, 20, "");
      this.localizationStr = var5;
      this.h = var6;
      this.displayString = this.buildDisplayString();
      this.guiResponder = var1;
   }

   public String buildDisplayString() {
      String var10000 = I18n.format(this.localizationStr, new Object[0]);
      return var10000 + ": " + (this.h ? I18n.format("gui.yes", new Object[0]) : I18n.format("gui.no", new Object[0]));
   }

   public void h(boolean var1) {
      this.h = var1;
      this.displayString = this.buildDisplayString();
      this.guiResponder.N(this.id, var1);
   }

   public boolean mousePressed(Minecraft var1, int var2, int var3) {
      if (super.mousePressed(var1, var2, var3)) {
         this.h = !this.h;
         this.displayString = this.buildDisplayString();
         this.guiResponder.N(this.id, this.h);
         return true;
      } else {
         return false;
      }
   }
}
