package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.LockCode;
import net.minecraft.world.World;

public abstract class EntityMinecartContainer extends EntityMinecart implements ILockableContainer {
   public ItemStack[] minecartContainerItems = new ItemStack[36];
   public boolean dropContentsWhenDead = true;

   public EntityMinecartContainer(World var1) {
      super(var1);
   }

   public EntityMinecartContainer(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6);
   }

   public void killMinecart(DamageSource var1) {
      super.killMinecart(var1);
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         InventoryHelper.dropInventoryItems(this.worldObj, (Entity)this, this);
      }

   }

   public ItemStack getStackInSlot(int var1) {
      return this.minecartContainerItems[var1];
   }

   public ItemStack decrStackSize(int var1, int var2) {
      if (this.minecartContainerItems[var1] != null) {
         if (this.minecartContainerItems[var1].stackSize <= var2) {
            ItemStack var4 = this.minecartContainerItems[var1];
            this.minecartContainerItems[var1] = null;
            return var4;
         } else {
            ItemStack var3 = this.minecartContainerItems[var1].splitStack(var2);
            if (this.minecartContainerItems[var1].stackSize == 0) {
               this.minecartContainerItems[var1] = null;
            }

            return var3;
         }
      } else {
         return null;
      }
   }

   public ItemStack removeStackFromSlot(int var1) {
      if (this.minecartContainerItems[var1] != null) {
         ItemStack var2 = this.minecartContainerItems[var1];
         this.minecartContainerItems[var1] = null;
         return var2;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      this.minecartContainerItems[var1] = var2;
      if (var2 != null && var2.stackSize > this.getInventoryStackLimit()) {
         var2.stackSize = this.getInventoryStackLimit();
      }

   }

   public void markDirty() {
   }

   public boolean isUseableByPlayer(EntityPlayer var1) {
      return this.isDead ? false : var1.getDistanceSqToEntity(this) <= (double)64.0F;
   }

   public void E(EntityPlayer var1) {
   }

   public void closeInventory(EntityPlayer var1) {
   }

   public boolean isItemValidForSlot(int var1, ItemStack var2) {
      return true;
   }

   public String getName() {
      return this.hasCustomName() ? this.getCustomNameTag() : "container.minecart";
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public void travelToDimension(int var1) {
      this.dropContentsWhenDead = false;
      super.travelToDimension(var1);
   }

   public void setDead() {
      if (this.dropContentsWhenDead) {
         InventoryHelper.dropInventoryItems(this.worldObj, (Entity)this, this);
      }

      super.setDead();
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      NBTTagList var3 = new NBTTagList();

      for(int var4 = 0; var4 < this.minecartContainerItems.length; ++var4) {
         if (this.minecartContainerItems[var4] != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)var4);
            this.minecartContainerItems[var4].writeToNBT(var5);
            var3.appendTag(var5);
         }
      }

      var1.setTag("Items", var3);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      NBTTagList var3 = var1.getTagList("Items", 10);
      this.minecartContainerItems = new ItemStack[this.getSizeInventory()];

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         int var6 = var5.getByte("Slot") & 255;
         if (var6 >= 0 && var6 < this.minecartContainerItems.length) {
            this.minecartContainerItems[var6] = ItemStack.loadItemStackFromNBT(var5);
         }
      }

   }

   public boolean interactFirst(EntityPlayer var1) {
      if (!this.worldObj.isRemote) {
         var1.displayGUIChest(this);
      }

      return true;
   }

   public void applyDrag() {
      int var1 = 15 - Container.calcRedstoneFromInventory(this);
      float var2 = 0.98F + (float)var1 * 0.001F;
      this.motionX *= (double)var2;
      this.motionY *= (double)0.0F;
      this.motionZ *= (double)var2;
   }

   public int getField(int var1) {
      return 0;
   }

   public void setField(int var1, int var2) {
   }

   public int getFieldCount() {
      return 0;
   }

   public boolean isLocked() {
      return false;
   }

   public void setLockCode(LockCode var1) {
   }

   public LockCode getLockCode() {
      return LockCode.EMPTY_CODE;
   }

   public void clear() {
      int var2 = 0;
      if (var2 < this.minecartContainerItems.length) {
         this.minecartContainerItems[var2] = null;
         ++var2;
      }

   }
}
