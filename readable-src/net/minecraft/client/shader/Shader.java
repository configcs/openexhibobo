package net.minecraft.client.shader;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonException;
import org.lwjgl.util.vector.Matrix4f;

public class Shader {
   public final ShaderManager manager;
   public final Framebuffer i;
   public final Framebuffer b;
   public final List listAuxFramebuffers = Lists.newArrayList();
   public final List listAuxNames = Lists.newArrayList();
   public final List listAuxWidths = Lists.newArrayList();
   public final List listAuxHeights = Lists.newArrayList();
   public Matrix4f projectionMatrix;

   public Shader(IResourceManager var1, String var2, Framebuffer var3, Framebuffer var4) throws JsonException, IOException {
      this.manager = new ShaderManager(var1, var2);
      this.i = var3;
      this.b = var4;
   }

   public void deleteShader() {
      this.manager.deleteShader();
   }

   public void addAuxFramebuffer(String var1, Object var2, int var3, int var4) {
      this.listAuxNames.add(this.listAuxNames.size(), var1);
      this.listAuxFramebuffers.add(this.listAuxFramebuffers.size(), var2);
      this.listAuxWidths.add(this.listAuxWidths.size(), var3);
      this.listAuxHeights.add(this.listAuxHeights.size(), var4);
   }

   public void preLoadShader() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableBlend();
      GlStateManager.disableDepth();
      GlStateManager.disableAlpha();
      GlStateManager.disableFog();
      GlStateManager.disableLighting();
      GlStateManager.disableColorMaterial();
      GlStateManager.enableTexture2D();
      GlStateManager.bindTexture(0);
   }

   public void setProjectionMatrix(Matrix4f var1) {
      this.projectionMatrix = var1;
   }

   public void loadShader(float var1) {
      this.preLoadShader();
      this.i.unbindFramebuffer();
      float var3 = (float)this.b.framebufferTextureWidth;
      float var4 = (float)this.b.framebufferTextureHeight;
      GlStateManager.viewport(0, 0, (int)var3, (int)var4);
      this.manager.addSamplerTexture("DiffuseSampler", this.i);

      for(int var5 = 0; var5 < this.listAuxFramebuffers.size(); ++var5) {
         this.manager.addSamplerTexture((String)this.listAuxNames.get(var5), this.listAuxFramebuffers.get(var5));
         this.manager.getShaderUniformOrDefault("AuxSize" + var5).set((float)(Integer)this.listAuxWidths.get(var5), (float)(Integer)this.listAuxHeights.get(var5));
      }

      this.manager.getShaderUniformOrDefault("ProjMat").set(this.projectionMatrix);
      this.manager.getShaderUniformOrDefault("InSize").set((float)this.i.framebufferTextureWidth, (float)this.i.framebufferTextureHeight);
      this.manager.getShaderUniformOrDefault("OutSize").set(var3, var4);
      this.manager.getShaderUniformOrDefault("Time").set(var1);
      Minecraft var10 = Minecraft.getMinecraft();
      this.manager.getShaderUniformOrDefault("ScreenSize").set((float)var10.displayWidth, (float)var10.displayHeight);
      this.manager.useShader();
      this.b.framebufferClear();
      this.b.bindFramebuffer(false);
      GlStateManager.depthMask(false);
      GlStateManager.colorMask(true, true, true, true);
      Tessellator var6 = Tessellator.getInstance();
      WorldRenderer var7 = var6.getWorldRenderer();
      var7.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var7.pos((double)0.0F, (double)var4, (double)500.0F).color(255, 255, 255, 255).w();
      var7.pos((double)var3, (double)var4, (double)500.0F).color(255, 255, 255, 255).w();
      var7.pos((double)var3, (double)0.0F, (double)500.0F).color(255, 255, 255, 255).w();
      var7.pos((double)0.0F, (double)0.0F, (double)500.0F).color(255, 255, 255, 255).w();
      var6.draw();
      GlStateManager.depthMask(true);
      GlStateManager.colorMask(true, true, true, true);
      this.manager.endShader();
      this.b.unbindFramebuffer();
      this.i.unbindFramebufferTexture();

      for(Object var9 : this.listAuxFramebuffers) {
         if (var9 instanceof Framebuffer) {
            ((Framebuffer)var9).unbindFramebufferTexture();
         }
      }

   }

   public ShaderManager getShaderManager() {
      return this.manager;
   }
}
