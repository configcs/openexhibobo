package net.minecraft.tileentity;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerDispenser;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class TileEntityDispenser extends TileEntityLockable implements IInventory {
   public static final Random RNG = new Random();
   public ItemStack[] stacks = new ItemStack[9];
   public String customName;

   public int getSizeInventory() {
      return 9;
   }

   public ItemStack getStackInSlot(int var1) {
      return this.stacks[var1];
   }

   public ItemStack decrStackSize(int var1, int var2) {
      if (this.stacks[var1] != null) {
         if (this.stacks[var1].stackSize <= var2) {
            ItemStack var4 = this.stacks[var1];
            this.stacks[var1] = null;
            this.markDirty();
            return var4;
         } else {
            ItemStack var3 = this.stacks[var1].splitStack(var2);
            if (this.stacks[var1].stackSize == 0) {
               this.stacks[var1] = null;
            }

            this.markDirty();
            return var3;
         }
      } else {
         return null;
      }
   }

   public ItemStack removeStackFromSlot(int var1) {
      if (this.stacks[var1] != null) {
         ItemStack var2 = this.stacks[var1];
         this.stacks[var1] = null;
         return var2;
      } else {
         return null;
      }
   }

   public int getDispenseSlot() {
      int var2 = -1;
      int var3 = 1;
      int var4 = 0;
      if (var4 < this.stacks.length) {
         if (this.stacks[var4] != null && RNG.nextInt(var3++) == 0) {
            var2 = var4;
         }

         ++var4;
      }

      return var2;
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      this.stacks[var1] = var2;
      if (var2 != null && var2.stackSize > this.getInventoryStackLimit()) {
         var2.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   public int addItemStack(ItemStack var1) {
      for(int var3 = 0; var3 < this.stacks.length; ++var3) {
         if (this.stacks[var3] == null || this.stacks[var3].getItem() == null) {
            this.setInventorySlotContents(var3, var1);
            return var3;
         }
      }

      return -1;
   }

   public String getName() {
      return this.hasCustomName() ? this.customName : "container.dispenser";
   }

   public void setCustomName(String var1) {
      this.customName = var1;
   }

   public boolean hasCustomName() {
      return this.customName != null;
   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      NBTTagList var3 = var1.getTagList("Items", 10);
      this.stacks = new ItemStack[this.getSizeInventory()];
      int var4 = 0;
      if (var4 < var3.tagCount()) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         int var6 = var5.getByte("Slot") & 255;
         if (var6 >= 0 && var6 < this.stacks.length) {
            this.stacks[var6] = ItemStack.loadItemStackFromNBT(var5);
         }

         ++var4;
      }

      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      NBTTagList var3 = new NBTTagList();
      int var4 = 0;
      if (var4 < this.stacks.length) {
         if (this.stacks[var4] != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)var4);
            this.stacks[var4].writeToNBT(var5);
            var3.appendTag(var5);
         }

         ++var4;
      }

      var1.setTag("Items", var3);
      if (this.hasCustomName()) {
         var1.setString("CustomName", this.customName);
      }

   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(EntityPlayer var1) {
      return this.worldObj.getTileEntity(this.pos) != this ? false : var1.getDistanceSq((double)this.pos.getX() + (double)0.5F, (double)this.pos.getY() + (double)0.5F, (double)this.pos.getZ() + (double)0.5F) <= (double)64.0F;
   }

   public void E(EntityPlayer var1) {
   }

   public void closeInventory(EntityPlayer var1) {
   }

   public boolean isItemValidForSlot(int var1, ItemStack var2) {
      return true;
   }

   public String getGuiID() {
      return "minecraft:dispenser";
   }

   public Container createContainer(InventoryPlayer var1, EntityPlayer var2) {
      return new ContainerDispenser(var1, this);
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
      int var2 = 0;
      if (var2 < this.stacks.length) {
         this.stacks[var2] = null;
         ++var2;
      }

   }
}
