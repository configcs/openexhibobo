package net.minecraft.block;

import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockDropper extends BlockDispenser {
   public final IBehaviorDispenseItem dropBehavior = new BehaviorDefaultDispenseItem();

   public IBehaviorDispenseItem getBehavior(ItemStack var1) {
      return this.dropBehavior;
   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityDropper();
   }

   public void dispense(World var1, BlockPos var2) {
      BlockSourceImpl var4 = new BlockSourceImpl(var1, var2);
      TileEntityDispenser var5 = (TileEntityDispenser)var4.getBlockTileEntity();
      if (var5 != null) {
         int var6 = var5.getDispenseSlot();
         if (var6 < 0) {
            var1.playAuxSFX(1001, var2, 0);
         } else {
            ItemStack var7 = var5.getStackInSlot(var6);
            if (var7 != null) {
               EnumFacing var8 = (EnumFacing)var1.getBlockState(var2).getValue(FACING);
               BlockPos var9 = var2.offset(var8);
               IInventory var10 = TileEntityHopper.getInventoryAtPosition(var1, (double)var9.getX(), (double)var9.getY(), (double)var9.getZ());
               ItemStack var11;
               if (var10 == null) {
                  var11 = this.dropBehavior.dispense(var4, var7);
                  if (var11 != null && var11.stackSize <= 0) {
                     var11 = null;
                  }
               } else {
                  var11 = TileEntityHopper.putStackInInventoryAllSlots(var10, var7.copy().splitStack(1), var8.getOpposite());
                  if (var11 == null) {
                     var11 = var7.copy();
                     if (--var11.stackSize <= 0) {
                        var11 = null;
                     }
                  } else {
                     var11 = var7.copy();
                  }
               }

               var5.setInventorySlotContents(var6, var11);
            }
         }
      }

   }
}
