package net.minecraft.inventory;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerHorseInventory extends Container {
   public IInventory horseInventory;
   public EntityHorse theHorse;

   public ContainerHorseInventory(IInventory var1, IInventory var2, EntityHorse var3, EntityPlayer var4) {
      this.horseInventory = var2;
      this.theHorse = var3;
      byte var6 = 3;
      var2.E(var4);
      int var7 = (var6 - 4) * 18;
      this.addSlotToContainer(new ContainerHorseInventory$1(this, var2, 0, 8, 18));
      this.addSlotToContainer(new ContainerHorseInventory$2(this, var2, 1, 8, 36, var3));
      if (var3.isChested()) {
         for(int var8 = 0; var8 < var6; ++var8) {
            for(int var9 = 0; var9 < 5; ++var9) {
               this.addSlotToContainer(new Slot(var2, 2 + var9 + var8 * 5, 80 + var9 * 18, 18 + var8 * 18));
            }
         }
      }

      for(int var10 = 0; var10 < 3; ++var10) {
         for(int var12 = 0; var12 < 9; ++var12) {
            this.addSlotToContainer(new Slot(var1, var12 + var10 * 9 + 9, 8 + var12 * 18, 102 + var10 * 18 + var7));
         }
      }

      for(int var11 = 0; var11 < 9; ++var11) {
         this.addSlotToContainer(new Slot(var1, var11, 8 + var11 * 18, 160 + var7));
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.horseInventory.isUseableByPlayer(var1) && this.theHorse.isEntityAlive() && this.theHorse.getDistanceToEntity(var1) < 8.0F;
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 < this.horseInventory.getSizeInventory()) {
            if (!this.mergeItemStack(var6, this.horseInventory.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (this.getSlot(1).isItemValid(var6) && !this.getSlot(1).getHasStack()) {
            if (!this.mergeItemStack(var6, 1, 2, false)) {
               return null;
            }
         } else if (this.getSlot(0).isItemValid(var6)) {
            if (!this.mergeItemStack(var6, 0, 1, false)) {
               return null;
            }
         } else if (this.horseInventory.getSizeInventory() <= 2 || !this.mergeItemStack(var6, 2, this.horseInventory.getSizeInventory(), false)) {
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
      this.horseInventory.closeInventory(var1);
   }
}
