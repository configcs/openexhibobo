package net.minecraft.init;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class Bootstrap$11 extends BehaviorDefaultDispenseItem {
   public final BehaviorDefaultDispenseItem f = new BehaviorDefaultDispenseItem();

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      World var4 = var1.getWorld();
      BlockPos var5 = var1.getBlockPos().offset(BlockDispenser.getFacing(var1.getBlockMetadata()));
      IBlockState var6 = var4.getBlockState(var5);
      Block var7 = var6.getBlock();
      Material var8 = var7.getMaterial();
      Item var9;
      if (Material.water.equals(var8) && var7 instanceof BlockLiquid && (Integer)var6.getValue(BlockLiquid.LEVEL) == 0) {
         var9 = Items.water_bucket;
      } else {
         if (!Material.lava.equals(var8) || !(var7 instanceof BlockLiquid) || (Integer)var6.getValue(BlockLiquid.LEVEL) != 0) {
            return super.dispenseStack(var1, var2);
         }

         var9 = Items.lava_bucket;
      }

      var4.setBlockToAir(var5);
      if (--var2.stackSize == 0) {
         var2.setItem(var9);
         var2.stackSize = 1;
      } else if (((TileEntityDispenser)var1.getBlockTileEntity()).addItemStack(new ItemStack(var9)) < 0) {
         this.f.dispense(var1, new ItemStack(var9));
      }

      return var2;
   }
}
