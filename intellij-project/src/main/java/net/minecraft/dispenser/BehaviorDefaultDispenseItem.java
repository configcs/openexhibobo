package net.minecraft.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.world.World;

public class BehaviorDefaultDispenseItem implements IBehaviorDispenseItem {
   public final ItemStack dispense(IBlockSource var1, ItemStack var2) {
      ItemStack var3 = this.dispenseStack(var1, var2);
      this.playDispenseSound(var1);
      this.spawnDispenseParticles(var1, BlockDispenser.getFacing(var1.getBlockMetadata()));
      return var3;
   }

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      EnumFacing var3 = BlockDispenser.getFacing(var1.getBlockMetadata());
      IPosition var4 = BlockDispenser.getDispensePosition(var1);
      ItemStack var5 = var2.splitStack(1);
      doDispense(var1.getWorld(), var5, 6, var3, var4);
      return var2;
   }

   public static void doDispense(World var0, ItemStack var1, int var2, EnumFacing var3, IPosition var4) {
      double var6 = var4.E();
      double var8 = var4.U();
      double var10 = var4.e();
      if (var3.getAxis() == EnumFacing$Axis.Y) {
         var8 -= (double)0.125F;
      } else {
         var8 -= (double)0.15625F;
      }

      EntityItem var12 = new EntityItem(var0, var6, var8, var10, var1);
      double var13 = var0.rand.nextDouble() * 0.1 + 0.2;
      var12.motionX = (double)var3.G() * var13;
      var12.motionY = (double)0.2F;
      var12.motionZ = (double)var3.m() * var13;
      var12.motionX += var0.rand.nextGaussian() * (double)0.0075F * (double)var2;
      var12.motionY += var0.rand.nextGaussian() * (double)0.0075F * (double)var2;
      var12.motionZ += var0.rand.nextGaussian() * (double)0.0075F * (double)var2;
      var0.spawnEntityInWorld(var12);
   }

   public void playDispenseSound(IBlockSource var1) {
      var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
   }

   public void spawnDispenseParticles(IBlockSource var1, EnumFacing var2) {
      var1.getWorld().playAuxSFX(2000, var1.getBlockPos(), this.E(var2));
   }

   public int E(EnumFacing var1) {
      return var1.G() + 1 + (var1.m() + 1) * 3;
   }
}
