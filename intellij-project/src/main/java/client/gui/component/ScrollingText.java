package client.gui.component;

import client.gui.ScrollDirection;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

public class ScrollingText {
   public final String displayText;
   public final float contentWidth;
   public final int viewportWidth;
   public final int fontSize;
   public final int gradientStartColor;
   public final int gradientEndColor;
   public final int fadeColor;
   public float uiScale = 1.0F;
   public ScrollingText scrollingText;
   public ScrollingText scrollingText_2;
   public long lastUpdateTime;
   public long scrollStartTime;
   public float scrollOffset;
   public ScrollDirection scrollDirection;

   public ScrollingText(String var1, int var2, int var3, int var4, int var5) {
      this.scrollDirection = ScrollDirection.LEFT;
      this.displayText = var1;
      this.contentWidth = (float)Minecraft.getMinecraft().fontRendererObj.getStringWidthCached(var1) * ((float)var3 / (float)Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT);
      this.viewportWidth = var2;
      this.fontSize = var3;
      this.gradientStartColor = var4;
      this.gradientEndColor = (var4 >> 16 & 255) << 16 | (var4 >> 8 & 255) << 8 | var4 & 255;
      this.fadeColor = var5;
   }

   public String getText() {
      return this.displayText;
   }

   public void setScrollingText(ScrollingText var1) {
      this.scrollingText = var1;
   }

   public void setScrollingText_2(ScrollingText var1) {
      this.scrollingText_2 = var1;
   }

   public float getAmount_2() {
      return this.uiScale;
   }

   public void setAmount_2(float var1) {
      this.uiScale = var1;
   }

   public void render(float var1, float var2) {
      if (this.contentWidth > (float)this.viewportWidth) {
         double var4 = (double)(Minecraft.getSystemTime() - this.lastUpdateTime) / (double)50.0F;
         this.lastUpdateTime = Minecraft.getSystemTime();
         switch (this.scrollDirection.ordinal()) {
            case 0:
               if (this.scrollStartTime == 0L) {
                  this.scrollStartTime = this.lastUpdateTime;
               }

               if ((this.scrollingText_2 == null || this.scrollingText_2.contentWidth <= (float)this.scrollingText_2.viewportWidth || this.scrollingText_2.scrollDirection == ScrollDirection.LEFT && this.scrollingText_2.scrollStartTime != 0L && this.scrollingText_2.lastUpdateTime - this.scrollingText_2.scrollStartTime > 4000L) && (this.scrollingText == null || this.scrollingText.contentWidth <= (float)this.scrollingText.viewportWidth || this.scrollingText.scrollDirection != ScrollDirection.LEFT) && this.lastUpdateTime - this.scrollStartTime > 4000L) {
                  this.scrollStartTime = 0L;
                  this.scrollDirection = ScrollDirection.SCROLL_RIGHT;
               }
               break;
            case 1:
               this.scrollOffset = (float)((double)this.scrollOffset + var4);
               if (this.scrollOffset >= this.contentWidth - (float)this.viewportWidth) {
                  this.scrollOffset = this.contentWidth - (float)this.viewportWidth;
                  this.scrollDirection = ScrollDirection.RIGHT;
               }
               break;
            case 2:
               if (this.scrollStartTime == 0L) {
                  this.scrollStartTime = this.lastUpdateTime;
               }

               if ((this.scrollingText_2 == null || this.scrollingText_2.contentWidth <= (float)this.scrollingText_2.viewportWidth || this.scrollingText_2.scrollDirection == ScrollDirection.RIGHT && this.scrollingText_2.scrollStartTime != 0L && this.scrollingText_2.lastUpdateTime - this.scrollingText_2.scrollStartTime > 2500L) && (this.scrollingText == null || this.scrollingText.contentWidth <= (float)this.scrollingText.viewportWidth || this.scrollingText.scrollDirection != ScrollDirection.RIGHT) && this.lastUpdateTime - this.scrollStartTime > 2500L) {
                  this.scrollStartTime = 0L;
                  this.scrollDirection = ScrollDirection.SCROLL_LEFT;
               }
               break;
            case 3:
               this.scrollOffset = (float)((double)this.scrollOffset - var4);
               if (this.scrollOffset <= 0.0F) {
                  this.scrollOffset = 0.0F;
                  this.scrollDirection = ScrollDirection.LEFT;
               }
         }
      }

      ScaledResolution var6 = new ScaledResolution(Minecraft.getMinecraft());
      float var5 = (float)var6.getScaleFactor() * this.uiScale;
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      this.drawScaledText(this.displayText, var1 - this.scrollOffset, var2, -1, (float)this.fontSize / 10.0F);
      ScissorUtil.applyDepthFunc(518);
      RenderUtil.drawRectImmediate((double)(var1 - 4.0F), (double)var2, (double)(var1 + (float)this.viewportWidth), (double)(var2 + (float)this.fontSize), ColorUtil.grayscale(175));
      ScissorUtil.endScissor();
      if (this.scrollOffset > 0.0F) {
         GlStateManager.pushMatrix();
         RenderUtil.drawHorizontalGradient((double)(var1 - 4.0F), (double)var2, (double)var1, (double)(var2 + (float)this.fontSize), this.gradientStartColor, this.gradientEndColor);
         GlStateManager.color(0.0F, 0.0F, 0.0F, 0.0F);
         GlStateManager.popMatrix();
      }

      if (this.contentWidth > (float)this.viewportWidth && this.scrollOffset < this.contentWidth - (float)this.viewportWidth) {
         GlStateManager.pushMatrix();
         RenderUtil.drawHorizontalGradient((double)(var1 + (float)this.viewportWidth - 5.0F), (double)var2, (double)(var1 + (float)this.viewportWidth), (double)(var2 + (float)this.fontSize), this.gradientEndColor, this.gradientStartColor);
         GlStateManager.color(0.0F, 0.0F, 0.0F, 0.0F);
         GlStateManager.popMatrix();
      }

   }

   public void drawScaledText(String var1, float var2, float var3, int var4, float var5) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(var2, var3, 1.0F);
      GlStateManager.scale(var5, var5, var5);
      Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var1, 0.0F, 0.0F, var4);
      GlStateManager.popMatrix();
   }
}
