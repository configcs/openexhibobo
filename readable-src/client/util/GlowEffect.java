package client.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;

public final class GlowEffect {
   public static final Minecraft mc = Minecraft.getMinecraft();
   public static Framebuffer framebuffer = new Framebuffer(1, 1, true);
   public static int blurLevels;
   public static final List framebuffers = new ArrayList();

   public GlowEffect() {
   }

   public static void createFramebuffers(int var0) {
      for(Framebuffer var3 : client.util.DecompilerRuntime.<Framebuffer>asIterable(framebuffers)) {
         var3.deleteFramebuffer();
      }

      framebuffers.clear();
      framebuffers.add(framebuffer = FramebufferUtil.computeFramebuffer((Framebuffer)null, true));

      for(int var4 = 1; var4 <= var0; ++var4) {
         Framebuffer var5 = new Framebuffer((int)((double)mc.displayWidth / Math.pow((double)2.0F, (double)var4)), (int)((double)mc.displayHeight / Math.pow((double)2.0F, (double)var4)), true);
         var5.setFramebufferFilter(9729);
         GlStateManager.bindTexture(var5.framebufferTexture);
         GL11.glTexParameteri(3553, 10242, 33648);
         GL11.glTexParameteri(3553, 10243, 33648);
         GlStateManager.bindTexture(0);
         framebuffers.add(var5);
      }

   }

   public static void renderGlow(int var0, int var1, int var2) {
      if (!Config.isFastRender()) {
         var1 = Math.max(1, var1);
         if (blurLevels != var1 || framebuffer.framebufferWidth != mc.displayWidth || framebuffer.framebufferHeight != mc.displayHeight) {
            createFramebuffers(var1);
            blurLevels = var1;
         }

         ScreenTextureRenderer.enableAlphaTest(0.0F);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(1, 1);
         GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         renderBlurPass((Framebuffer)framebuffers.get(1), var0, client.util.render.BlurShader.shaderProgram_3, (float)var2);

         for(int var4 = 1; var4 < var1; ++var4) {
            renderBlurPass((Framebuffer)framebuffers.get(var4 + 1), ((Framebuffer)framebuffers.get(var4)).framebufferTexture, client.util.render.BlurShader.shaderProgram_3, (float)var2);
         }

         for(int var6 = var1; var6 > 1; --var6) {
            renderBlurPass((Framebuffer)framebuffers.get(var6 - 1), ((Framebuffer)framebuffers.get(var6)).framebufferTexture, client.util.render.BlurShader.shaderProgram_4, (float)var2);
         }

         Framebuffer var7 = (Framebuffer)framebuffers.get(0);
         var7.framebufferClear();
         var7.bindFramebuffer(false);
         client.util.render.BlurShader.shaderProgram_4.use();
         client.util.render.BlurShader.shaderProgram_4.setUniform("offset", new float[]{(float)var2, (float)var2});
         client.util.render.BlurShader.shaderProgram_4.setUniform("inTexture", new int[]{0});
         client.util.render.BlurShader.shaderProgram_4.setUniform("check", new int[]{1});
         client.util.render.BlurShader.shaderProgram_4.setUniform("textureToCheck", new int[]{16});
         client.util.render.BlurShader.shaderProgram_4.setUniform("halfpixel", new float[]{1.0F / (float)var7.framebufferWidth, 1.0F / (float)var7.framebufferHeight});
         client.util.render.BlurShader.shaderProgram_4.setUniform("iResolution", new float[]{(float)var7.framebufferWidth, (float)var7.framebufferHeight});
         GlStateManager.setActiveTexture(34000);
         ScreenTextureRenderer.bindTexture(var0);
         GlStateManager.setActiveTexture(33984);
         ScreenTextureRenderer.bindTexture(((Framebuffer)framebuffers.get(1)).framebufferTexture);
         ScreenTextureRenderer.renderFullscreenQuad();
         client.util.render.BlurShader.shaderProgram_4.unbind();
         GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
         mc.getFramebuffer().bindFramebuffer(false);
         ScreenTextureRenderer.bindTexture(((Framebuffer)framebuffers.get(0)).framebufferTexture);
         ScreenTextureRenderer.enableAlphaTest(0.0F);
         ScreenTextureRenderer.enableBlend();
         ScreenTextureRenderer.renderFullscreenQuad();
         GlStateManager.bindTexture(0);
         ScreenTextureRenderer.enableAlphaTest(0.0F);
         ScreenTextureRenderer.enableBlend();
      }
   }

   public static void renderBlurPass(Framebuffer var0, int var1, ShaderProgram var2, float var3) {
      var0.framebufferClear();
      var0.bindFramebuffer(false);
      var2.use();
      ScreenTextureRenderer.bindTexture(var1);
      var2.setUniform("offset", new float[]{var3, var3});
      var2.setUniform("inTexture", new int[]{0});
      var2.setUniform("check", new int[]{0});
      var2.setUniform("halfpixel", new float[]{1.0F / (float)var0.framebufferWidth, 1.0F / (float)var0.framebufferHeight});
      var2.setUniform("iResolution", new float[]{(float)var0.framebufferWidth, (float)var0.framebufferHeight});
      ScreenTextureRenderer.renderFullscreenQuad();
      var2.unbind();
   }
}
