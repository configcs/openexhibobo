package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;

public class RenderGiantZombie$1 extends LayerBipedArmor {
   RenderGiantZombie$1(RenderGiantZombie var1, RendererLivingEntity var2) {
      super(var2);
   }

   public void initArmor() {
      this.j = new ModelZombie(0.5F, true);
      this.p = new ModelZombie(1.0F, true);
   }
}
