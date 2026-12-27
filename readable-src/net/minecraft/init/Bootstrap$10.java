package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;

public class Bootstrap$10 extends BehaviorDefaultDispenseItem {
   public final BehaviorDefaultDispenseItem S = new BehaviorDefaultDispenseItem();

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      ItemBucket var3 = (ItemBucket)var2.getItem();
      BlockPos var4 = var1.getBlockPos().offset(BlockDispenser.getFacing(var1.getBlockMetadata()));
      if (var3.tryPlaceContainedLiquid(var1.getWorld(), var4)) {
         var2.setItem(Items.bucket);
         var2.stackSize = 1;
         return var2;
      } else {
         return this.S.dispense(var1, var2);
      }
   }
}
