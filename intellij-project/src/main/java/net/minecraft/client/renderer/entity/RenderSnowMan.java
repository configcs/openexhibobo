package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.client.renderer.entity.layers.LayerSnowmanHead;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.util.ResourceLocation;

public class RenderSnowMan extends RenderLiving {
   public static final ResourceLocation snowManTextures;

   public RenderSnowMan(RenderManager var1) {
      super(var1, new ModelSnowMan(), 0.5F);
      this.addLayer(new LayerSnowmanHead(this));
   }

   public ResourceLocation getEntityTexture(EntitySnowman var1) {
      return snowManTextures;
   }

   public ModelSnowMan getMainModel() {
      return (ModelSnowMan)super.getMainModel();
   }

   public ModelBase getMainModel2() {
      return this.getMainModel();
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntitySnowman)var1);
   }

   static {
      String var0 = "textures/entity/snowman.png";
      snowManTextures = new ResourceLocation(var0);
   }
}
