package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class Bootstrap$14 extends BehaviorDefaultDispenseItem {
   public static final String a = "game.tnt.primed";

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      World var3 = var1.getWorld();
      BlockPos var4 = var1.getBlockPos().offset(BlockDispenser.getFacing(var1.getBlockMetadata()));
      EntityTNTPrimed var5 = new EntityTNTPrimed(var3, (double)var4.getX() + (double)0.5F, (double)var4.getY(), (double)var4.getZ() + (double)0.5F, (EntityLivingBase)null);
      var3.spawnEntityInWorld(var5);
      var3.playSoundAtEntity(var5, "game.tnt.primed", 1.0F, 1.0F);
      --var2.stackSize;
      return var2;
   }
}
