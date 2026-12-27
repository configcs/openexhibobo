package net.minecraft.init;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

public class Bootstrap$6 extends BehaviorDefaultDispenseItem {
   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      EnumFacing var3 = BlockDispenser.getFacing(var1.getBlockMetadata());
      double var4 = var1.E() + (double)var3.G();
      double var6 = (double)((float)var1.getBlockPos().getY() + 0.2F);
      double var8 = var1.e() + (double)var3.m();
      Entity var10 = ItemMonsterPlacer.h(var1.getWorld(), var2.getMetadata(), var4, var6, var8);
      if (var10 instanceof EntityLivingBase && var2.hasDisplayName()) {
         ((EntityLiving)var10).setCustomNameTag(var2.getDisplayName());
      }

      var2.splitStack(1);
      return var2;
   }
}
