package client.util;

import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

public class ShapeUtil {
   public static void drawRect(double var0, double var2, double var4, double var6, int var8) {
      if (var0 < var4) {
         double var9 = var0;
         var0 = var4;
         var4 = var9;
      }

      if (var2 < var6) {
         double var13 = var2;
         var2 = var6;
         var6 = var13;
      }

      float var14 = (float)(var8 >> 24 & 255) / 255.0F;
      float var10 = (float)(var8 >> 16 & 255) / 255.0F;
      float var11 = (float)(var8 >> 8 & 255) / 255.0F;
      float var12 = (float)(var8 & 255) / 255.0F;
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var10, var11, var12, var14);
      GL11.glBegin(7);
      GL11.glVertex3d(var0, var6, (double)0.0F);
      GL11.glVertex3d(var4, var6, (double)0.0F);
      GL11.glVertex3d(var4, var2, (double)0.0F);
      GL11.glVertex3d(var0, var2, (double)0.0F);
      GL11.glEnd();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawBorderedRect(double var0, double var2, double var4, double var6, double var8, int var10, int var11) {
      drawRect(var0 + var8, var2 + var8, var4 - var8, var6 - var8, var10);
      drawRect(var0 + var8, var2, var4 - var8, var2 + var8, var11);
      drawRect(var0, var2, var0 + var8, var6, var11);
      drawRect(var4 - var8, var2, var4, var6, var11);
      drawRect(var0 + var8, var6 - var8, var4 - var8, var6, var11);
   }

   public static void drawGradientRect(double var0, double var2, double var4, double var6, int[] var8) {
      float[] var10 = new float[var8.length];
      float[] var11 = new float[var8.length];
      float[] var12 = new float[var8.length];
      float[] var13 = new float[var8.length];

      for(int var14 = 0; var14 < var8.length; ++var14) {
         var10[var14] = (float)(var8[var14] >> 16 & 255) / 255.0F;
         var11[var14] = (float)(var8[var14] >> 8 & 255) / 255.0F;
         var12[var14] = (float)(var8[var14] & 255) / 255.0F;
         var13[var14] = (float)(var8[var14] >> 24 & 255) / 255.0F;
      }

      GL11.glPushMatrix();
      GlStateManager.disableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GlStateManager.blendFunc(770, 771);
      GlStateManager.shadeModel(7425);
      GL11.glBegin(7);
      GL11.glColor4f(var10[0], var11[0], var12[0], var13[0]);
      GL11.glVertex3d(var4, var2, (double)0.0F);
      GL11.glColor4f(var10[1], var11[1], var12[1], var13[1]);
      GL11.glVertex3d(var0, var2, (double)0.0F);
      GL11.glColor4f(var10[2], var11[2], var12[2], var13[2]);
      GL11.glVertex3d(var0, var6, (double)0.0F);
      GL11.glColor4f(var10[3], var11[3], var12[3], var13[3]);
      GL11.glVertex3d(var4, var6, (double)0.0F);
      GL11.glEnd();
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
      GL11.glPopMatrix();
   }

   public static void drawGradientBorder(double var0, double var2, double var4, double var6, int[] var8, double var9) {
      drawGradientRect(var0, var2, var4, var2 + var9, new int[]{var8[0], var8[1], var8[0], var8[1]});
      drawGradientRect(var0, var6 - var9, var4, var6, new int[]{var8[2], var8[3], var8[2], var8[3]});
      drawGradientRect(var0, var2 + var9, var0 + var9, var6 - var9, var8);
      drawGradientRect(var4 - var9, var2 + var9, var4, var6 - var9, var8);
   }

   public static void drawGradientRectWithBorder(double var0, double var2, double var4, double var6, int[] var8, int[] var9, double var10) {
      drawGradientBorder(var0, var2, var4, var6, var9, var10);
      drawGradientRect(var0 + var10, var2 + var10, var4 - var10, var6 - var10, var8);
   }

   public static int interpolateColor(int var0, int var1, float var2) {
      Color var3 = new Color(var0);
      Color var4 = new Color(var1);
      float var5 = 1.0F - var2;
      float var6 = (float)var3.getRed() * var2 + (float)var4.getRed() * var5;
      float var7 = (float)var3.getGreen() * var2 + (float)var4.getGreen() * var5;
      float var8 = (float)var3.getBlue() * var2 + (float)var4.getBlue() * var5;

      Color var9;
      try {
         var9 = new Color(var6 / 255.0F, var7 / 255.0F, var8 / 255.0F);
      } catch (Exception var11) {
         var9 = new Color(-1);
      }

      return var9.getRGB();
   }

   public static int applyAlpha(int var0, float var1) {
      try {
         Color var2 = new Color(var0);
         float var3 = 0.003921569F * (float)var2.getRed();
         float var4 = 0.003921569F * (float)var2.getGreen();
         float var5 = 0.003921569F * (float)var2.getBlue();
         return (new Color(var3, var4, var5, var1)).getRGB();
      } catch (Throwable var6) {
         var6.printStackTrace();
         return var0;
      }
   }
}
