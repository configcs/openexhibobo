package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityEnderChest;

public class InventoryEnderChest extends InventoryBasic {
   public TileEntityEnderChest associatedChest;

   public InventoryEnderChest() {
      super("container.enderchest", false, 27);
   }

   public void setChestTileEntity(TileEntityEnderChest var1) {
      this.associatedChest = var1;
   }

   public void loadInventoryFromNBT(NBTTagList var1) {
      for(int var3 = 0; var3 < this.getSizeInventory(); ++var3) {
         this.setInventorySlotContents(var3, (ItemStack)null);
      }

      for(int var6 = 0; var6 < var1.tagCount(); ++var6) {
         NBTTagCompound var4 = var1.getCompoundTagAt(var6);
         int var5 = var4.getByte("Slot") & 255;
         if (var5 >= 0 && var5 < this.getSizeInventory()) {
            this.setInventorySlotContents(var5, ItemStack.loadItemStackFromNBT(var4));
         }
      }

   }

   public NBTTagList saveInventoryToNBT() {
      NBTTagList var2 = new NBTTagList();

      for(int var3 = 0; var3 < this.getSizeInventory(); ++var3) {
         ItemStack var4 = this.getStackInSlot(var3);
         if (var4 != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)var3);
            var4.writeToNBT(var5);
            var2.appendTag(var5);
         }
      }

      return var2;
   }

   public boolean isUseableByPlayer(EntityPlayer var1) {
      return this.associatedChest != null && !this.associatedChest.canBeUsed(var1) ? false : super.isUseableByPlayer(var1);
   }

   public void E(EntityPlayer var1) {
      if (this.associatedChest != null) {
         this.associatedChest.s();
      }

      super.E(var1);
   }

   public void closeInventory(EntityPlayer var1) {
      if (this.associatedChest != null) {
         this.associatedChest.w();
      }

      super.closeInventory(var1);
      this.associatedChest = null;
   }
}
