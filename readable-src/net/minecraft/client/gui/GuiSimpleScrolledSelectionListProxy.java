package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.realms.RealmsSimpleScrolledSelectionList;
import net.minecraft.util.MathHelper;

public class GuiSimpleScrolledSelectionListProxy extends GuiSlot {
   public final RealmsSimpleScrolledSelectionList u;

   public GuiSimpleScrolledSelectionListProxy(RealmsSimpleScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
      super(Minecraft.getMinecraft(), var2, var3, var4, var5, var6);
      this.u = var1;
   }

   public int getSize() {
      return this.u.i();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.u.selectItem(var1, var2, var3, var4);
   }

   public boolean isSelected(int var1) {
      return this.u.isSelectedItem(var1);
   }

   public void drawBackground() {
      this.u.renderBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.u.renderItem(var1, var2, var3, var4, var5, var6);
   }

   public int getWidth() {
      return super.width;
   }

   public int H() {
      return super.t;
   }

   public int getMouseX() {
      return super.mouseX;
   }

   public int getContentHeight() {
      return this.u.E();
   }

   public int getScrollBarX() {
      return this.u.getScrollbarPosition();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
   }

   public void drawScreen(int var1, int var2, float var3) {
      if (this.I) {
         this.mouseX = var1;
         this.t = var2;
         this.drawBackground();
         int var4 = this.getScrollBarX();
         int var5 = var4 + 6;
         this.bindAmountScrolled();
         GlStateManager.disableLighting();
         GlStateManager.disableFog();
         Tessellator var6 = Tessellator.getInstance();
         WorldRenderer var7 = var6.getWorldRenderer();
         int var8 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int var9 = this.top + 4 - (int)this.amountScrolled;
         if (this.hasListHeader) {
            this.drawListHeader(var8, var9, var6);
         }

         this.drawSelectionBox(var8, var9, var1, var2);
         GlStateManager.disableDepth();
         boolean var10 = true;
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.R, 255, 255);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
         GlStateManager.disableAlpha();
         GlStateManager.shadeModel(7425);
         GlStateManager.disableTexture2D();
         int var11 = this.P();
         if (var11 > 0) {
            int var12 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
            var12 = MathHelper.clamp_int(var12, 32, this.bottom - this.top - 8);
            int var13 = (int)this.amountScrolled * (this.bottom - this.top - var12) / var11 + this.top;
            if (var13 < this.top) {
               var13 = this.top;
            }

            var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            var7.pos((double)var4, (double)this.bottom, (double)0.0F).tex((double)0.0F, (double)1.0F).color(0, 0, 0, 255).w();
            var7.pos((double)var5, (double)this.bottom, (double)0.0F).tex((double)1.0F, (double)1.0F).color(0, 0, 0, 255).w();
            var7.pos((double)var5, (double)this.top, (double)0.0F).tex((double)1.0F, (double)0.0F).color(0, 0, 0, 255).w();
            var7.pos((double)var4, (double)this.top, (double)0.0F).tex((double)0.0F, (double)0.0F).color(0, 0, 0, 255).w();
            var6.draw();
            var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            var7.pos((double)var4, (double)(var13 + var12), (double)0.0F).tex((double)0.0F, (double)1.0F).color(128, 128, 128, 255).w();
            var7.pos((double)var5, (double)(var13 + var12), (double)0.0F).tex((double)1.0F, (double)1.0F).color(128, 128, 128, 255).w();
            var7.pos((double)var5, (double)var13, (double)0.0F).tex((double)1.0F, (double)0.0F).color(128, 128, 128, 255).w();
            var7.pos((double)var4, (double)var13, (double)0.0F).tex((double)0.0F, (double)0.0F).color(128, 128, 128, 255).w();
            var6.draw();
            var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            var7.pos((double)var4, (double)(var13 + var12 - 1), (double)0.0F).tex((double)0.0F, (double)1.0F).color(192, 192, 192, 255).w();
            var7.pos((double)(var5 - 1), (double)(var13 + var12 - 1), (double)0.0F).tex((double)1.0F, (double)1.0F).color(192, 192, 192, 255).w();
            var7.pos((double)(var5 - 1), (double)var13, (double)0.0F).tex((double)1.0F, (double)0.0F).color(192, 192, 192, 255).w();
            var7.pos((double)var4, (double)var13, (double)0.0F).tex((double)0.0F, (double)0.0F).color(192, 192, 192, 255).w();
            var6.draw();
         }

         this.u(var1, var2);
         GlStateManager.enableTexture2D();
         GlStateManager.shadeModel(7424);
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
      }

   }
}
