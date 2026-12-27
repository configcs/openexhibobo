package client.util;

import client.minecraft.MinecraftHolder;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class RenderUtil {
   public static final double[] valArray = new double[]{(double)-1337.0F, (double)-1337.0F, (double)-1337.0F, (double)-1337.0F};
   public static boolean hadLightingEnabled;

   public static double[] computeValArray(double var0, double var2, double var4) {
      FloatBuffer var6 = BufferUtils.createFloatBuffer(3);
      IntBuffer var7 = BufferUtils.createIntBuffer(16);
      FloatBuffer var8 = BufferUtils.createFloatBuffer(16);
      FloatBuffer var9 = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(2982, var8);
      GL11.glGetFloat(2983, var9);
      GL11.glGetInteger(2978, var7);
      boolean var10 = GLU.gluProject((float)var0, (float)var2, (float)var4, var8, var9, var7, var6);
      return var10 ? new double[]{(double)var6.get(0), (double)((float)Display.getHeight() - var6.get(1)), (double)var6.get(2)} : null;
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

   public static void projectToRenderPoint(double var0, double var2, double var4, RenderPoint var6) {
      GL11.glGetFloat(2982, var6.floatBuffer_2);
      GL11.glGetFloat(2983, var6.floatBuffer_3);
      GL11.glGetInteger(2978, var6.intBuffer);
      boolean var8 = GLU.gluProject((float)var0, (float)var2, (float)var4, var6.floatBuffer_2, var6.floatBuffer_3, var6.intBuffer, var6.floatBuffer);
      if (var8) {
         var6.valArray[0] = (double)var6.floatBuffer.get(0);
         var6.valArray[1] = (double)((float)Display.getHeight() - var6.floatBuffer.get(1));
         var6.valArray[2] = (double)var6.floatBuffer.get(2);
      }

      var6.valArray[0] = var6.valArray[1] = var6.valArray[2] = (double)-1337.0F;
   }

   public static double[] computeValArray(double var0, double var2, double var4, ProjectionBuffer var6) {
      GL11.glGetFloat(2982, var6.floatBuffer_2);
      GL11.glGetFloat(2983, var6.floatBuffer_3);
      GL11.glGetInteger(2978, var6.intBuffer);
      boolean var7 = GLU.gluProject((float)var0, (float)var2, (float)var4, var6.floatBuffer_2, var6.floatBuffer_3, var6.intBuffer, var6.floatBuffer);
      return var7 ? new double[]{(double)var6.floatBuffer.get(0), (double)((float)Display.getHeight() - var6.floatBuffer.get(1)), (double)var6.floatBuffer.get(2)} : null;
   }

   public static void projectRotatedBounds(double var0, double var2, double var4, float var6, AxisAlignedBB var7, ProjectionBuffer var8) {
      Minecraft var9 = Minecraft.getMinecraft();
      float var10 = net.minecraft.util.MathHelper.wrapAngleTo180_float(var9.thePlayer.rotationYaw + var6);
      double[] var11 = new double[3];
      double[] var12 = new double[3];
      double[] var13 = new double[3];
      double[] var14 = new double[3];
   }

   public static void projectBoundingBox(double var0, double var2, double var4, AxisAlignedBB var6, ProjectionBuffer var7) {
      double[][] var9 = new double[][]{{var0 + var6.minX, var2 + var6.minY, var4 + var6.minZ}, {var0 + var6.maxX, var2 + var6.minY, var4 + var6.minZ}, {var0 + var6.maxX, var2 + var6.minY, var4 + var6.maxZ}, {var0 + var6.minX, var2 + var6.minY, var4 + var6.maxZ}, {var0 + var6.minX, var2 + var6.maxY, var4 + var6.minZ}, {var0 + var6.maxX, var2 + var6.maxY, var4 + var6.minZ}, {var0 + var6.maxX, var2 + var6.maxY, var4 + var6.maxZ}, {var0 + var6.minX, var2 + var6.maxY, var4 + var6.maxZ}};
      double[][] var10 = new double[8][2];
      int var11 = 0;
      if (var11 < var9.length) {
         double[] var12 = var9[var11];
         double[] var13 = computeValArray(var12[0], var12[1], var12[2], var7);
         if (var13 == null || var13[2] < (double)0.0F || var13[2] > (double)1.0F) {
            var7.valArray[0] = (double)-1337.0F;
            var7.valArray[1] = (double)-1337.0F;
            var7.valArray[2] = (double)-1337.0F;
            var7.valArray[3] = (double)-1337.0F;
            return;
         }

         var10[var11][0] = var13[0];
         var10[var11][1] = var13[1];
         ++var11;
      }

      double var24 = var10[0][0];
      double var25 = var10[0][1];
      double var15 = var10[7][0];
      double var17 = var10[7][1];
      int var20 = var10.length;
      int var21 = 0;
      if (var21 < var20) {
         double[] var22 = var10[var21];
         var24 = Math.min(var22[0], var24);
         var15 = Math.max(var22[0], var15);
         var25 = Math.min(var22[1], var25);
         var17 = Math.max(var22[1], var17);
         ++var21;
      }

      var7.valArray[0] = var24;
      var7.valArray[1] = var25;
      var7.valArray[2] = var15;
      var7.valArray[3] = var17;
   }

   public static void drawOutlinedText(String var0, float var1, float var2, int var3) {
      Minecraft var4 = Minecraft.getMinecraft();
      String var5 = StringUtils.u(var0);
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      var4.fontRendererObj.drawStringWithShadow(var0, var1, var2, -1);
      ScissorUtil.applyDepthFunc(513);
      var4.fontRendererObj.drawStringWithShadow(var5, var1 - 0.5F, var2, ColorUtil.grayscale(5, var3 >> 24 & 255));
      var4.fontRendererObj.drawStringWithShadow(var5, var1 + 0.5F, var2, ColorUtil.grayscale(5, var3 >> 24 & 255));
      var4.fontRendererObj.drawStringWithShadow(var5, var1, var2 + 0.5F, ColorUtil.grayscale(5, var3 >> 24 & 255));
      var4.fontRendererObj.drawStringWithShadow(var5, var1, var2 - 0.5F, ColorUtil.grayscale(5, var3 >> 24 & 255));
      ScissorUtil.endScissor();
      var4.fontRendererObj.drawStringWithShadow(var0, var1, var2, var3);
   }

   public static void setDepthState(boolean var0) {
      if (var0) {
         GlStateManager.enableBlend();
         GL11.glEnable(2848);
         GlStateManager.disableDepth();
         GlStateManager.disableTexture2D();
         GlStateManager.blendFunc(770, 771);
         GL11.glHint(3154, 4354);
      } else {
         GlStateManager.disableBlend();
         GlStateManager.enableTexture2D();
         GL11.glDisable(2848);
         GlStateManager.enableDepth();
      }

      GlStateManager.depthMask(!var0);
   }

   public static void drawTracer(double var0, double var2, double var4, double var6, int var8) {
      float var9 = (float)(var8 >> 24 & 255) / 255.0F;
      float var10 = (float)(var8 >> 16 & 255) / 255.0F;
      float var11 = (float)(var8 >> 8 & 255) / 255.0F;
      float var12 = (float)(var8 & 255) / 255.0F;
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GL11.glPushMatrix();
      GL11.glEnable(2848);
      GL11.glEnable(2881);
      GL11.glEnable(2832);
      GL11.glEnable(3042);
      GL11.glColor4f(var10, var11, var12, var9);
      GL11.glBegin(7);
      GL11.glVertex2d(var4 + 1.300000011920929, var2);
      GL11.glVertex2d(var0 + (double)1.0F, var2);
      GL11.glVertex2d(var0 - 1.300000011920929, var6);
      GL11.glVertex2d(var4 - (double)1.0F, var6);
      GL11.glEnd();
      GL11.glDisable(2848);
      GL11.glDisable(2881);
      GL11.glDisable(2832);
      GL11.glDisable(3042);
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GL11.glPopMatrix();
   }

   public static void drawVerticalGradient(double var0, double var2, double var4, double var6, int var8, int var9) {
      float var10 = (float)(var8 >> 24 & 255) / 255.0F;
      float var11 = (float)(var8 >> 16 & 255) / 255.0F;
      float var12 = (float)(var8 >> 8 & 255) / 255.0F;
      float var13 = (float)(var8 & 255) / 255.0F;
      float var14 = (float)(var9 >> 24 & 255) / 255.0F;
      float var15 = (float)(var9 >> 16 & 255) / 255.0F;
      float var16 = (float)(var9 >> 8 & 255) / 255.0F;
      float var17 = (float)(var9 & 255) / 255.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glBegin(7);
      GL11.glColor4f(var11, var12, var13, var10);
      GL11.glVertex2d(var4, var2);
      GL11.glVertex2d(var0, var2);
      GL11.glColor4f(var15, var16, var17, var14);
      GL11.glVertex2d(var0, var6);
      GL11.glVertex2d(var4, var6);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glShadeModel(7424);
      GL11.glColor4d((double)1.0F, (double)1.0F, (double)1.0F, (double)1.0F);
   }

   public static void drawHorizontalGradient(double var0, double var2, double var4, double var6, int var8, int var9) {
      float var10 = (float)(var8 >> 24 & 255) / 255.0F;
      float var11 = (float)(var8 >> 16 & 255) / 255.0F;
      float var12 = (float)(var8 >> 8 & 255) / 255.0F;
      float var13 = (float)(var8 & 255) / 255.0F;
      float var14 = (float)(var9 >> 24 & 255) / 255.0F;
      float var15 = (float)(var9 >> 16 & 255) / 255.0F;
      float var16 = (float)(var9 >> 8 & 255) / 255.0F;
      float var17 = (float)(var9 & 255) / 255.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glBegin(7);
      GL11.glColor4f(var11, var12, var13, var10);
      GL11.glVertex2d(var0, var2);
      GL11.glVertex2d(var0, var6);
      GL11.glColor4f(var15, var16, var17, var14);
      GL11.glVertex2d(var4, var6);
      GL11.glVertex2d(var4, var2);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glShadeModel(7424);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawCornerGradientRect(double var0, double var2, double var4, double var6, int var8) {
      float var9 = (float)(var8 >> 24 & 255) / 255.0F;
      float var10 = (float)(var8 >> 16 & 255) / 255.0F;
      float var11 = (float)(var8 >> 8 & 255) / 255.0F;
      float var12 = (float)(var8 & 255) / 255.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glBegin(7);
      GL11.glColor4f(var10, var11, var12, var9);
      GL11.glVertex2d(var4, var2);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glVertex2d(var0, var2);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
      GL11.glVertex2d(var0, var6);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
      GL11.glVertex2d(var4, var6);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glShadeModel(7424);
   }

   public static void drawRectImmediate(double var0, double var2, double var4, double var6, int var8) {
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

   public static void drawTextureRect(double var0, double var2, float var4, float var5, double var6, double var8, float var10, float var11) {
      float var12 = 1.0F / var10;
      float var13 = 1.0F / var11;
      Tessellator var14 = Tessellator.getInstance();
      WorldRenderer var15 = var14.getWorldRenderer();
      var15.begin(7, DefaultVertexFormats.POSITION_TEX);
      var15.pos(var0, var2 + var8, (double)0.0F).tex((double)(var4 * var12), (double)((var5 + (float)var8) * var13)).w();
      var15.pos(var0 + var6, var2 + var8, (double)0.0F).tex((double)((var4 + (float)var6) * var12), (double)((var5 + (float)var8) * var13)).w();
      var15.pos(var0 + var6, var2, (double)0.0F).tex((double)((var4 + (float)var6) * var12), (double)(var5 * var13)).w();
      var15.pos(var0, var2, (double)0.0F).tex((double)(var4 * var12), (double)(var5 * var13)).w();
      var14.draw();
   }

   public static void drawBorderedRect(double var0, double var2, double var4, double var6, double var8, int var10, int var11) {
      drawRectImmediate(var0 + var8, var2 + var8, var4 - var8, var6 - var8, var10);
      drawRectImmediate(var0 + var8, var2, var4 - var8, var2 + var8, var11);
      drawRectImmediate(var0, var2, var0 + var8, var6, var11);
      drawRectImmediate(var4 - var8, var2, var4, var6, var11);
      drawRectImmediate(var0 + var8, var6 - var8, var4 - var8, var6, var11);
   }

   public static void drawBoundingBoxStub(AxisAlignedBB var0, int var1, boolean var2) {
   }

   public static void drawBoundingBoxOutline(AxisAlignedBB var0) {
      GL11.glPushMatrix();
      GL11.glBegin(3);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glBegin(3);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glBegin(1);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glEnd();
      GL11.glPopMatrix();
      GlStateManager.depthMask(true);
   }

   public static void drawBoundingBoxDiagonals(AxisAlignedBB var0) {
      GL11.glPushMatrix();
      GL11.glBegin(2);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glEnd();
      GL11.glPopMatrix();
   }

   public static void drawFilledBox(AxisAlignedBB var0) {
      GL11.glPushMatrix();
      GL11.glBegin(7);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
      GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
      GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
      GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
      GL11.glEnd();
      GL11.glPopMatrix();
   }

   public static void drawLine3D(double var0, double var2, double var4, double var6, double var8, double var10, int var12) {
      begin3D();
      float var13 = (float)(var12 >> 24 & 255) / 255.0F;
      float var14 = (float)(var12 >> 16 & 255) / 255.0F;
      float var15 = (float)(var12 >> 8 & 255) / 255.0F;
      float var16 = (float)(var12 & 255) / 255.0F;
      GL11.glColor4f(var14, var15, var16, var13);
      GL11.glBegin(3);
      GL11.glVertex3d(var0, var2, var4);
      GL11.glVertex3d(var6, var8, var10);
      GL11.glEnd();
      end3D();
   }

   public static void drawLineFromPlayer(double var0, double var2, double var4, int var6) {
      begin3D();
      float var7 = (float)(var6 >> 24 & 255) / 255.0F;
      float var8 = (float)(var6 >> 16 & 255) / 255.0F;
      float var9 = (float)(var6 >> 8 & 255) / 255.0F;
      float var10 = (float)(var6 & 255) / 255.0F;
      GL11.glColor4f(var8, var9, var10, var7);
      GL11.glLineWidth(2.0F);
      GL11.glBegin(3);
      GL11.glVertex3d((double)0.0F, (double)Minecraft.getMinecraft().thePlayer.getEyeHeight(), (double)0.0F);
      GL11.glVertex3d(var0, var2, var4);
      GL11.glEnd();
      end3D();
   }

   public static void begin3D() {
      GL11.glPushMatrix();
      hadLightingEnabled = GL11.glIsEnabled(2896);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glDisable(2929);
      GL11.glDisable(2896);
      GL11.glDepthMask(false);
      GL11.glHint(3154, 4354);
   }

   public static void end3D() {
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (hadLightingEnabled && !GL11.glIsEnabled(2896)) {
         hadLightingEnabled = false;
         GL11.glEnable(2896);
      }

   }

   public static void setColorRGBA(float var0, int var1, int var2, int var3) {
      float var4 = 0.003921569F * (float)var1;
      float var5 = 0.003921569F * (float)var2;
      float var6 = 0.003921569F * (float)var3;
      GL11.glColor4f(var4, var5, var6, var0);
   }

   public static void drawQuad(float var0, float var1, float var2, float var3) {
      GL11.glBegin(7);
      GL11.glVertex2f(var0, var3);
      GL11.glVertex2f(var2, var3);
      GL11.glVertex2f(var2, var1);
      GL11.glVertex2f(var0, var1);
      GL11.glEnd();
   }

   public static void applyColor(int var0) {
      float var1 = (float)(var0 >> 24 & 255) / 255.0F;
      float var2 = (float)(var0 >> 16 & 255) / 255.0F;
      float var3 = (float)(var0 >> 8 & 255) / 255.0F;
      float var4 = (float)(var0 & 255) / 255.0F;
      GL11.glColor4f(var2, var3, var4, var1);
   }

   public static void drawFilledRect(float var0, float var1, float var2, float var3, int var4) {
      begin2D();
      applyColor(var4);
      drawQuad(var0, var1, var2, var3);
      end2D();
   }

   public static void drawHorizontalLine(float var0, float var1, float var2, int var3) {
      if (var1 < var0) {
         float var4 = var0;
         var0 = var1;
         var1 = var4;
      }

      drawFilledRect(var0, var2, var1 + 1.0F, var2 + 1.0F, var3);
   }

   public static void drawLine2D(float var0, float var1, float var2, int var3, float var4, int var5) {
      begin2D();
      applyColor(var5);
      GL11.glLineWidth(var4);
      GL11.glBegin(1);
      GL11.glVertex2f(var0, var1);
      GL11.glVertex2f(var2, (float)var3);
      GL11.glEnd();
      end2D();
   }

   public static void begin2D() {
      GL11.glDisable(2929);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glDepthMask(true);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
   }

   public static void end2D() {
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glHint(3154, 4352);
      GL11.glHint(3155, 4352);
   }

   public static void beginOverlay() {
      GL11.glDisable(2929);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDepthMask(true);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
   }

   public static void endOverlay() {
      GL11.glDisable(3042);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glHint(3154, 4352);
      GL11.glHint(3155, 4352);
   }

   public static void drawCircleOutline(float var0, float var1, float var2, int var3, int var4) {
      GL11.glPushMatrix();
      var0 *= 2.0F;
      var1 *= 2.0F;
      float var6 = (float)(var4 >> 24 & 255) / 255.0F;
      float var7 = (float)(var4 >> 16 & 255) / 255.0F;
      float var8 = (float)(var4 >> 8 & 255) / 255.0F;
      float var9 = (float)(var4 & 255) / 255.0F;
      float var10 = (float)(6.2831852 / (double)var3);
      float var11 = (float)Math.cos((double)var10);
      float var12 = (float)Math.sin((double)var10);
      float var19;
      float var13 = var19 = var2 * 2.0F;
      float var14 = 0.0F;
      begin2D();
      GL11.glLineWidth(1.5F);
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glColor4f(var7, var8, var9, var6);
      GL11.glBegin(2);

      for(int var15 = 0; var15 < var3; ++var15) {
         GL11.glVertex2f(var13 + var0, var14 + var1);
         float var16 = var13;
         var13 = var11 * var13 - var12 * var14;
         var14 = var12 * var16 + var11 * var14;
      }

      GL11.glEnd();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      end2D();
      GL11.glPopMatrix();
   }

   public static void drawCircleWithShadow(int var0, int var1, double var2, double var4, int var6, int var7) {
      begin2D();
      drawCircleOutline((float)var0, (float)var1, (float)(var2 - (double)0.5F + var4), 72, var6);
      drawFilledCircle(var0, var1, var2, var7);
      end2D();
   }

   public static void drawRoundedRectNoOp(float var0, float var1, float var2, int var3) {
      float var4 = 0.0F;
      int var5 = var3 + 2;
      float var6 = ((float)Math.PI * 2F);
   }

   public static void drawFilledCircle(int var0, int var1, double var2, int var4) {
      var2 *= (double)2.0F;
      var0 *= 2;
      var1 *= 2;
      float var6 = (float)(var4 >> 24 & 255) / 255.0F;
      float var7 = (float)(var4 >> 16 & 255) / 255.0F;
      float var8 = (float)(var4 >> 8 & 255) / 255.0F;
      float var9 = (float)(var4 & 255) / 255.0F;
      begin2D();
      GL11.glEnable(2881);
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glColor4f(var7, var8, var9, var6);
      GL11.glBegin(6);
      int var10 = 0;
      if (var10 <= 2160) {
         double var11 = Math.sin((double)var10 * Math.PI / (double)360.0F) * var2;
         double var13 = Math.cos((double)var10 * Math.PI / (double)360.0F) * var2;
         GL11.glVertex2d((double)var0 + var11, (double)var1 + var13);
         ++var10;
      }

      GL11.glEnd();
      GL11.glDisable(2881);
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      end2D();
   }

   public static Vec3 getVec3ForEntityPlayer(EntityPlayer var0) {
      float var1 = Minecraft.getMinecraft().timer.renderPartialTicks;
      double var2 = var0.lastTickPosX + (var0.posX - var0.lastTickPosX) * (double)var1;
      double var4 = var0.lastTickPosY + (var0.posY - var0.lastTickPosY) * (double)var1;
      double var6 = var0.lastTickPosZ + (var0.posZ - var0.lastTickPosZ) * (double)var1;
      return new Vec3(var2, var4, var6);
   }

   public static void drawRoundedOutline(double var0, double var2, double var4, double var6, double var8, double var10, double var12, double var14, int var16) {
      float var18 = (float)(var16 >> 24 & 255) / 255.0F;
      float var19 = (float)(var16 >> 16 & 255) / 255.0F;
      float var20 = (float)(var16 >> 8 & 255) / 255.0F;
      float var21 = (float)(var16 & 255) / 255.0F;
      GL11.glPushAttrib(0);
      GL11.glScaled((double)0.5F, (double)0.5F, (double)0.5F);
      var0 *= (double)2.0F;
      var2 *= (double)2.0F;
      var4 *= (double)2.0F;
      var6 *= (double)2.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glColor4f(var19, var20, var21, var18);
      GL11.glEnable(2848);
      GL11.glBegin(9);
      int var22 = 0;
      if (var22 <= 90) {
         GL11.glVertex2d(var0 + var8 + Math.sin((double)var22 * Math.PI / (double)180.0F) * var8 * (double)-1.0F, var2 + var8 + Math.cos((double)var22 * Math.PI / (double)180.0F) * var8 * (double)-1.0F);
         var22 += 3;
      }

      var22 = 90;
      if (var22 <= 180) {
         GL11.glVertex2d(var0 + var12 + Math.sin((double)var22 * Math.PI / (double)180.0F) * var12 * (double)-1.0F, var6 - var12 + Math.cos((double)var22 * Math.PI / (double)180.0F) * var12 * (double)-1.0F);
         var22 += 3;
      }

      var22 = 0;
      if (var22 <= 90) {
         GL11.glVertex2d(var4 - var14 + Math.sin((double)var22 * Math.PI / (double)180.0F) * var14, var6 - var14 + Math.cos((double)var22 * Math.PI / (double)180.0F) * var14);
         var22 += 3;
      }

      var22 = 90;
      if (var22 <= 180) {
         GL11.glVertex2d(var4 - var10 + Math.sin((double)var22 * Math.PI / (double)180.0F) * var10, var2 + var10 + Math.cos((double)var22 * Math.PI / (double)180.0F) * var10);
         var22 += 3;
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glScaled((double)2.0F, (double)2.0F, (double)2.0F);
      GL11.glPopAttrib();
   }

   public static void drawRoundedOutlineUniform(double var0, double var2, double var4, double var6, double var8, int var10) {
      drawRoundedOutline(var0, var2, var4, var6, var8, var8, var8, var8, var10);
   }

   public static void drawRoundedRect(float var0, float var1, float var2, float var3, float var4, int var5, float var6, int var7) {
      if (var5 == 16777215) {
         var5 = Color.WHITE.getRGB();
      }

      if (var7 == 16777215) {
         var7 = Color.WHITE.getBlue();
      }

      if (var4 < 0.0F) {
         var4 = 0.0F;
      }

      if (var4 > var2 / 2.0F) {
         var4 = var2 / 2.0F;
      }

      if (var4 > var3 / 2.0F) {
         var4 = var3 / 2.0F;
      }

      drawRectTessellator(var0 + var4, var1 + var4, var2 - var4 * 2.0F, var3 - var4 * 2.0F, var5);
      drawRectTessellator(var0 + var4, var1, var2 - var4 * 2.0F, var4, var5);
      drawRectTessellator(var0 + var4, var1 + var3 - var4, var2 - var4 * 2.0F, var4, var5);
      drawRectTessellator(var0, var1 + var4, var4, var3 - var4 * 2.0F, var5);
      drawRectTessellator(var0 + var2 - var4, var1 + var4, var4, var3 - var4 * 2.0F, var5);
      GL11.glEnable(3042);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glBlendFunc(770, 771);
      GL11.glLineWidth(1.0F);
      setColor(var5);
      GL11.glBegin(6);
      float var9 = var0 + var4;
      float var10 = var1 + var4;
      GL11.glVertex2d((double)var9, (double)var10);
      int var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);

      for(int var12 = 0; var12 < var11 + 1; ++var12) {
         double var13 = (Math.PI * 2D) * (double)(var12 + 180) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var13) * (double)var4, (double)var10 + Math.cos(var13) * (double)var4);
      }

      GL11.glEnd();
      GL11.glBegin(6);
      var9 = var0 + var2 - var4;
      var10 = var1 + var4;
      GL11.glVertex2d((double)var9, (double)var10);
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);

      for(int var33 = 0; var33 < var11 + 1; ++var33) {
         double var40 = (Math.PI * 2D) * (double)(var33 + 90) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var40) * (double)var4, (double)var10 + Math.cos(var40) * (double)var4);
      }

      GL11.glEnd();
      GL11.glBegin(6);
      var9 = var0 + var4;
      var10 = var1 + var3 - var4;
      GL11.glVertex2d((double)var9, (double)var10);
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);

      for(int var34 = 0; var34 < var11 + 1; ++var34) {
         double var41 = (Math.PI * 2D) * (double)(var34 + 270) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var41) * (double)var4, (double)var10 + Math.cos(var41) * (double)var4);
      }

      GL11.glEnd();
      GL11.glBegin(6);
      var9 = var0 + var2 - var4;
      var10 = var1 + var3 - var4;
      GL11.glVertex2d((double)var9, (double)var10);
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);

      for(int var35 = 0; var35 < var11 + 1; ++var35) {
         double var42 = (Math.PI * 2D) * (double)var35 / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var42) * (double)var4, (double)var10 + Math.cos(var42) * (double)var4);
      }

      GL11.glEnd();
      setColor(var7);
      GL11.glLineWidth(var6);
      GL11.glBegin(3);
      var9 = var0 + var4;
      var10 = var1 + var4;
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);

      for(int var36 = var11; var36 >= 0; --var36) {
         double var43 = (Math.PI * 2D) * (double)(var36 + 180) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var43) * (double)var4, (double)var10 + Math.cos(var43) * (double)var4);
      }

      GL11.glVertex2d((double)(var0 + var4), (double)var1);
      GL11.glVertex2d((double)(var0 + var2 - var4), (double)var1);
      var9 = var0 + var2 - var4;
      var10 = var1 + var4;

      for(int var37 = var11; var37 >= 0; --var37) {
         double var44 = (Math.PI * 2D) * (double)(var37 + 90) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var44) * (double)var4, (double)var10 + Math.cos(var44) * (double)var4);
      }

      GL11.glVertex2d((double)(var0 + var2), (double)(var1 + var4));
      GL11.glVertex2d((double)(var0 + var2), (double)(var1 + var3 - var4));
      var9 = var0 + var2 - var4;
      var10 = var1 + var3 - var4;

      for(int var38 = var11; var38 >= 0; --var38) {
         double var45 = (Math.PI * 2D) * (double)var38 / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var45) * (double)var4, (double)var10 + Math.cos(var45) * (double)var4);
      }

      GL11.glVertex2d((double)(var0 + var2 - var4), (double)(var1 + var3));
      GL11.glVertex2d((double)(var0 + var4), (double)(var1 + var3));
      var9 = var0 + var4;
      var10 = var1 + var3 - var4;

      for(int var39 = var11; var39 >= 0; --var39) {
         double var46 = (Math.PI * 2D) * (double)(var39 + 270) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var46) * (double)var4, (double)var10 + Math.cos(var46) * (double)var4);
      }

      GL11.glVertex2d((double)var0, (double)(var1 + var3 - var4));
      GL11.glVertex2d((double)var0, (double)(var1 + var4));
      GL11.glEnd();
      GL11.glDisable(3042);
      GL11.glEnable(2884);
      GL11.glEnable(3553);
      GL11.glDisable(2848);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableTexture2D();
   }

   public static void drawRectTessellator(float var0, float var1, float var2, float var3, int var4) {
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

      float var6 = (float)(var4 >> 24 & 255) / 255.0F;
      float var7 = (float)(var4 >> 16 & 255) / 255.0F;
      float var8 = (float)(var4 >> 8 & 255) / 255.0F;
      float var9 = (float)(var4 & 255) / 255.0F;
      WorldRenderer var10 = Tessellator.getInstance().getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var7, var8, var9, var6);
      var10.begin(7, DefaultVertexFormats.POSITION);
      var10.pos((double)var0, (double)var3, (double)0.0F).w();
      var10.pos((double)var2, (double)var3, (double)0.0F).w();
      var10.pos((double)var2, (double)var1, (double)0.0F).w();
      var10.pos((double)var0, (double)var1, (double)0.0F).w();
      Tessellator.getInstance().draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void setColor(int var0) {
      float var1 = (float)(var0 >> 24 & 255) / 255.0F;
      float var2 = (float)(var0 >> 16 & 255) / 255.0F;
      float var3 = (float)(var0 >> 8 & 255) / 255.0F;
      float var4 = (float)(var0 & 255) / 255.0F;
      GL11.glColor4f(var2, var3, var4, var1);
   }

   public static double lerp(double var0, double var2, double var4) {
      return var2 + (var0 - var2) * var4;
   }

   public static void processEntity(Entity var0) {
      double var1 = lerp(var0.posX, var0.lastTickPosX, (double)MinecraftHolder.mc.timer.renderPartialTicks);
      double var3 = lerp(var0.posY, var0.lastTickPosY, (double)MinecraftHolder.mc.timer.renderPartialTicks);
      double var5 = lerp(var0.posZ, var0.lastTickPosZ, (double)MinecraftHolder.mc.timer.renderPartialTicks);
      drawFilledBox(var0.getEntityBoundingBox().p((double)0.1F, (double)0.1F, (double)0.1F).offset(var1 - var0.posX, var3 - var0.posY, var5 - var0.posZ));
   }

   public static void drawColoredBoundingBox(AxisAlignedBB var0, int var1, int var2, int var3, int var4) {
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var5.draw();
   }
}
