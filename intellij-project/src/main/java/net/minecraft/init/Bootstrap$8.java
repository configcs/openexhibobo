package net.minecraft.init;

import java.util.Random;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class Bootstrap$8 extends BehaviorDefaultDispenseItem {
   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      EnumFacing var4 = BlockDispenser.getFacing(var1.getBlockMetadata());
      IPosition var5 = BlockDispenser.getDispensePosition(var1);
      double var6 = var5.E() + (double)((float)var4.G() * 0.3F);
      double var8 = var5.U() + (double)((float)var4.W() * 0.3F);
      double var10 = var5.e() + (double)((float)var4.m() * 0.3F);
      World var12 = var1.getWorld();
      Random var13 = var12.rand;
      double var14 = var13.nextGaussian() * 0.05 + (double)var4.G();
      double var16 = var13.nextGaussian() * 0.05 + (double)var4.W();
      double var18 = var13.nextGaussian() * 0.05 + (double)var4.m();
      var12.spawnEntityInWorld(new EntitySmallFireball(var12, var6, var8, var10, var14, var16, var18));
      var2.splitStack(1);
      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      var1.getWorld().playAuxSFX(1009, var1.getBlockPos(), 0);
   }
}
