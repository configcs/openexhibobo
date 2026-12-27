package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;

public class ContainerPlayer extends Container {
   public InventoryCrafting craftMatrix = new InventoryCrafting(this, 2, 2);
   public IInventory craftResult = new InventoryCraftResult();
   public boolean isLocalWorld;
   public final EntityPlayer thePlayer;

   public ContainerPlayer(InventoryPlayer var1, boolean var2, EntityPlayer var3) {
      this.isLocalWorld = var2;
      this.thePlayer = var3;
      this.addSlotToContainer(new SlotCrafting(var1.player, this.craftMatrix, this.craftResult, 0, 144, 36));

      for(int var5 = 0; var5 < 2; ++var5) {
         for(int var6 = 0; var6 < 2; ++var6) {
            this.addSlotToContainer(new Slot(this.craftMatrix, var6 + var5 * 2, 88 + var6 * 18, 26 + var5 * 18));
         }
      }

      for(int var7 = 0; var7 < 4; ++var7) {
         this.addSlotToContainer(new ContainerPlayer$1(this, var1, var1.getSizeInventory() - 1 - var7, 8, 8 + var7 * 18, var7));
      }

      for(int var8 = 0; var8 < 3; ++var8) {
         for(int var10 = 0; var10 < 9; ++var10) {
            this.addSlotToContainer(new Slot(var1, var10 + (var8 + 1) * 9, 8 + var10 * 18, 84 + var8 * 18));
         }
      }

      for(int var9 = 0; var9 < 9; ++var9) {
         this.addSlotToContainer(new Slot(var1, var9, 8 + var9 * 18, 142));
      }

      this.onCraftMatrixChanged(this.craftMatrix);
   }

   public void onCraftMatrixChanged(IInventory var1) {
      this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.thePlayer.worldObj));
   }

   public void onContainerClosed(EntityPlayer var1) {
      super.onContainerClosed(var1);

      for(int var3 = 0; var3 < 4; ++var3) {
         ItemStack var4 = this.craftMatrix.removeStackFromSlot(var3);
         if (var4 != null) {
            var1.dropPlayerItemWithRandomChoice(var4, false);
         }
      }

      this.craftResult.setInventorySlotContents(0, (ItemStack)null);
   }

   public boolean canInteractWith(EntityPlayer var1) {
      return true;
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 == 0) {
            if (!this.mergeItemStack(var6, 9, 45, true)) {
               return null;
            }

            var5.onSlotChange(var6, var4);
         } else if (var2 >= 1 && var2 < 5) {
            if (!this.mergeItemStack(var6, 9, 45, false)) {
               return null;
            }
         } else if (var2 >= 5 && var2 < 9) {
            if (!this.mergeItemStack(var6, 9, 45, false)) {
               return null;
            }
         } else if (var4.getItem() instanceof ItemArmor && !((Slot)this.inventorySlots.get(5 + ((ItemArmor)var4.getItem()).armorType)).getHasStack()) {
            int var7 = 5 + ((ItemArmor)var4.getItem()).armorType;
            if (!this.mergeItemStack(var6, var7, var7 + 1, false)) {
               return null;
            }
         } else if (var2 >= 9 && var2 < 36) {
            if (!this.mergeItemStack(var6, 36, 45, false)) {
               return null;
            }
         } else if (var2 >= 36 && var2 < 45) {
            if (!this.mergeItemStack(var6, 9, 36, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 9, 45, false)) {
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

   public boolean canMergeSlot(ItemStack var1, Slot var2) {
      return var2.inventory != this.craftResult && super.canMergeSlot(var1, var2);
   }
}
