package net.minecraft.item;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRailBase$EnumRailDirection;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemMinecart$1 extends BehaviorDefaultDispenseItem {
   public final BehaviorDefaultDispenseItem behaviourDefaultDispenseItem = new BehaviorDefaultDispenseItem();

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      EnumFacing var4 = BlockDispenser.getFacing(var1.getBlockMetadata());
      World var5 = var1.getWorld();
      double var6 = var1.E() + (double)var4.G() * (double)1.125F;
      double var8 = Math.floor(var1.U()) + (double)var4.W();
      double var10 = var1.e() + (double)var4.m() * (double)1.125F;
      BlockPos var12 = var1.getBlockPos().offset(var4);
      IBlockState var13 = var5.getBlockState(var12);
      BlockRailBase$EnumRailDirection var14 = var13.getBlock() instanceof BlockRailBase ? (BlockRailBase$EnumRailDirection)var13.getValue(((BlockRailBase)var13.getBlock()).getShapeProperty()) : BlockRailBase$EnumRailDirection.NORTH_SOUTH;
      double var15;
      if (BlockRailBase.p(var13)) {
         if (var14.isAscending()) {
            var15 = 0.6;
         } else {
            var15 = 0.1;
         }
      } else {
         if (var13.getBlock().getMaterial() != Material.air || !BlockRailBase.p(var5.getBlockState(var12.down()))) {
            return this.behaviourDefaultDispenseItem.dispense(var1, var2);
         }

         IBlockState var17 = var5.getBlockState(var12.down());
         BlockRailBase$EnumRailDirection var18 = var17.getBlock() instanceof BlockRailBase ? (BlockRailBase$EnumRailDirection)var17.getValue(((BlockRailBase)var17.getBlock()).getShapeProperty()) : BlockRailBase$EnumRailDirection.NORTH_SOUTH;
         if (var4 != EnumFacing.DOWN && var18.isAscending()) {
            var15 = -0.4;
         } else {
            var15 = -0.9;
         }
      }

      EntityMinecart var19 = EntityMinecart.getMinecart(var5, var6, var8 + var15, var10, ((ItemMinecart)var2.getItem()).minecartType);
      if (var2.hasDisplayName()) {
         var19.setCustomNameTag(var2.getDisplayName());
      }

      var5.spawnEntityInWorld(var19);
      var2.splitStack(1);
      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
   }
}
