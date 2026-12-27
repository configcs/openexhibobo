package net.minecraft.client.renderer.entity.layers;

import client.minecraft.Shaders;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderSpider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class LayerSpiderEyes implements LayerRenderer {
   public static final ResourceLocation SPIDER_EYES;
   public final RenderSpider spiderRenderer;

   public LayerSpiderEyes(RenderSpider var1) {
      this.spiderRenderer = var1;
   }

   public void doRenderLayer(EntitySpider var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.spiderRenderer.bindTexture(SPIDER_EYES);
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.blendFunc(1, 1);
      if (var1.isInvisible()) {
         GlStateManager.depthMask(false);
      } else {
         GlStateManager.depthMask(true);
      }

      int var10 = 61680;
      int var11 = var10 % 65536;
      int var12 = var10 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var11 / 1.0F, (float)var12 / 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      if (Config.isShaders()) {
         Shaders.beginSpiderEyes();
      }

      Config.getRenderGlobal().n4 = true;
      this.spiderRenderer.getMainModel().render(var1, var2, var3, var5, var6, var7, var8);
      Config.getRenderGlobal().n4 = false;
      if (Config.isShaders()) {
         Shaders.endSpiderEyes();
      }

      var10 = var1.getBrightnessForRender(var4);
      var11 = var10 % 65536;
      var12 = var10 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var11 / 1.0F, (float)var12 / 1.0F);
      this.spiderRenderer.setLightmap(var1, var4);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
   }

   public boolean shouldCombineTextures() {
      return false;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.doRenderLayer((EntitySpider)var1, var2, var3, var4, var5, var6, var7, var8);
   }

   static {
      String var8 = "textures/entity/spider_eyes.png";
      SPIDER_EYES = new ResourceLocation(var8);
   }
}
