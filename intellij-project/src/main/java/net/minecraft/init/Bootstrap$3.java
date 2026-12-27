package net.minecraft.init;

import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.world.World;

public class Bootstrap$3 extends BehaviorProjectileDispense {
   public IProjectile getProjectileEntity(World var1, IPosition var2) {
      return new EntitySnowball(var1, var2.E(), var2.U(), var2.e());
   }
}
