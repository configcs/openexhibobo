package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;

public class RenderSkeleton$1 extends LayerBipedArmor {
   RenderSkeleton$1(RenderSkeleton var1, RendererLivingEntity var2) {
      super(var2);
   }

   public void initArmor() {
      this.j = new ModelSkeleton(0.5F, true);
      this.p = new ModelSkeleton(1.0F, true);
   }
}
