package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerDispenser extends Container {
   public IInventory dispenserInventory;

   public ContainerDispenser(IInventory var1, IInventory var2) {
      this.dispenserInventory = var2;

      for(int var4 = 0; var4 < 3; ++var4) {
         for(int var5 = 0; var5 < 3; ++var5) {
            this.addSlotToContainer(new Slot(var2, var5 + var4 * 3, 62 + var5 * 18, 17 + var4 * 18));
         }
      }

      for(int var6 = 0; var6 < 3; ++var6) {
         for(int var8 = 0; var8 < 9; ++var8) {
            this.addSlotToContainer(new Slot(var1, var8 + var6 * 9 + 9, 8 + var8 * 18, 84 + var6 * 18));
         }
      }

      for(int var7 = 0; var7 < 9; ++var7) {
         this.addSlotToContainer(new Slot(var1, var7, 8 + var7 * 18, 142));
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.dispenserInventory.isUseableByPlayer(var1);
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 < 9) {
            if (!this.mergeItemStack(var6, 9, 45, true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 0, 9, false)) {
            return null;
         }

         if (var6.stackSize == 0) {
            var5.putStack((ItemStack)null);
         } else {
            var5.onSlotChanged();
         }

         if (var6.stackSize == var4.stackSize) {
            return null;
         }

         var5.onPickupFromSlot(var1, var6);
      }

      return var4;
   }
}
