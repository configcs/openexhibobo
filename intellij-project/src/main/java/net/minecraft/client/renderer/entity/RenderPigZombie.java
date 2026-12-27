package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.util.ResourceLocation;

public class RenderPigZombie extends RenderBiped {
   public static final ResourceLocation ZOMBIE_PIGMAN_TEXTURE;

   public RenderPigZombie(RenderManager var1) {
      super(var1, new ModelZombie(), 0.5F, 1.0F);
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new RenderPigZombie$1(this, this));
   }

   public ResourceLocation getEntityTexture(EntityPigZombie var1) {
      return ZOMBIE_PIGMAN_TEXTURE;
   }

   public ResourceLocation getEntityTexture(EntityLiving var1) {
      return this.getEntityTexture((EntityPigZombie)var1);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityPigZombie)var1);
   }

   static {
      String var0 = "textures/entity/zombie_pigman.png";
      ZOMBIE_PIGMAN_TEXTURE = new ResourceLocation(var0);
   }
}
