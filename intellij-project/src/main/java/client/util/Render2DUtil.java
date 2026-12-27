package client.util;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class Render2DUtil {
   public static Minecraft mc = Minecraft.getMinecraft();

   public static void begin2D() {
      GL11.glEnable(3042);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glBlendFunc(770, 771);
      GL11.glLineWidth(1.0F);
   }

   public static void end2D() {
      GL11.glDisable(3042);
      GL11.glEnable(2884);
      GL11.glEnable(3553);
      GL11.glDisable(2848);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableTexture2D();
   }

   public static void setColor(int var0) {
      float var1 = (float)(var0 >> 24 & 255) / 255.0F;
      float var2 = (float)(var0 >> 16 & 255) / 255.0F;
      float var3 = (float)(var0 >> 8 & 255) / 255.0F;
      float var4 = (float)(var0 & 255) / 255.0F;
      GL11.glColor4f(var2, var3, var4, var1);
   }

   public static void drawRect(float var0, float var1, float var2, float var3, int var4) {
      begin2D();
      setColor(var4);
      GL11.glBegin(7);
      GL11.glVertex2d((double)var0, (double)var1);
      GL11.glVertex2d((double)(var0 + var2), (double)var1);
      GL11.glVertex2d((double)(var0 + var2), (double)(var1 + var3));
      GL11.glVertex2d((double)var0, (double)(var1 + var3));
      GL11.glEnd();
      end2D();
   }

   public static void drawRoundedRect(float var0, float var1, float var2, float var3, float var4, int var5, float var6, int var7) {
      if (var5 == 16777215) {
         var5 = ColorUtil.getIntForColor(Color.WHITE);
      }

      if (var7 == 16777215) {
         var7 = ColorUtil.getIntForColor(Color.WHITE);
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

      drawRect(var0 + var4, var1 + var4, var2 - var4 * 2.0F, var3 - var4 * 2.0F, var5);
      drawRect(var0 + var4, var1, var2 - var4 * 2.0F, var4, var5);
      drawRect(var0 + var4, var1 + var3 - var4, var2 - var4 * 2.0F, var4, var5);
      drawRect(var0, var1 + var4, var4, var3 - var4 * 2.0F, var5);
      drawRect(var0 + var2 - var4, var1 + var4, var4, var3 - var4 * 2.0F, var5);
      begin2D();
      RenderUtils.setColor(var5);
      GL11.glBegin(6);
      float var9 = var0 + var4;
      float var10 = var1 + var4;
      GL11.glVertex2d((double)var9, (double)var10);
      int var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);
      int var12 = 0;
      if (var12 < var11 + 1) {
         double var13 = (Math.PI * 2D) * (double)(var12 + 180) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var13) * (double)var4, (double)var10 + Math.cos(var13) * (double)var4);
         ++var12;
      }

      GL11.glEnd();
      GL11.glBegin(6);
      var9 = var0 + var2 - var4;
      var10 = var1 + var4;
      GL11.glVertex2d((double)var9, (double)var10);
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);
      var12 = 0;
      if (var12 < var11 + 1) {
         double var44 = (Math.PI * 2D) * (double)(var12 + 90) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var44) * (double)var4, (double)var10 + Math.cos(var44) * (double)var4);
         ++var12;
      }

      GL11.glEnd();
      GL11.glBegin(6);
      var9 = var0 + var4;
      var10 = var1 + var3 - var4;
      GL11.glVertex2d((double)var9, (double)var10);
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);
      var12 = 0;
      if (var12 < var11 + 1) {
         double var45 = (Math.PI * 2D) * (double)(var12 + 270) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var45) * (double)var4, (double)var10 + Math.cos(var45) * (double)var4);
         ++var12;
      }

      GL11.glEnd();
      GL11.glBegin(6);
      var9 = var0 + var2 - var4;
      var10 = var1 + var3 - var4;
      GL11.glVertex2d((double)var9, (double)var10);
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);
      var12 = 0;
      if (var12 < var11 + 1) {
         double var46 = (Math.PI * 2D) * (double)var12 / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var46) * (double)var4, (double)var10 + Math.cos(var46) * (double)var4);
         ++var12;
      }

      GL11.glEnd();
      RenderUtils.setColor(var7);
      GL11.glLineWidth(var6);
      GL11.glBegin(3);
      var9 = var0 + var4;
      var10 = var1 + var4;
      var11 = (int)Math.min(Math.max(var4, 10.0F), 90.0F);
      if (var11 >= 0) {
         double var47 = (Math.PI * 2D) * (double)(var11 + 180) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var47) * (double)var4, (double)var10 + Math.cos(var47) * (double)var4);
         var12 = var11 - 1;
      }

      GL11.glVertex2d((double)(var0 + var4), (double)var1);
      GL11.glVertex2d((double)(var0 + var2 - var4), (double)var1);
      var9 = var0 + var2 - var4;
      var10 = var1 + var4;
      if (var11 >= 0) {
         double var48 = (Math.PI * 2D) * (double)(var11 + 90) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var48) * (double)var4, (double)var10 + Math.cos(var48) * (double)var4);
         var12 = var11 - 1;
      }

      GL11.glVertex2d((double)(var0 + var2), (double)(var1 + var4));
      GL11.glVertex2d((double)(var0 + var2), (double)(var1 + var3 - var4));
      var9 = var0 + var2 - var4;
      var10 = var1 + var3 - var4;
      if (var11 >= 0) {
         double var49 = (Math.PI * 2D) * (double)var11 / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var49) * (double)var4, (double)var10 + Math.cos(var49) * (double)var4);
         var12 = var11 - 1;
      }

      GL11.glVertex2d((double)(var0 + var2 - var4), (double)(var1 + var3));
      GL11.glVertex2d((double)(var0 + var4), (double)(var1 + var3));
      var9 = var0 + var4;
      var10 = var1 + var3 - var4;
      if (var11 >= 0) {
         double var50 = (Math.PI * 2D) * (double)(var11 + 270) / (double)(var11 * 4);
         GL11.glVertex2d((double)var9 + Math.sin(var50) * (double)var4, (double)var10 + Math.cos(var50) * (double)var4);
         var12 = var11 - 1;
      }

      GL11.glVertex2d((double)var0, (double)(var1 + var3 - var4));
      GL11.glVertex2d((double)var0, (double)(var1 + var4));
      GL11.glEnd();
      end2D();
   }
}
