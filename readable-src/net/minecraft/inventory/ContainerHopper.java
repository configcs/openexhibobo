package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class ContainerHopper extends Container {
   public final IInventory hopperInventory;

   public ContainerHopper(InventoryPlayer var1, IInventory var2, EntityPlayer var3) {
      this.hopperInventory = var2;
      var2.E(var3);
      byte var5 = 51;

      for(int var6 = 0; var6 < var2.getSizeInventory(); ++var6) {
         this.addSlotToContainer(new Slot(var2, var6, 44 + var6 * 18, 20));
      }

      for(int var8 = 0; var8 < 3; ++var8) {
         for(int var7 = 0; var7 < 9; ++var7) {
            this.addSlotToContainer(new Slot(var1, var7 + var8 * 9 + 9, 8 + var7 * 18, var8 * 18 + var5));
         }
      }

      for(int var9 = 0; var9 < 9; ++var9) {
         this.addSlotToContainer(new Slot(var1, var9, 8 + var9 * 18, 58 + var5));
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.hopperInventory.isUseableByPlayer(var1);
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 < this.hopperInventory.getSizeInventory()) {
            if (!this.mergeItemStack(var6, this.hopperInventory.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 0, this.hopperInventory.getSizeInventory(), false)) {
            return null;
         }

         if (var6.stackSize == 0) {
            var5.putStack((ItemStack)null);
         } else {
            var5.onSlotChanged();
         }
      }

      return var4;
   }

   public void onContainerClosed(EntityPlayer var1) {
      super.onContainerClosed(var1);
      this.hopperInventory.closeInventory(var1);
   }
}
