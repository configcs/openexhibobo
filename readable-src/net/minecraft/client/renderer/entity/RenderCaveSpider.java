package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;

public class RenderCaveSpider extends RenderSpider {
   public static final ResourceLocation caveSpiderTextures;

   public RenderCaveSpider(RenderManager var1) {
      super(var1);
      this.shadowSize *= 0.7F;
   }

   public void preRenderCallback(EntityCaveSpider var1, float var2) {
      GlStateManager.scale(0.7F, 0.7F, 0.7F);
   }

   public ResourceLocation getEntityTexture(EntityCaveSpider var1) {
      return caveSpiderTextures;
   }

   public ResourceLocation getEntityTexture(EntitySpider var1) {
      return this.getEntityTexture((EntityCaveSpider)var1);
   }

   public void preRenderCallback(EntityLivingBase var1, float var2) {
      this.preRenderCallback((EntityCaveSpider)var1, var2);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityCaveSpider)var1);
   }

   static {
      String var0 = "textures/entity/spider/cave_spider.png";
      caveSpiderTextures = new ResourceLocation(var0);
   }
}
