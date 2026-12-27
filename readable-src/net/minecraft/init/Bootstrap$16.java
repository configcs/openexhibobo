package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class Bootstrap$16 extends BehaviorDefaultDispenseItem {
   public boolean D = true;

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      World var4 = var1.getWorld();
      BlockPos var5 = var1.getBlockPos().offset(BlockDispenser.getFacing(var1.getBlockMetadata()));
      BlockPumpkin var6 = (BlockPumpkin)Blocks.pumpkin;
      if (var4.isAirBlock(var5) && var6.canDispenserPlace(var4, var5)) {
         if (!var4.isRemote) {
            var4.setBlockState(var5, var6.getDefaultState(), 3);
         }

         --var2.stackSize;
      } else {
         this.D = false;
      }

      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      if (this.D) {
         var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
      } else {
         var1.getWorld().playAuxSFX(1001, var1.getBlockPos(), 0);
      }

   }
}
