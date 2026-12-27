package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerChest extends Container {
   public IInventory lowerChestInventory;
   public int numRows;

   public ContainerChest(IInventory var1, IInventory var2, EntityPlayer var3) {
      this.lowerChestInventory = var2;
      this.numRows = var2.getSizeInventory() / 9;
      var2.E(var3);
      int var5 = (this.numRows - 4) * 18;

      for(int var6 = 0; var6 < this.numRows; ++var6) {
         for(int var7 = 0; var7 < 9; ++var7) {
            this.addSlotToContainer(new Slot(var2, var7 + var6 * 9, 8 + var7 * 18, 18 + var6 * 18));
         }
      }

      for(int var8 = 0; var8 < 3; ++var8) {
         for(int var10 = 0; var10 < 9; ++var10) {
            this.addSlotToContainer(new Slot(var1, var10 + var8 * 9 + 9, 8 + var10 * 18, 103 + var8 * 18 + var5));
         }
      }

      for(int var9 = 0; var9 < 9; ++var9) {
         this.addSlotToContainer(new Slot(var1, var9, 8 + var9 * 18, 161 + var5));
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.lowerChestInventory.isUseableByPlayer(var1);
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 < this.numRows * 9) {
            if (!this.mergeItemStack(var6, this.numRows * 9, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 0, this.numRows * 9, false)) {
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
      this.lowerChestInventory.closeInventory(var1);
   }

   public IInventory getLowerChestInventory() {
      return this.lowerChestInventory;
   }
}
