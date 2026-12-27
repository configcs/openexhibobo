package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.layers.LayerMooshroomMushroom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.util.ResourceLocation;

public class RenderMooshroom extends RenderLiving {
   public static final ResourceLocation mooshroomTextures;

   public RenderMooshroom(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
      this.addLayer(new LayerMooshroomMushroom(this));
   }

   public ResourceLocation getEntityTexture(EntityMooshroom var1) {
      return mooshroomTextures;
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityMooshroom)var1);
   }

   static {
      String var0 = "textures/entity/cow/mooshroom.png";
      mooshroomTextures = new ResourceLocation(var0);
   }
}
