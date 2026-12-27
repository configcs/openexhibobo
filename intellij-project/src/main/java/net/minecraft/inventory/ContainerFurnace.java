package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntityFurnace;

public class ContainerFurnace extends Container {
   public final IInventory tileFurnace;
   public int cookTime;
   public int totalCookTime;
   public int furnaceBurnTime;
   public int currentItemBurnTime;

   public ContainerFurnace(InventoryPlayer var1, IInventory var2) {
      this.tileFurnace = var2;
      this.addSlotToContainer(new Slot(var2, 0, 56, 17));
      this.addSlotToContainer(new SlotFurnaceFuel(var2, 1, 56, 53));
      this.addSlotToContainer(new SlotFurnaceOutput(var1.player, var2, 2, 116, 35));

      for(int var4 = 0; var4 < 3; ++var4) {
         for(int var5 = 0; var5 < 9; ++var5) {
            this.addSlotToContainer(new Slot(var1, var5 + var4 * 9 + 9, 8 + var5 * 18, 84 + var4 * 18));
         }
      }

      for(int var6 = 0; var6 < 9; ++var6) {
         this.addSlotToContainer(new Slot(var1, var6, 8 + var6 * 18, 142));
      }

   }

   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendAllWindowProperties(this, this.tileFurnace);
   }

   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for(int var2 = 0; var2 < this.crafters.size(); ++var2) {
         ICrafting var3 = (ICrafting)this.crafters.get(var2);
         if (this.cookTime != this.tileFurnace.getField(2)) {
            var3.sendProgressBarUpdate(this, 2, this.tileFurnace.getField(2));
         }

         if (this.furnaceBurnTime != this.tileFurnace.getField(0)) {
            var3.sendProgressBarUpdate(this, 0, this.tileFurnace.getField(0));
         }

         if (this.currentItemBurnTime != this.tileFurnace.getField(1)) {
            var3.sendProgressBarUpdate(this, 1, this.tileFurnace.getField(1));
         }

         if (this.totalCookTime != this.tileFurnace.getField(3)) {
            var3.sendProgressBarUpdate(this, 3, this.tileFurnace.getField(3));
         }
      }

      this.cookTime = this.tileFurnace.getField(2);
      this.furnaceBurnTime = this.tileFurnace.getField(0);
      this.currentItemBurnTime = this.tileFurnace.getField(1);
      this.totalCookTime = this.tileFurnace.getField(3);
   }

   public void updateProgressBar(int var1, int var2) {
      this.tileFurnace.setField(var1, var2);
   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.tileFurnace.isUseableByPlayer(var1);
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 == 2) {
            if (!this.mergeItemStack(var6, 3, 39, true)) {
               return null;
            }

            var5.onSlotChange(var6, var4);
         } else if (var2 != 1 && var2 != 0) {
            if (FurnaceRecipes.instance().getSmeltingResult(var6) != null) {
               if (!this.mergeItemStack(var6, 0, 1, false)) {
                  return null;
               }
            } else if (TileEntityFurnace.isItemFuel(var6)) {
               if (!this.mergeItemStack(var6, 1, 2, false)) {
                  return null;
               }
            } else if (var2 >= 3 && var2 < 30) {
               if (!this.mergeItemStack(var6, 30, 39, false)) {
                  return null;
               }
            } else if (var2 >= 30 && var2 < 39 && !this.mergeItemStack(var6, 3, 30, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 3, 39, false)) {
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
