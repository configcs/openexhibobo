package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSilverfish;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.util.ResourceLocation;

public class RenderSilverfish extends RenderLiving {
   public static final ResourceLocation silverfishTextures;

   public RenderSilverfish(RenderManager var1) {
      super(var1, new ModelSilverfish(), 0.3F);
   }

   public float getDeathMaxRotation(EntitySilverfish var1) {
      return 180.0F;
   }

   public ResourceLocation getEntityTexture(EntitySilverfish var1) {
      return silverfishTextures;
   }

   public float getDeathMaxRotation(EntityLivingBase var1) {
      return this.getDeathMaxRotation((EntitySilverfish)var1);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntitySilverfish)var1);
   }

   static {
      String var0 = "textures/entity/silverfish.png";
      silverfishTextures = new ResourceLocation(var0);
   }
}
