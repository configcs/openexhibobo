package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.realms.RealmsScrolledSelectionList;

public class GuiSlotRealmsProxy extends GuiSlot {
   public final RealmsScrolledSelectionList selectionList;

   public GuiSlotRealmsProxy(RealmsScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
      super(Minecraft.getMinecraft(), var2, var3, var4, var5, var6);
      this.selectionList = var1;
   }

   public int getSize() {
      return this.selectionList.L();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.selectionList.selectItem(var1, var2, var3, var4);
   }

   public boolean isSelected(int var1) {
      return this.selectionList.isSelectedItem(var1);
   }

   public void drawBackground() {
      this.selectionList.renderBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.selectionList.renderItem(var1, var2, var3, var4, var5, var6);
   }

   public int getWidth() {
      return super.width;
   }

   public int S() {
      return super.t;
   }

   public int getMouseX() {
      return super.mouseX;
   }

   public int getContentHeight() {
      return this.selectionList.B();
   }

   public int getScrollBarX() {
      return this.selectionList.getScrollbarPosition();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
   }
}
