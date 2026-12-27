package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class Bootstrap$9 extends BehaviorDefaultDispenseItem {
   public final BehaviorDefaultDispenseItem t = new BehaviorDefaultDispenseItem();

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      EnumFacing var4 = BlockDispenser.getFacing(var1.getBlockMetadata());
      World var5 = var1.getWorld();
      double var6 = var1.E() + (double)((float)var4.G() * 1.125F);
      double var8 = var1.U() + (double)((float)var4.W() * 1.125F);
      double var10 = var1.e() + (double)((float)var4.m() * 1.125F);
      BlockPos var12 = var1.getBlockPos().offset(var4);
      Material var13 = var5.getBlockState(var12).getBlock().getMaterial();
      double var14;
      if (Material.water.equals(var13)) {
         var14 = (double)1.0F;
      } else {
         if (!Material.air.equals(var13) || !Material.water.equals(var5.getBlockState(var12.down()).getBlock().getMaterial())) {
            return this.t.dispense(var1, var2);
         }

         var14 = (double)0.0F;
      }

      EntityBoat var16 = new EntityBoat(var5, var6, var8 + var14, var10);
      var5.spawnEntityInWorld(var16);
      var2.splitStack(1);
      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
   }
}
