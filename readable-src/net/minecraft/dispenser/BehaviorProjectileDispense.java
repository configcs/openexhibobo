package net.minecraft.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class BehaviorProjectileDispense extends BehaviorDefaultDispenseItem {
   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      World var4 = var1.getWorld();
      IPosition var5 = BlockDispenser.getDispensePosition(var1);
      EnumFacing var6 = BlockDispenser.getFacing(var1.getBlockMetadata());
      IProjectile var7 = this.getProjectileEntity(var4, var5);
      var7.setThrowableHeading((double)var6.G(), (double)((float)var6.W() + 0.1F), (double)var6.m(), this.h(), this.L());
      var4.spawnEntityInWorld((Entity)var7);
      var2.splitStack(1);
      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      var1.getWorld().playAuxSFX(1002, var1.getBlockPos(), 0);
   }

   public abstract IProjectile getProjectileEntity(World var1, IPosition var2);

   public float L() {
      return 6.0F;
   }

   public float h() {
      return 1.1F;
   }
}
