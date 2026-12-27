package net.minecraft.init;

import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.world.World;

public class Bootstrap$1 extends BehaviorProjectileDispense {
   public IProjectile getProjectileEntity(World var1, IPosition var2) {
      EntityArrow var3 = new EntityArrow(var1, var2.E(), var2.U(), var2.e());
      var3.canBePickedUp = 1;
      return var3;
   }
}
