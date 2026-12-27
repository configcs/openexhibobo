package net.minecraft.client.gui;

import net.minecraft.client.resources.I18n;

public class GuiKeyBindingList$CategoryEntry implements GuiListExtended$IGuiListEntry {
   public final String labelText;
   public final int labelWidth;
   final GuiKeyBindingList b;
   public static final long a = 465091941097275391L;

   public GuiKeyBindingList$CategoryEntry(final GuiKeyBindingList var1, String var2) {
      this.b = var1;
      this.labelText = I18n.format(var2, new Object[0]);
      this.labelWidth = var1.mc.fontRendererObj.getStringWidthCached(this.labelText);
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      this.b.mc.fontRendererObj.drawStringWithShadow(this.labelText, (float)(this.b.mc.currentScreen.width / 2 - this.labelWidth / 2), (float)(var3 + var5 - this.b.mc.fontRendererObj.FONT_HEIGHT - 1), (int)a);
   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      return false;
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }

   public void setSelected(int var1, int var2, int var3) {
   }
}
