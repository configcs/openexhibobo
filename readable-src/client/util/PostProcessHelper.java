package client.util;

import client.util.render.BlurRenderer;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.src.Config;

public final class PostProcessHelper {
   public static Framebuffer framebuffer = new Framebuffer(1, 1, false);

   public PostProcessHelper() {
   }

   public static boolean isPostProcessEnabled() {
      return !Config.isFastRender();
   }

   public static boolean isMacOS() {
      String var0 = System.getProperty("os.name");
      return var0 != null && var0.startsWith("Mac OS");
   }

   public static void withBlur(Runnable var0, float var1, float var2) {
      if (isPostProcessEnabled()) {
         BlurShader.beginStencil();
         var0.run();
         BlurShader.renderBlur(var1, var2);
      }
   }

   public static void withGlow(Runnable var0, int var1, int var2) {
      if (isPostProcessEnabled() && !isMacOS()) {
         framebuffer = FramebufferUtil.getFramebufferForFramebuffer(framebuffer);
         framebuffer.framebufferClear();
         framebuffer.bindFramebuffer(false);
         var0.run();
         framebuffer.unbindFramebuffer();
         GlowEffect.renderGlow(framebuffer.framebufferTexture, var1, var2);
      }
   }

   public static void renderBlur(int var0, int var1, int var2) {
      if (isPostProcessEnabled()) {
         BlurRenderer.applyBlur(var0, var1, var2);
      }
   }

   public static void renderGlow(int var0, int var1, int var2) {
      if (isPostProcessEnabled()) {
         GlowEffect.renderGlow(var0, var1, var2);
      }
   }
}
