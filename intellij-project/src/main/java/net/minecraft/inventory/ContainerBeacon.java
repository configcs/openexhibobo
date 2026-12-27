package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerBeacon extends Container {
   public IInventory tileBeacon;
   public final ContainerBeacon$BeaconSlot beaconSlot;

   public ContainerBeacon(IInventory var1, IInventory var2) {
      this.tileBeacon = var2;
      this.addSlotToContainer(this.beaconSlot = new ContainerBeacon$BeaconSlot(this, var2, 0, 136, 110));
      byte var4 = 36;
      short var5 = 137;

      for(int var6 = 0; var6 < 3; ++var6) {
         for(int var7 = 0; var7 < 9; ++var7) {
            this.addSlotToContainer(new Slot(var1, var7 + var6 * 9 + 9, var4 + var7 * 18, var5 + var6 * 18));
         }
      }

      for(int var8 = 0; var8 < 9; ++var8) {
         this.addSlotToContainer(new Slot(var1, var8, var4 + var8 * 18, 58 + var5));
      }

   }

   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendAllWindowProperties(this, this.tileBeacon);
   }

   public void updateProgressBar(int var1, int var2) {
      this.tileBeacon.setField(var1, var2);
   }

   public IInventory N() {
      return this.tileBeacon;
   }

   public void onContainerClosed(EntityPlayer var1) {
      super.onContainerClosed(var1);
      if (var1 != null && !var1.worldObj.isRemote) {
         ItemStack var2 = this.beaconSlot.decrStackSize(this.beaconSlot.getSlotStackLimit());
         if (var2 != null) {
            var1.dropPlayerItemWithRandomChoice(var2, false);
         }
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.tileBeacon.isUseableByPlayer(var1);
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 == 0) {
            if (!this.mergeItemStack(var6, 1, 37, true)) {
               return null;
            }

            var5.onSlotChange(var6, var4);
         } else if (!this.beaconSlot.getHasStack() && this.beaconSlot.isItemValid(var6) && var6.stackSize == 1) {
            if (!this.mergeItemStack(var6, 0, 1, false)) {
               return null;
            }
         } else if (var2 >= 1 && var2 < 28) {
            if (!this.mergeItemStack(var6, 28, 37, false)) {
               return null;
            }
         } else if (var2 >= 28 && var2 < 37) {
            if (!this.mergeItemStack(var6, 1, 28, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 1, 37, false)) {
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
