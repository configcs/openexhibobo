package net.minecraft.init;

import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class Bootstrap$12$1 extends BehaviorProjectileDispense {
   final ItemStack T;

   Bootstrap$12$1(Bootstrap$5 var1, ItemStack var2) {
      this.T = var2;
   }

   public IProjectile getProjectileEntity(World var1, IPosition var2) {
      return new EntityPotion(var1, var2.E(), var2.U(), var2.e(), this.T.copy());
   }

   public float L() {
      return super.L() * 0.5F;
   }

   public float h() {
      return super.h() * 1.25F;
   }
}
