package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.entity.layers.LayerSpiderEyes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;

public class RenderSpider extends RenderLiving {
   public static final ResourceLocation spiderTextures;

   public RenderSpider(RenderManager var1) {
      super(var1, new ModelSpider(), 1.0F);
      this.addLayer(new LayerSpiderEyes(this));
   }

   public float getDeathMaxRotation(EntitySpider var1) {
      return 180.0F;
   }

   public ResourceLocation getEntityTexture(EntitySpider var1) {
      return spiderTextures;
   }

   public float getDeathMaxRotation(EntityLivingBase var1) {
      return this.getDeathMaxRotation((EntitySpider)var1);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntitySpider)var1);
   }

   static {
      String var0 = "textures/entity/spider/spider.png";
      spiderTextures = new ResourceLocation(var0);
   }
}
