package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class Bootstrap$13 extends BehaviorDefaultDispenseItem {
   public boolean J = true;

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      if (EnumDyeColor.WHITE == EnumDyeColor.byDyeDamage(var2.getMetadata())) {
         World var4 = var1.getWorld();
         BlockPos var5 = var1.getBlockPos().offset(BlockDispenser.getFacing(var1.getBlockMetadata()));
         if (ItemDye.O(var2, var4, var5)) {
            if (!var4.isRemote) {
               var4.playAuxSFX(2005, var5, 0);
            }
         } else {
            this.J = false;
         }

         return var2;
      } else {
         return super.dispenseStack(var1, var2);
      }
   }

   public void playDispenseSound(IBlockSource var1) {
      if (this.J) {
         var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
      }

      var1.getWorld().playAuxSFX(1001, var1.getBlockPos(), 0);
   }
}
