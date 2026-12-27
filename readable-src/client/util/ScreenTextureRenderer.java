package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public final class ScreenTextureRenderer {
   public ScreenTextureRenderer() {
   }

   public static void renderFullscreenQuad() {
      Minecraft var1 = Minecraft.getMinecraft();
      ScaledResolution var2 = new ScaledResolution(var1);
      float var3 = (float)var2.getScaledWidth_double();
      float var4 = (float)var2.getScaledHeight_double();
      GL11.glBegin(7);
      GL11.glTexCoord2f(0.0F, 1.0F);
      GL11.glVertex2f(0.0F, 0.0F);
      GL11.glTexCoord2f(0.0F, 0.0F);
      GL11.glVertex2f(0.0F, var4);
      GL11.glTexCoord2f(1.0F, 0.0F);
      GL11.glVertex2f(var3, var4);
      GL11.glTexCoord2f(1.0F, 1.0F);
      GL11.glVertex2f(var3, 0.0F);
      GL11.glEnd();
   }

   public static void bindTexture(int var0) {
      GlStateManager.bindTexture(var0);
   }

   public static void enableAlphaTest(float var0) {
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, var0 * 0.01F);
   }

   public static void enableBlend() {
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   public static void resetColor() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
