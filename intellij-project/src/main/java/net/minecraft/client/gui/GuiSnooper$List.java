package net.minecraft.client.gui;

public class GuiSnooper$List extends GuiSlot {
   final GuiSnooper L;

   public GuiSnooper$List(final GuiSnooper var1) {
      super(var1.mc, var1.width, var1.height, 80, var1.height - 40, var1.fontRendererObj.FONT_HEIGHT + 1);
      this.L = var1;
   }

   public int getSize() {
      return this.L.y.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
   }

   public boolean isSelected(int var1) {
      return false;
   }

   public void drawBackground() {
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.L.fontRendererObj.drawStringWithShadow((String)this.L.y.get(var1), 10.0F, (float)var3, 16777215);
      this.L.fontRendererObj.drawStringWithShadow((String)this.L.d.get(var1), 230.0F, (float)var3, 16777215);
   }

   public int getScrollBarX() {
      return this.width - 10;
   }
}
