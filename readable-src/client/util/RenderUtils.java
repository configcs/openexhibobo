package client.util;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class RenderUtils {
   public static Minecraft mc = Minecraft.getMinecraft();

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

   public static void drawRect(float var0, float var1, float var2, float var3, int var4) {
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

   public static void drawBorderedRect(double var0, double var2, double var4, double var6, float var8, int var9, int var10) {
      drawRect((float)var0, (float)var2, (float)var4, (float)var6, var10);
      float var11 = (float)(var9 >> 24 & 255) / 255.0F;
      float var12 = (float)(var9 >> 16 & 255) / 255.0F;
      float var13 = (float)(var9 >> 8 & 255) / 255.0F;
      float var14 = (float)(var9 & 255) / 255.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glPushMatrix();
      GL11.glColor4f(var12, var13, var14, var11);
      GL11.glLineWidth(var8);
      GL11.glBegin(1);
      GL11.glVertex2d(var0, var2);
      GL11.glVertex2d(var0, var6);
      GL11.glVertex2d(var4, var6);
      GL11.glVertex2d(var4, var2);
      GL11.glVertex2d(var0, var2);
      GL11.glVertex2d(var4, var2);
      GL11.glVertex2d(var0, var6);
      GL11.glVertex2d(var4, var6);
      GL11.glEnd();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GL11.glPopMatrix();
      GL11.glColor4f(255.0F, 1.0F, 1.0F, 255.0F);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
   }

   public static void setColor(int var0) {
      float var1 = (float)(var0 >> 24 & 255) / 255.0F;
      float var2 = (float)(var0 >> 16 & 255) / 255.0F;
      float var3 = (float)(var0 >> 8 & 255) / 255.0F;
      float var4 = (float)(var0 & 255) / 255.0F;
      GL11.glColor4f(var2, var3, var4, var1);
   }

   public static void setColorNormalized(double var0, double var2, double var4, double var6) {
      GL11.glColor4d(var0, var2, var4, var6);
   }

   public static void processColor(Color var0) {
      if (var0 == null) {
         var0 = Color.white;
      }

      setColorNormalized((double)((float)var0.getRed() / 255.0F), (double)((float)var0.getGreen() / 255.0F), (double)((float)var0.getBlue() / 255.0F), (double)((float)var0.getAlpha() / 255.0F));
   }
}
