package client.util;

import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.src.Config;
import org.lwjgl.BufferUtils;

public final class BlurShader {
   public static final Minecraft mc = Minecraft.getMinecraft();
   public static Framebuffer framebuffer = new Framebuffer(1, 1, false);

   public BlurShader() {
   }

   public static void beginStencil() {
      if (!Config.isFastRender()) {
         StencilBufferUtil.beginStencil();
      }
   }

   public static void renderBlur(float var0, float var1) {
      if (!Config.isFastRender()) {
         StencilBufferUtil.useStencilLayer(1);
         framebuffer = FramebufferUtil.getFramebufferForFramebuffer(framebuffer);
         framebuffer.framebufferClear();
         framebuffer.bindFramebuffer(false);
         client.util.render.BlurShader.shaderProgram_5.use();
         configureShader(var1, 0.0F, var0);
         ScreenTextureRenderer.bindTexture(mc.getFramebuffer().framebufferTexture);
         ScreenTextureRenderer.renderFullscreenQuad();
         framebuffer.unbindFramebuffer();
         client.util.render.BlurShader.shaderProgram_5.unbind();
         mc.getFramebuffer().bindFramebuffer(false);
         client.util.render.BlurShader.shaderProgram_5.use();
         configureShader(0.0F, var1, var0);
         ScreenTextureRenderer.bindTexture(framebuffer.framebufferTexture);
         ScreenTextureRenderer.renderFullscreenQuad();
         client.util.render.BlurShader.shaderProgram_5.unbind();
         StencilBufferUtil.endStencil();
         ScreenTextureRenderer.resetColor();
         GlStateManager.bindTexture(0);
      }
   }

   public static void configureShader(float var0, float var1, float var2) {
      client.util.render.BlurShader.shaderProgram_5.setUniform("textureIn", new int[]{0});
      client.util.render.BlurShader.shaderProgram_5.setUniform("texelSize", new float[]{1.0F / (float)mc.displayWidth, 1.0F / (float)mc.displayHeight});
      client.util.render.BlurShader.shaderProgram_5.setUniform("direction", new float[]{var0, var1});
      client.util.render.BlurShader.shaderProgram_5.setUniform("radius", new float[]{var2});
      FloatBuffer var4 = BufferUtils.createFloatBuffer(256);

      for(int var5 = 0; (float)var5 <= var2; ++var5) {
         var4.put(MathUtil.gaussian((float)var5, var2 / 2.0F));
      }

      var4.rewind();
      OpenGlHelper.glUniform1(client.util.render.BlurShader.shaderProgram_5.getUniformLocation("weights"), var4);
   }
}
