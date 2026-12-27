package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.realms.RealmsClickableScrolledSelectionList;
import net.minecraft.realms.Tezzelator;
import org.lwjgl.input.Mouse;

public class GuiClickableScrolledSelectionListProxy extends GuiSlot {
   public final RealmsClickableScrolledSelectionList V;

   public GuiClickableScrolledSelectionListProxy(RealmsClickableScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
      super(Minecraft.getMinecraft(), var2, var3, var4, var5, var6);
      this.V = var1;
   }

   public int getSize() {
      return this.V.d();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.V.selectItem(var1, var2, var3, var4);
   }

   public boolean isSelected(int var1) {
      return this.V.isSelectedItem(var1);
   }

   public void drawBackground() {
      this.V.renderBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.V.renderItem(var1, var2, var3, var4, var5, var6);
   }

   public int v() {
      return super.width;
   }

   public int w() {
      return super.t;
   }

   public int u() {
      return super.mouseX;
   }

   public int getContentHeight() {
      return this.V.h();
   }

   public int getScrollBarX() {
      return this.V.getScrollbarPosition();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      if (this.scrollMultiplier > 0.0F && Mouse.getEventButtonState()) {
         this.V.customMouseEvent(this.top, this.bottom, this.headerPadding, this.amountScrolled, this.slotHeight);
      }

   }

   public void k(int var1, int var2, int var3, Tezzelator var4) {
      this.V.renderSelected(var1, var2, var3, var4);
   }

   public void drawSelectionBox(int var1, int var2, int var3, int var4) {
      int var6 = this.getSize();

      for(int var7 = 0; var7 < var6; ++var7) {
         int var8 = var2 + var7 * this.slotHeight + this.headerPadding;
         int var9 = this.slotHeight - 4;
         if (var8 > this.bottom || var8 + var9 < this.top) {
            this.k(var7, var1, var8);
         }

         if (this.showSelectionBox && this.isSelected(var7)) {
            this.k(this.width, var8, var9, Tezzelator.instance);
         }

         this.drawSlot(var7, var1, var8, var9, var3, var4);
      }

   }
}
