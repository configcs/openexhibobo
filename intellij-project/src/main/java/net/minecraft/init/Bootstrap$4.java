package net.minecraft.init;

import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.world.World;

public class Bootstrap$4 extends BehaviorProjectileDispense {
   public IProjectile getProjectileEntity(World var1, IPosition var2) {
      return new EntityExpBottle(var1, var2.E(), var2.U(), var2.e());
   }

   public float L() {
      return super.L() * 0.5F;
   }

   public float h() {
      return super.h() * 1.25F;
   }
}
