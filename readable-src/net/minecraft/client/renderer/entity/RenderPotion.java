package net.minecraft.client.renderer.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class RenderPotion extends RenderSnowball {
   public RenderPotion(RenderManager var1, RenderItem var2) {
      super(var1, Items.potionitem, var2);
   }

   public ItemStack r(EntityPotion var1) {
      return new ItemStack(this.G, 1, var1.getPotionDamage());
   }

   public ItemStack b(Entity var1) {
      return this.r((EntityPotion)var1);
   }
}
