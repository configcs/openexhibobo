package net.minecraft.client.gui;

import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class Gui {
   public static final ResourceLocation optionsBackground = new ResourceLocation("textures/gui/options_background.png");
   public static final ResourceLocation A = new ResourceLocation("textures/gui/container/stats_icons.png");
   public static final ResourceLocation icons = new ResourceLocation("textures/gui/icons.png");
   public float zLevel;

   public void l(int var1, int var2, int var3, int var4) {
      if (var2 < var1) {
         int var5 = var1;
         var1 = var2;
         var2 = var5;
      }

      H((float)var1, (float)var3, (float)(var2 + 1), (float)(var3 + 1), var4);
   }

   public void q(int var1, int var2, int var3, int var4) {
      if (var3 < var2) {
         int var5 = var2;
         var2 = var3;
         var3 = var5;
      }

      H((float)var1, (float)(var2 + 1), (float)(var1 + 1), (float)var3, var4);
   }

   public static void H(float var0, float var1, float var2, float var3, int var4) {
      if (var0 < var2) {
         float var5 = var0;
         var0 = var2;
         var2 = var5;
      }

      if (var1 < var3) {
         float var11 = var1;
         var1 = var3;
         var3 = var11;
      }

      float var12 = (float)(var4 >> 24 & 255) / 255.0F;
      float var6 = (float)(var4 >> 16 & 255) / 255.0F;
      float var7 = (float)(var4 >> 8 & 255) / 255.0F;
      float var8 = (float)(var4 & 255) / 255.0F;
      Tessellator var9 = Tessellator.getInstance();
      WorldRenderer var10 = var9.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var6, var7, var8, var12);
      var10.begin(7, DefaultVertexFormats.POSITION);
      var10.pos((double)var0, (double)var3, (double)0.0F).w();
      var10.pos((double)var2, (double)var3, (double)0.0F).w();
      var10.pos((double)var2, (double)var1, (double)0.0F).w();
      var10.pos((double)var0, (double)var1, (double)0.0F).w();
      var9.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void k(double var0, double var2, double var4, double var6, int var8) {
      if (var0 < var4) {
         double var9 = var0;
         var0 = var4;
         var4 = var9;
      }

      if (var2 < var6) {
         double var15 = var2;
         var2 = var6;
         var6 = var15;
      }

      float var16 = (float)(var8 >> 24 & 255) / 255.0F;
      float var10 = (float)(var8 >> 16 & 255) / 255.0F;
      float var11 = (float)(var8 >> 8 & 255) / 255.0F;
      float var12 = (float)(var8 & 255) / 255.0F;
      Tessellator var13 = Tessellator.getInstance();
      WorldRenderer var14 = var13.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var10, var11, var12, var16);
      var14.begin(7, DefaultVertexFormats.POSITION);
      var14.pos(var0, var6, (double)0.0F).w();
      var14.pos(var4, var6, (double)0.0F).w();
      var14.pos(var4, var2, (double)0.0F).w();
      var14.pos(var0, var2, (double)0.0F).w();
      var13.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void E(float var0, float var1, float var2, float var3, Color var4) {
      boolean var5 = GL11.glIsEnabled(3553);
      boolean var6 = GL11.glIsEnabled(3042);
      if (var5) {
         GL11.glDisable(3553);
      }

      if (!var6) {
         GL11.glEnable(3042);
      }

      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glColor4f((float)var4.getRed() / 255.0F, (float)var4.getGreen() / 255.0F, (float)var4.getBlue() / 255.0F, (float)var4.getAlpha() / 255.0F);
      GL11.glBegin(7);
      GL11.glVertex2f(var0 + var2, var1);
      GL11.glVertex2f(var0, var1);
      GL11.glVertex2f(var0, var1 + var3);
      GL11.glVertex2f(var0 + var2, var1 + var3);
      GL11.glEnd();
      GL11.glDisable(2848);
      if (!var6) {
         GL11.glDisable(3042);
      }

      if (var5) {
         GL11.glEnable(3553);
      }

      GlStateManager.resetColor();
   }

   public void drawGradientRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      float var7 = (float)(var5 >> 24 & 255) / 255.0F;
      float var8 = (float)(var5 >> 16 & 255) / 255.0F;
      float var9 = (float)(var5 >> 8 & 255) / 255.0F;
      float var10 = (float)(var5 & 255) / 255.0F;
      float var11 = (float)(var6 >> 24 & 255) / 255.0F;
      float var12 = (float)(var6 >> 16 & 255) / 255.0F;
      float var13 = (float)(var6 >> 8 & 255) / 255.0F;
      float var14 = (float)(var6 & 255) / 255.0F;
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.shadeModel(7425);
      Tessellator var15 = Tessellator.getInstance();
      WorldRenderer var16 = var15.getWorldRenderer();
      var16.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var16.pos((double)var3, (double)var2, (double)this.zLevel).color(var8, var9, var10, var7).w();
      var16.pos((double)var1, (double)var2, (double)this.zLevel).color(var8, var9, var10, var7).w();
      var16.pos((double)var1, (double)var4, (double)this.zLevel).color(var12, var13, var14, var11).w();
      var16.pos((double)var3, (double)var4, (double)this.zLevel).color(var12, var13, var14, var11).w();
      var15.draw();
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
   }

   public void drawCenteredString(FontRenderer var1, String var2, int var3, int var4, int var5) {
      var1.drawStringWithShadow(var2, (double)((float)(var3 - var1.getStringWidthCached(var2) / 2)), (double)((float)var4), var5);
   }

   public void Q(FontRenderer var1, String var2, int var3, int var4, int var5) {
      var1.drawStringWithShadow(var2, (double)((float)var3), (double)((float)var4), var5);
   }

   public void drawTexturedModalRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      float var7 = 0.00390625F;
      float var8 = 0.00390625F;
      Tessellator var9 = Tessellator.getInstance();
      WorldRenderer var10 = var9.getWorldRenderer();
      var10.begin(7, DefaultVertexFormats.POSITION_TEX);
      var10.pos((double)(var1 + 0), (double)(var2 + var6), (double)this.zLevel).tex((double)((float)(var3 + 0) * var7), (double)((float)(var4 + var6) * var8)).w();
      var10.pos((double)(var1 + var5), (double)(var2 + var6), (double)this.zLevel).tex((double)((float)(var3 + var5) * var7), (double)((float)(var4 + var6) * var8)).w();
      var10.pos((double)(var1 + var5), (double)(var2 + 0), (double)this.zLevel).tex((double)((float)(var3 + var5) * var7), (double)((float)(var4 + 0) * var8)).w();
      var10.pos((double)(var1 + 0), (double)(var2 + 0), (double)this.zLevel).tex((double)((float)(var3 + 0) * var7), (double)((float)(var4 + 0) * var8)).w();
      var9.draw();
   }

   public void drawTexturedModalRect(float var1, float var2, int var3, int var4, int var5, int var6) {
      float var7 = 0.00390625F;
      float var8 = 0.00390625F;
      Tessellator var9 = Tessellator.getInstance();
      WorldRenderer var10 = var9.getWorldRenderer();
      var10.begin(7, DefaultVertexFormats.POSITION_TEX);
      var10.pos((double)(var1 + 0.0F), (double)(var2 + (float)var6), (double)this.zLevel).tex((double)((float)(var3 + 0) * var7), (double)((float)(var4 + var6) * var8)).w();
      var10.pos((double)(var1 + (float)var5), (double)(var2 + (float)var6), (double)this.zLevel).tex((double)((float)(var3 + var5) * var7), (double)((float)(var4 + var6) * var8)).w();
      var10.pos((double)(var1 + (float)var5), (double)(var2 + 0.0F), (double)this.zLevel).tex((double)((float)(var3 + var5) * var7), (double)((float)(var4 + 0) * var8)).w();
      var10.pos((double)(var1 + 0.0F), (double)(var2 + 0.0F), (double)this.zLevel).tex((double)((float)(var3 + 0) * var7), (double)((float)(var4 + 0) * var8)).w();
      var9.draw();
   }

   public void drawTexturedModalRect(int var1, int var2, TextureAtlasSprite var3, int var4, int var5) {
      Tessellator var6 = Tessellator.getInstance();
      WorldRenderer var7 = var6.getWorldRenderer();
      var7.begin(7, DefaultVertexFormats.POSITION_TEX);
      var7.pos((double)(var1 + 0), (double)(var2 + var5), (double)this.zLevel).tex((double)var3.getMinU(), (double)var3.getMaxV()).w();
      var7.pos((double)(var1 + var4), (double)(var2 + var5), (double)this.zLevel).tex((double)var3.getMaxU(), (double)var3.getMaxV()).w();
      var7.pos((double)(var1 + var4), (double)(var2 + 0), (double)this.zLevel).tex((double)var3.getMaxU(), (double)var3.getMinV()).w();
      var7.pos((double)(var1 + 0), (double)(var2 + 0), (double)this.zLevel).tex((double)var3.getMinU(), (double)var3.getMinV()).w();
      var6.draw();
   }

   public static void drawModalRectWithCustomSizedTexture(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
      float var8 = 1.0F / var6;
      float var9 = 1.0F / var7;
      Tessellator var10 = Tessellator.getInstance();
      WorldRenderer var11 = var10.getWorldRenderer();
      var11.begin(7, DefaultVertexFormats.POSITION_TEX);
      var11.pos((double)var0, (double)(var1 + var5), (double)0.0F).tex((double)(var2 * var8), (double)((var3 + (float)var5) * var9)).w();
      var11.pos((double)(var0 + var4), (double)(var1 + var5), (double)0.0F).tex((double)((var2 + (float)var4) * var8), (double)((var3 + (float)var5) * var9)).w();
      var11.pos((double)(var0 + var4), (double)var1, (double)0.0F).tex((double)((var2 + (float)var4) * var8), (double)(var3 * var9)).w();
      var11.pos((double)var0, (double)var1, (double)0.0F).tex((double)(var2 * var8), (double)(var3 * var9)).w();
      var10.draw();
   }

   public static void s(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 1.0F / var6;
      float var9 = 1.0F / var7;
      Tessellator var10 = Tessellator.getInstance();
      WorldRenderer var11 = var10.getWorldRenderer();
      var11.begin(7, DefaultVertexFormats.POSITION_TEX);
      var11.pos((double)var0, (double)(var1 + var5), (double)0.0F).tex((double)(var2 * var8), (double)((var3 + var5) * var9)).w();
      var11.pos((double)(var0 + var4), (double)(var1 + var5), (double)0.0F).tex((double)((var2 + var4) * var8), (double)((var3 + var5) * var9)).w();
      var11.pos((double)(var0 + var4), (double)var1, (double)0.0F).tex((double)((var2 + var4) * var8), (double)(var3 * var9)).w();
      var11.pos((double)var0, (double)var1, (double)0.0F).tex((double)(var2 * var8), (double)(var3 * var9)).w();
      var10.draw();
   }

   public static void drawScaledCustomSizeModalRect(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
      float var10 = 1.0F / var8;
      float var11 = 1.0F / var9;
      Tessellator var12 = Tessellator.getInstance();
      WorldRenderer var13 = var12.getWorldRenderer();
      var13.begin(7, DefaultVertexFormats.POSITION_TEX);
      var13.pos((double)var0, (double)(var1 + var7), (double)0.0F).tex((double)(var2 * var10), (double)((var3 + (float)var5) * var11)).w();
      var13.pos((double)(var0 + var6), (double)(var1 + var7), (double)0.0F).tex((double)((var2 + (float)var4) * var10), (double)((var3 + (float)var5) * var11)).w();
      var13.pos((double)(var0 + var6), (double)var1, (double)0.0F).tex((double)((var2 + (float)var4) * var10), (double)(var3 * var11)).w();
      var13.pos((double)var0, (double)var1, (double)0.0F).tex((double)(var2 * var10), (double)(var3 * var11)).w();
      var12.draw();
   }

   public static void O(float var0, float var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
      B(var0, var1, var2, var3, (float)var4, (float)var5, var6, var7, var8, var9);
   }

   public static void B(float var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, float var9) {
      float var10 = 1.0F / var8;
      float var11 = 1.0F / var9;
      Tessellator var12 = Tessellator.getInstance();
      WorldRenderer var13 = var12.getWorldRenderer();
      var13.begin(7, DefaultVertexFormats.POSITION_TEX);
      var13.pos((double)var0, (double)(var1 + (float)var7), (double)0.0F).tex((double)(var2 * var10), (double)((var3 + var5) * var11)).w();
      var13.pos((double)(var0 + (float)var6), (double)(var1 + (float)var7), (double)0.0F).tex((double)((var2 + var4) * var10), (double)((var3 + var5) * var11)).w();
      var13.pos((double)(var0 + (float)var6), (double)var1, (double)0.0F).tex((double)((var2 + var4) * var10), (double)(var3 * var11)).w();
      var13.pos((double)var0, (double)var1, (double)0.0F).tex((double)(var2 * var10), (double)(var3 * var11)).w();
      var12.draw();
   }
}
