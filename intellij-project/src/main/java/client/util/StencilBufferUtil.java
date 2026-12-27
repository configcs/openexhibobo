package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;

public final class StencilBufferUtil {
   public static final Minecraft mc = Minecraft.getMinecraft();

   public StencilBufferUtil() {
   }

   public static void processFramebuffer(Framebuffer var0) {
      if (var0 != null && var0.depthBuffer > -1) {
         processFramebuffer_2(var0);
         var0.depthBuffer = -1;
      }

   }

   public static void processFramebuffer_2(Framebuffer var0) {
      EXTFramebufferObject.glDeleteRenderbuffersEXT(var0.depthBuffer);
      int var2 = EXTFramebufferObject.glGenRenderbuffersEXT();
      EXTFramebufferObject.glBindRenderbufferEXT(36161, var2);
      EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, mc.displayWidth, mc.displayHeight);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, var2);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, var2);
   }

   public static void beginStencil() {
      mc.getFramebuffer().bindFramebuffer(false);
      processFramebuffer(mc.getFramebuffer());
      GL11.glClear(1024);
      GL11.glEnable(2960);
      GL11.glStencilFunc(519, 1, 1);
      GL11.glStencilOp(7681, 7681, 7681);
      GL11.glColorMask(false, false, false, false);
   }

   public static void useStencilLayer(int var0) {
      GL11.glColorMask(true, true, true, true);
      GL11.glStencilFunc(514, var0, 1);
      GL11.glStencilOp(7680, 7680, 7680);
   }

   public static void endStencil() {
      GL11.glDisable(2960);
   }
}
