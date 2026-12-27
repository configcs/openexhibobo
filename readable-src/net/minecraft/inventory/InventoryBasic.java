package net.minecraft.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class InventoryBasic implements IInventory {
   public String inventoryTitle;
   public int slotsCount;
   public ItemStack[] inventoryContents;
   public List changeListeners;
   public boolean hasCustomName;

   public InventoryBasic(String var1, boolean var2, int var3) {
      this.inventoryTitle = var1;
      this.hasCustomName = var2;
      this.slotsCount = var3;
      this.inventoryContents = new ItemStack[var3];
   }

   public InventoryBasic(IChatComponent var1, int var2) {
      this(var1.getUnformattedText(), true, var2);
   }

   public void addInventoryChangeListener(IInvBasic var1) {
      if (this.changeListeners == null) {
         this.changeListeners = Lists.newArrayList();
      }

      this.changeListeners.add(var1);
   }

   public void removeInventoryChangeListener(IInvBasic var1) {
      this.changeListeners.remove(var1);
   }

   public ItemStack getStackInSlot(int var1) {
      return var1 >= 0 && var1 < this.inventoryContents.length ? this.inventoryContents[var1] : null;
   }

   public ItemStack decrStackSize(int var1, int var2) {
      if (this.inventoryContents[var1] != null) {
         if (this.inventoryContents[var1].stackSize <= var2) {
            ItemStack var4 = this.inventoryContents[var1];
            this.inventoryContents[var1] = null;
            this.markDirty();
            return var4;
         } else {
            ItemStack var3 = this.inventoryContents[var1].splitStack(var2);
            if (this.inventoryContents[var1].stackSize == 0) {
               this.inventoryContents[var1] = null;
            }

            this.markDirty();
            return var3;
         }
      } else {
         return null;
      }
   }

   public ItemStack W(ItemStack var1) {
      ItemStack var3 = var1.copy();

      for(int var4 = 0; var4 < this.slotsCount; ++var4) {
         ItemStack var5 = this.getStackInSlot(var4);
         if (var5 == null) {
            this.setInventorySlotContents(var4, var3);
            this.markDirty();
            return null;
         }

         if (ItemStack.areItemsEqual(var5, var3)) {
            int var6 = Math.min(this.getInventoryStackLimit(), var5.getMaxStackSize());
            int var7 = Math.min(var3.stackSize, var6 - var5.stackSize);
            if (var7 > 0) {
               var5.stackSize += var7;
               var3.stackSize -= var7;
               if (var3.stackSize <= 0) {
                  this.markDirty();
                  return null;
               }
            }
         }
      }

      if (var3.stackSize != var1.stackSize) {
         this.markDirty();
      }

      return var3;
   }

   public ItemStack removeStackFromSlot(int var1) {
      if (this.inventoryContents[var1] != null) {
         ItemStack var2 = this.inventoryContents[var1];
         this.inventoryContents[var1] = null;
         return var2;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      this.inventoryContents[var1] = var2;
      if (var2 != null && var2.stackSize > this.getInventoryStackLimit()) {
         var2.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   public int getSizeInventory() {
      return this.slotsCount;
   }

   public String getName() {
      return this.inventoryTitle;
   }

   public boolean hasCustomName() {
      return this.hasCustomName;
   }

   public void setCustomName(String var1) {
      this.hasCustomName = true;
      this.inventoryTitle = var1;
   }

   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName(), new Object[0]));
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public void markDirty() {
      if (this.changeListeners != null) {
         for(int var2 = 0; var2 < this.changeListeners.size(); ++var2) {
            ((IInvBasic)this.changeListeners.get(var2)).onInventoryChanged(this);
         }
      }

   }

   public boolean isUseableByPlayer(EntityPlayer var1) {
      return true;
   }

   public void E(EntityPlayer var1) {
   }

   public void closeInventory(EntityPlayer var1) {
   }

   public boolean isItemValidForSlot(int var1, ItemStack var2) {
      return true;
   }

   public int getField(int var1) {
      return 0;
   }

   public void setField(int var1, int var2) {
   }

   public int getFieldCount() {
      return 0;
   }

   public void clear() {
      for(int var2 = 0; var2 < this.inventoryContents.length; ++var2) {
         this.inventoryContents[var2] = null;
      }

   }
}
