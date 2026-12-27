package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.ResourceLocation;

public class RenderOcelot extends RenderLiving {
   public static final ResourceLocation blackOcelotTextures = new ResourceLocation("textures/entity/cat/black.png");
   public static final ResourceLocation ocelotTextures = new ResourceLocation("textures/entity/cat/ocelot.png");
   public static final ResourceLocation redOcelotTextures = new ResourceLocation("textures/entity/cat/red.png");
   public static final ResourceLocation siameseOcelotTextures = new ResourceLocation("textures/entity/cat/siamese.png");

   public RenderOcelot(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
   }

   public ResourceLocation getEntityTexture(EntityOcelot var1) {
      switch (var1.getTameSkin()) {
         case 0:
         default:
            return ocelotTextures;
         case 1:
            return blackOcelotTextures;
         case 2:
            return redOcelotTextures;
         case 3:
            return siameseOcelotTextures;
      }
   }

   public void preRenderCallback(EntityOcelot var1, float var2) {
      super.preRenderCallback(var1, var2);
      if (var1.WAlt()) {
         GlStateManager.scale(0.8F, 0.8F, 0.8F);
      }

   }

   public void preRenderCallback(EntityLivingBase var1, float var2) {
      this.preRenderCallback((EntityOcelot)var1, var2);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityOcelot)var1);
   }
}
