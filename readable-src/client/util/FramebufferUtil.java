package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;

public final class FramebufferUtil {
   public FramebufferUtil() {
   }

   public static boolean isFramebuffer(Framebuffer var0) {
      Minecraft var1 = Minecraft.getMinecraft();
      return var0 == null || var0.framebufferWidth != var1.displayWidth || var0.framebufferHeight != var1.displayHeight;
   }

   public static Framebuffer getFramebufferForFramebuffer(Framebuffer var0) {
      return computeFramebuffer(var0, false);
   }

   public static Framebuffer computeFramebuffer(Framebuffer var0, boolean var1) {
      if (isFramebuffer(var0)) {
         if (var0 != null) {
            var0.deleteFramebuffer();
         }

         return new Framebuffer(Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight, var1);
      } else {
         return var0;
      }
   }
}
