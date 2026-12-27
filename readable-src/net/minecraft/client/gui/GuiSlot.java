package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;

public abstract class GuiSlot {
   public final Minecraft mc;
   public int width;
   public int R;
   public int top;
   public int bottom;
   public int right;
   public int left;
   public final int slotHeight;
   public int scrollUpButtonID;
   public int scrollDownButtonID;
   public int mouseX;
   public int t;
   public boolean f = true;
   public int initialClickY = -2;
   public float scrollMultiplier;
   public float amountScrolled;
   public int C = -1;
   public long lastClicked;
   public boolean I = true;
   public boolean showSelectionBox = true;
   public boolean hasListHeader;
   public int headerPadding;
   public boolean enabled = true;
   public static final long m = 250L;

   public GuiSlot(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
      this.mc = var1;
      this.width = var2;
      this.R = var3;
      this.top = var4;
      this.bottom = var5;
      this.slotHeight = var6;
      this.left = 0;
      this.right = var2;
   }

   public void setDimensions(int var1, int var2, int var3, int var4) {
      this.width = var1;
      this.R = var2;
      this.top = var3;
      this.bottom = var4;
      this.left = 0;
      this.right = var1;
   }

   public void setShowSelectionBox(boolean var1) {
      this.showSelectionBox = var1;
   }

   public void setHasListHeader(boolean var1, int var2) {
      this.hasListHeader = var1;
      this.headerPadding = var2;
      if (!var1) {
         this.headerPadding = 0;
      }

   }

   public abstract int getSize();

   public abstract void elementClicked(int var1, boolean var2, int var3, int var4);

   public abstract boolean isSelected(int var1);

   public int getContentHeight() {
      return this.getSize() * this.slotHeight + this.headerPadding;
   }

   public abstract void drawBackground();

   public void k(int var1, int var2, int var3) {
   }

   public abstract void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6);

   public void drawListHeader(int var1, int var2, Tessellator var3) {
   }

   public void W(int var1, int var2) {
   }

   public void u(int var1, int var2) {
   }

   public int getSlotIndexFromScreenCoords(int var1, int var2) {
      int var3 = this.left + this.width / 2 - this.getListWidth() / 2;
      int var4 = this.left + this.width / 2 + this.getListWidth() / 2;
      int var5 = var2 - this.top - this.headerPadding + (int)this.amountScrolled - 4;
      int var6 = var5 / this.slotHeight;
      return var1 < this.getScrollBarX() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getSize() ? var6 : -1;
   }

   public void registerScrollButtons(int var1, int var2) {
      this.scrollUpButtonID = var1;
      this.scrollDownButtonID = var2;
   }

   public void bindAmountScrolled() {
      this.amountScrolled = MathHelper.clamp_float(this.amountScrolled, 0.0F, (float)this.P());
   }

   public int P() {
      return Math.max(0, this.getContentHeight() - (this.bottom - this.top - 4));
   }

   public int getAmountScrolled() {
      return (int)this.amountScrolled;
   }

   public boolean isMouseYWithinSlotBounds(int var1) {
      return var1 >= this.top && var1 <= this.bottom && this.mouseX >= this.left && this.mouseX <= this.right;
   }

   public void scrollBy(int var1) {
      this.amountScrolled += (float)var1;
      this.bindAmountScrolled();
      this.initialClickY = -2;
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id == this.scrollUpButtonID) {
            this.amountScrolled -= (float)(this.slotHeight * 2 / 3);
            this.initialClickY = -2;
            this.bindAmountScrolled();
         } else if (var1.id == this.scrollDownButtonID) {
            this.amountScrolled += (float)(this.slotHeight * 2 / 3);
            this.initialClickY = -2;
            this.bindAmountScrolled();
         }
      }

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
         this.drawContainerBackground(var6);
         int var8 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int var9 = this.top + 4 - (int)this.amountScrolled;
         if (this.hasListHeader) {
            this.drawListHeader(var8, var9, var6);
         }

         this.drawSelectionBox(var8, var9, var1, var2);
         GlStateManager.disableDepth();
         byte var10 = 4;
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.R, 255, 255);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
         GlStateManager.disableAlpha();
         GlStateManager.shadeModel(7425);
         GlStateManager.disableTexture2D();
         var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         var7.pos((double)this.left, (double)(this.top + var10), (double)0.0F).tex((double)0.0F, (double)1.0F).color(0, 0, 0, 0).w();
         var7.pos((double)this.right, (double)(this.top + var10), (double)0.0F).tex((double)1.0F, (double)1.0F).color(0, 0, 0, 0).w();
         var7.pos((double)this.right, (double)this.top, (double)0.0F).tex((double)1.0F, (double)0.0F).color(0, 0, 0, 255).w();
         var7.pos((double)this.left, (double)this.top, (double)0.0F).tex((double)0.0F, (double)0.0F).color(0, 0, 0, 255).w();
         var6.draw();
         var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         var7.pos((double)this.left, (double)this.bottom, (double)0.0F).tex((double)0.0F, (double)1.0F).color(0, 0, 0, 255).w();
         var7.pos((double)this.right, (double)this.bottom, (double)0.0F).tex((double)1.0F, (double)1.0F).color(0, 0, 0, 255).w();
         var7.pos((double)this.right, (double)(this.bottom - var10), (double)0.0F).tex((double)1.0F, (double)0.0F).color(0, 0, 0, 0).w();
         var7.pos((double)this.left, (double)(this.bottom - var10), (double)0.0F).tex((double)0.0F, (double)0.0F).color(0, 0, 0, 0).w();
         var6.draw();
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

   public void handleMouseInput() {
      if (this.isMouseYWithinSlotBounds(this.t)) {
         if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState() && this.t >= this.top && this.t <= this.bottom) {
            int var2 = (this.width - this.getListWidth()) / 2;
            int var3 = (this.width + this.getListWidth()) / 2;
            int var4 = this.t - this.top - this.headerPadding + (int)this.amountScrolled - 4;
            int var5 = var4 / this.slotHeight;
            if (var5 < this.getSize() && this.mouseX >= var2 && this.mouseX <= var3 && var5 >= 0 && var4 >= 0) {
               this.elementClicked(var5, false, this.mouseX, this.t);
               this.C = var5;
            } else if (this.mouseX >= var2 && this.mouseX <= var3 && var4 < 0) {
               this.W(this.mouseX - var2, this.t - this.top + (int)this.amountScrolled - 4);
            }
         }

         if (Mouse.isButtonDown(0) && this.getEnabled()) {
            if (this.initialClickY != -1) {
               if (this.initialClickY >= 0) {
                  this.amountScrolled -= (float)(this.t - this.initialClickY) * this.scrollMultiplier;
                  this.initialClickY = this.t;
               }
            } else {
               boolean var11 = true;
               if (this.t >= this.top && this.t <= this.bottom) {
                  int var13 = (this.width - this.getListWidth()) / 2;
                  int var14 = (this.width + this.getListWidth()) / 2;
                  int var15 = this.t - this.top - this.headerPadding + (int)this.amountScrolled - 4;
                  int var6 = var15 / this.slotHeight;
                  if (var6 < this.getSize() && this.mouseX >= var13 && this.mouseX <= var14 && var6 >= 0 && var15 >= 0) {
                     boolean var7 = var6 == this.C && Minecraft.getSystemTime() - this.lastClicked < m;
                     this.elementClicked(var6, var7, this.mouseX, this.t);
                     this.C = var6;
                     this.lastClicked = Minecraft.getSystemTime();
                  } else if (this.mouseX >= var13 && this.mouseX <= var14 && var15 < 0) {
                     this.W(this.mouseX - var13, this.t - this.top + (int)this.amountScrolled - 4);
                     var11 = false;
                  }

                  int var16 = this.getScrollBarX();
                  int var8 = var16 + 6;
                  if (this.mouseX >= var16 && this.mouseX <= var8) {
                     this.scrollMultiplier = -1.0F;
                     int var9 = this.P();
                     if (var9 < 1) {
                        var9 = 1;
                     }

                     int var10 = (int)((float)((this.bottom - this.top) * (this.bottom - this.top)) / (float)this.getContentHeight());
                     var10 = MathHelper.clamp_int(var10, 32, this.bottom - this.top - 8);
                     this.scrollMultiplier /= (float)(this.bottom - this.top - var10) / (float)var9;
                  } else {
                     this.scrollMultiplier = 1.0F;
                  }

                  if (var11) {
                     this.initialClickY = this.t;
                  } else {
                     this.initialClickY = -2;
                  }
               } else {
                  this.initialClickY = -2;
               }
            }
         } else {
            this.initialClickY = -1;
         }

         int var12 = Mouse.getEventDWheel();
         if (var12 != 0) {
            if (var12 > 0) {
               var12 = -1;
            } else if (var12 < 0) {
               var12 = 1;
            }

            this.amountScrolled += (float)(var12 * this.slotHeight / 2);
         }
      }

   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public boolean getEnabled() {
      return this.enabled;
   }

   public int getListWidth() {
      return 220;
   }

   public void drawSelectionBox(int var1, int var2, int var3, int var4) {
      int var6 = this.getSize();
      Tessellator var7 = Tessellator.getInstance();
      WorldRenderer var8 = var7.getWorldRenderer();

      for(int var9 = 0; var9 < var6; ++var9) {
         int var10 = var2 + var9 * this.slotHeight + this.headerPadding;
         int var11 = this.slotHeight - 4;
         if (var10 > this.bottom || var10 + var11 < this.top) {
            this.k(var9, var1, var10);
         }

         if (this.showSelectionBox && this.isSelected(var9)) {
            int var12 = this.left + (this.width / 2 - this.getListWidth() / 2);
            int var13 = this.left + this.width / 2 + this.getListWidth() / 2;
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableTexture2D();
            var8.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            var8.pos((double)var12, (double)(var10 + var11 + 2), (double)0.0F).tex((double)0.0F, (double)1.0F).color(128, 128, 128, 255).w();
            var8.pos((double)var13, (double)(var10 + var11 + 2), (double)0.0F).tex((double)1.0F, (double)1.0F).color(128, 128, 128, 255).w();
            var8.pos((double)var13, (double)(var10 - 2), (double)0.0F).tex((double)1.0F, (double)0.0F).color(128, 128, 128, 255).w();
            var8.pos((double)var12, (double)(var10 - 2), (double)0.0F).tex((double)0.0F, (double)0.0F).color(128, 128, 128, 255).w();
            var8.pos((double)(var12 + 1), (double)(var10 + var11 + 1), (double)0.0F).tex((double)0.0F, (double)1.0F).color(0, 0, 0, 255).w();
            var8.pos((double)(var13 - 1), (double)(var10 + var11 + 1), (double)0.0F).tex((double)1.0F, (double)1.0F).color(0, 0, 0, 255).w();
            var8.pos((double)(var13 - 1), (double)(var10 - 1), (double)0.0F).tex((double)1.0F, (double)0.0F).color(0, 0, 0, 255).w();
            var8.pos((double)(var12 + 1), (double)(var10 - 1), (double)0.0F).tex((double)0.0F, (double)0.0F).color(0, 0, 0, 255).w();
            var7.draw();
            GlStateManager.enableTexture2D();
         }

         if (!(this instanceof GuiResourcePackList) || var10 >= this.top - this.slotHeight && var10 <= this.bottom) {
            this.drawSlot(var9, var1, var10, var11, var3, var4);
         }
      }

   }

   public int getScrollBarX() {
      return this.width / 2 + 124;
   }

   public void overlayBackground(int var1, int var2, int var3, int var4) {
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      float var7 = 32.0F;
      var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var6.pos((double)this.left, (double)var2, (double)0.0F).tex((double)0.0F, (double)((float)var2 / 32.0F)).color(64, 64, 64, var4).w();
      var6.pos((double)(this.left + this.width), (double)var2, (double)0.0F).tex((double)((float)this.width / 32.0F), (double)((float)var2 / 32.0F)).color(64, 64, 64, var4).w();
      var6.pos((double)(this.left + this.width), (double)var1, (double)0.0F).tex((double)((float)this.width / 32.0F), (double)((float)var1 / 32.0F)).color(64, 64, 64, var3).w();
      var6.pos((double)this.left, (double)var1, (double)0.0F).tex((double)0.0F, (double)((float)var1 / 32.0F)).color(64, 64, 64, var3).w();
      var5.draw();
   }

   public void setSlotXBoundsFromLeft(int var1) {
      this.left = var1;
      this.right = var1 + this.width;
   }

   public int getSlotHeight() {
      return this.slotHeight;
   }

   public void drawContainerBackground(Tessellator var1) {
      WorldRenderer var2 = var1.getWorldRenderer();
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      float var3 = 32.0F;
      var2.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var2.pos((double)this.left, (double)this.bottom, (double)0.0F).tex((double)((float)this.left / var3), (double)((float)(this.bottom + (int)this.amountScrolled) / var3)).color(32, 32, 32, 255).w();
      var2.pos((double)this.right, (double)this.bottom, (double)0.0F).tex((double)((float)this.right / var3), (double)((float)(this.bottom + (int)this.amountScrolled) / var3)).color(32, 32, 32, 255).w();
      var2.pos((double)this.right, (double)this.top, (double)0.0F).tex((double)((float)this.right / var3), (double)((float)(this.top + (int)this.amountScrolled) / var3)).color(32, 32, 32, 255).w();
      var2.pos((double)this.left, (double)this.top, (double)0.0F).tex((double)((float)this.left / var3), (double)((float)(this.top + (int)this.amountScrolled) / var3)).color(32, 32, 32, 255).w();
      var1.draw();
   }
}
