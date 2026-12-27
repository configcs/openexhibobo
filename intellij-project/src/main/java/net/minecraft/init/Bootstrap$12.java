package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockTNT;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class Bootstrap$12 extends BehaviorDefaultDispenseItem {
   public boolean U = true;

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      World var4 = var1.getWorld();
      BlockPos var5 = var1.getBlockPos().offset(BlockDispenser.getFacing(var1.getBlockMetadata()));
      if (var4.isAirBlock(var5)) {
         var4.setBlockState(var5, Blocks.fire.getDefaultState());
         if (!var2.attemptDamageItem(1, var4.rand)) {
            return var2;
         }

         var2.stackSize = 0;
      }

      if (var4.getBlockState(var5).getBlock() == Blocks.tnt) {
         Blocks.tnt.onBlockDestroyedByPlayer(var4, var5, Blocks.tnt.getDefaultState().withProperty(BlockTNT.EXPLODE, true));
         var4.setBlockToAir(var5);
      }

      this.U = false;
      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      if (this.U) {
         var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
      }

      var1.getWorld().playAuxSFX(1001, var1.getBlockPos(), 0);
   }
}
