package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.layers.LayerSheepWool;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;

public class RenderSheep extends RenderLiving {
   public static final ResourceLocation shearedSheepTextures;

   public RenderSheep(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
      this.addLayer(new LayerSheepWool(this));
   }

   public ResourceLocation getEntityTexture(EntitySheep var1) {
      return shearedSheepTextures;
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntitySheep)var1);
   }

   static {
      String var0 = "textures/entity/sheep/sheep.png";
      shearedSheepTextures = new ResourceLocation(var0);
   }
}
