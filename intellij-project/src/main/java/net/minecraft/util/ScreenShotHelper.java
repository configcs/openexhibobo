package net.minecraft.util;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.IntBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.src.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class ScreenShotHelper {
   public static final Logger logger = LogManager.getLogger();
   public static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
   public static IntBuffer pixelBuffer;
   public static int[] pixelValues;

   public static IChatComponent saveScreenshot(File var0, int var1, int var2, Framebuffer var3) {
      return saveScreenshot(var0, (String)null, var1, var2, var3);
   }

   public static IChatComponent saveScreenshot(File var0, String var1, int var2, int var3, Framebuffer var4) {
      try {
         File var6 = new File(var0, "screenshots");
         var6.mkdir();
         Minecraft var7 = Minecraft.getMinecraft();
         int var8 = Config.getGameSettings().guiScale;
         ScaledResolution var9 = new ScaledResolution(var7);
         int var10 = var9.getScaleFactor();
         int var11 = Config.getScreenshotSize();
         boolean var12 = OpenGlHelper.isFramebufferEnabled() && var11 > 1;
         if (var12) {
            Config.getGameSettings().guiScale = var10 * var11;
            X(var2 * var11, var3 * var11);
            GlStateManager.pushMatrix();
            GlStateManager.clear(16640);
            var7.getFramebuffer().bindFramebuffer(true);
            var7.entityRenderer.updateCameraAndRender(Config.partialTicks, System.nanoTime());
         }

         if (OpenGlHelper.isFramebufferEnabled()) {
            var2 = var4.framebufferTextureWidth;
            var3 = var4.framebufferTextureHeight;
         }

         int var13 = var2 * var3;
         if (pixelBuffer == null || pixelBuffer.capacity() < var13) {
            pixelBuffer = BufferUtils.createIntBuffer(var13);
            pixelValues = new int[var13];
         }

         GL11.glPixelStorei(3333, 1);
         GL11.glPixelStorei(3317, 1);
         pixelBuffer.clear();
         if (OpenGlHelper.isFramebufferEnabled()) {
            GlStateManager.bindTexture(var4.framebufferTexture);
            GL11.glGetTexImage(3553, 0, 32993, 33639, pixelBuffer);
         } else {
            GL11.glReadPixels(0, 0, var2, var3, 32993, 33639, pixelBuffer);
         }

         pixelBuffer.get(pixelValues);
         TextureUtil.processPixelValues(pixelValues, var2, var3);
         Object var14 = null;
         BufferedImage var19;
         if (OpenGlHelper.isFramebufferEnabled()) {
            var19 = new BufferedImage(var4.framebufferWidth, var4.framebufferHeight, 1);
            int var15 = var4.framebufferTextureHeight - var4.framebufferHeight;

            for(int var16 = var15; var16 < var4.framebufferTextureHeight; ++var16) {
               for(int var17 = 0; var17 < var4.framebufferWidth; ++var17) {
                  var19.setRGB(var17, var16 - var15, pixelValues[var16 * var4.framebufferTextureWidth + var17]);
               }
            }
         } else {
            var19 = new BufferedImage(var2, var3, 1);
            var19.setRGB(0, 0, var2, var3, pixelValues, 0, var2);
         }

         if (var12) {
            var7.getFramebuffer().unbindFramebuffer();
            GlStateManager.popMatrix();
            Config.getGameSettings().guiScale = var8;
            X(var2, var3);
         }

         File var20;
         if (var1 == null) {
            var20 = getTimestampedPNGFileForDirectory(var6);
         } else {
            var20 = new File(var6, var1);
         }

         var20 = var20.getCanonicalFile();
         ImageIO.write(var19, "png", var20);
         ChatComponentText var22 = new ChatComponentText(var20.getName());
         var22.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent$Action.OPEN_FILE, var20.getAbsolutePath()));
         var22.getChatStyle().setUnderlined(true);
         return new ChatComponentTranslation("screenshot.success", new Object[]{var22});
      } catch (Exception var18) {
         logger.warn("Couldn't save screenshot", var18);
         return new ChatComponentTranslation("screenshot.failure", new Object[]{var18.getMessage()});
      }
   }

   public static File getTimestampedPNGFileForDirectory(File var0) {
      String var1 = dateFormat.format(new Date()).toString();
      int var2 = 1;

      while(true) {
         File var3 = new File(var0, var1 + (var2 == 1 ? "" : "_" + var2) + ".png");
         if (!var3.exists()) {
            return var3;
         }

         ++var2;
      }
   }

   public static void X(int var0, int var1) {
      Minecraft var2 = Minecraft.getMinecraft();
      var2.displayWidth = Math.max(1, var0);
      var2.displayHeight = Math.max(1, var1);
      if (var2.currentScreen != null) {
         ScaledResolution var3 = new ScaledResolution(var2);
         var2.currentScreen.onResize(var2, var3.getScaledWidth(), var3.getScaledHeight());
      }

      y();
   }

   public static void y() {
      Minecraft var0 = Minecraft.getMinecraft();
      var0.getFramebuffer().createBindFramebuffer(var0.displayWidth, var0.displayHeight);
      if (var0.entityRenderer != null) {
         var0.entityRenderer.updateShaderGroupSize(var0.displayWidth, var0.displayHeight);
      }

   }
}
