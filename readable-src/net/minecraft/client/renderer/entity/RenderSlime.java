package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerSlimeGel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.util.ResourceLocation;

public class RenderSlime extends RenderLiving {
   public static final ResourceLocation slimeTextures;

   public RenderSlime(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
      this.addLayer(new LayerSlimeGel(this));
   }

   public void doRender(EntitySlime var1, double var2, double var4, double var6, float var8, float var9) {
      this.shadowSize = 0.25F * (float)var1.getSlimeSize();
      super.doRender((EntityLiving)var1, var2, var4, var6, var8, var9);
   }

   public void preRenderCallback(EntitySlime var1, float var2) {
      float var3 = (float)var1.getSlimeSize();
      float var4 = (var1.prevSquishFactor + (var1.squishFactor - var1.prevSquishFactor) * var2) / (var3 * 0.5F + 1.0F);
      float var5 = 1.0F / (var4 + 1.0F);
      GlStateManager.scale(var5 * var3, 1.0F / var5 * var3, var5 * var3);
   }

   public ResourceLocation getEntityTexture(EntitySlime var1) {
      return slimeTextures;
   }

   public void doRender(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntitySlime)var1, var2, var4, var6, var8, var9);
   }

   public void preRenderCallback(EntityLivingBase var1, float var2) {
      this.preRenderCallback((EntitySlime)var1, var2);
   }

   public void doRender(EntityLivingBase var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntitySlime)var1, var2, var4, var6, var8, var9);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntitySlime)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntitySlime)var1, var2, var4, var6, var8, var9);
   }

   static {
      String var0 = "textures/entity/slime/slime.png";
      slimeTextures = new ResourceLocation(var0);
   }
}
