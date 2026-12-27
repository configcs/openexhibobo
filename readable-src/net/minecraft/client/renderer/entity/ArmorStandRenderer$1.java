package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelArmorStandArmor;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;

public class ArmorStandRenderer$1 extends LayerBipedArmor {
   ArmorStandRenderer$1(ArmorStandRenderer var1, RendererLivingEntity var2) {
      super(var2);
   }

   public void initArmor() {
      this.j = new ModelArmorStandArmor(0.5F);
      this.p = new ModelArmorStandArmor(1.0F);
   }
}
