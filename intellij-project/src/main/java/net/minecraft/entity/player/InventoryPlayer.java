package net.minecraft.entity.player;

import net.minecraft.block.Block;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ReportedException;

public class InventoryPlayer implements IInventory {
   public ItemStack[] mainInventory = new ItemStack[36];
   public ItemStack[] armorInventory = new ItemStack[4];
   public int currentItem;
   public EntityPlayer player;
   public ItemStack itemStack;
   public boolean inventoryChanged;
   public static String[] K = new String[]{null, null, null, null, null};

   public InventoryPlayer(EntityPlayer var1) {
      this.player = var1;
   }

   public ItemStack getCurrentItem() {
      return this.currentItem < 9 && this.currentItem >= 0 ? this.mainInventory[this.currentItem] : null;
   }

   public static int getHotbarSize() {
      return 9;
   }

   public int getInventorySlotContainItem(Item var1) {
      for(int var3 = 0; var3 < this.mainInventory.length; ++var3) {
         if (this.mainInventory[var3] != null && this.mainInventory[var3].getItem() == var1) {
            return var3;
         }
      }

      return -1;
   }

   public int getInventorySlotContainItemAndDamage(Item var1, int var2) {
      for(int var4 = 0; var4 < this.mainInventory.length; ++var4) {
         if (this.mainInventory[var4] != null && this.mainInventory[var4].getItem() == var1 && this.mainInventory[var4].getMetadata() == var2) {
            return var4;
         }
      }

      return -1;
   }

   public int storeItemStack(ItemStack var1) {
      for(int var3 = 0; var3 < this.mainInventory.length; ++var3) {
         if (this.mainInventory[var3] != null && this.mainInventory[var3].getItem() == var1.getItem() && this.mainInventory[var3].isStackable() && this.mainInventory[var3].stackSize < this.mainInventory[var3].getMaxStackSize() && this.mainInventory[var3].stackSize < this.getInventoryStackLimit() && (!this.mainInventory[var3].getHasSubtypes() || this.mainInventory[var3].getMetadata() == var1.getMetadata()) && ItemStack.areItemStackTagsEqual(this.mainInventory[var3], var1)) {
            return var3;
         }
      }

      return -1;
   }

   public int getFirstEmptyStack() {
      for(int var2 = 0; var2 < this.mainInventory.length; ++var2) {
         if (this.mainInventory[var2] == null) {
            return var2;
         }
      }

      return -1;
   }

   public void setCurrentItem(Item var1, int var2, boolean var3, boolean var4) {
      ItemStack var6 = this.getCurrentItem();
      int var7 = var3 ? this.getInventorySlotContainItemAndDamage(var1, var2) : this.getInventorySlotContainItem(var1);
      if (var7 >= 0 && var7 < 9) {
         this.currentItem = var7;
      } else if (var4 && var1 != null) {
         int var8 = this.getFirstEmptyStack();
         if (var8 >= 0 && var8 < 9) {
            this.currentItem = var8;
         }

         if (var6 == null || !var6.isItemEnchantable() || this.getInventorySlotContainItemAndDamage(var6.getItem(), var6.getItemDamage()) != this.currentItem) {
            int var9 = this.getInventorySlotContainItemAndDamage(var1, var2);
            int var10;
            if (var9 >= 0) {
               var10 = this.mainInventory[var9].stackSize;
               this.mainInventory[var9] = this.mainInventory[this.currentItem];
            } else {
               var10 = 1;
            }

            this.mainInventory[this.currentItem] = new ItemStack(var1, var10, var2);
         }
      }

   }

   public void changeCurrentItem(int var1) {
      if (var1 > 0) {
         var1 = 1;
      }

      if (var1 < 0) {
         var1 = -1;
      }

      for(this.currentItem -= var1; this.currentItem < 0; this.currentItem += 9) {
      }

      while(this.currentItem >= 9) {
         this.currentItem -= 9;
      }

   }

   public int clearMatchingItems(Item var1, int var2, int var3, NBTTagCompound var4) {
      int var6 = 0;

      for(int var7 = 0; var7 < this.mainInventory.length; ++var7) {
         ItemStack var8 = this.mainInventory[var7];
         if (var8 != null && (var1 == null || var8.getItem() == var1) && (var2 <= -1 || var8.getMetadata() == var2) && (var4 == null || NBTUtil.W(var4, var8.getTagCompound(), true))) {
            int var9 = var3 <= 0 ? var8.stackSize : Math.min(var3 - var6, var8.stackSize);
            var6 += var9;
            if (var3 != 0) {
               ItemStack var10000 = this.mainInventory[var7];
               var10000.stackSize -= var9;
               if (this.mainInventory[var7].stackSize == 0) {
                  this.mainInventory[var7] = null;
               }

               if (var3 > 0 && var6 >= var3) {
                  return var6;
               }
            }
         }
      }

      for(int var10 = 0; var10 < this.armorInventory.length; ++var10) {
         ItemStack var12 = this.armorInventory[var10];
         if (var12 != null && (var1 == null || var12.getItem() == var1) && (var2 <= -1 || var12.getMetadata() == var2) && (var4 == null || NBTUtil.W(var4, var12.getTagCompound(), false))) {
            int var13 = var3 <= 0 ? var12.stackSize : Math.min(var3 - var6, var12.stackSize);
            var6 += var13;
            if (var3 != 0) {
               ItemStack var14 = this.armorInventory[var10];
               var14.stackSize -= var13;
               if (this.armorInventory[var10].stackSize == 0) {
                  this.armorInventory[var10] = null;
               }

               if (var3 > 0 && var6 >= var3) {
                  return var6;
               }
            }
         }
      }

      if (this.itemStack != null) {
         if (var1 != null && this.itemStack.getItem() != var1) {
            return var6;
         }

         if (var2 > -1 && this.itemStack.getMetadata() != var2) {
            return var6;
         }

         if (var4 != null && !NBTUtil.W(var4, this.itemStack.getTagCompound(), false)) {
            return var6;
         }

         int var11 = var3 <= 0 ? this.itemStack.stackSize : Math.min(var3 - var6, this.itemStack.stackSize);
         var6 += var11;
         if (var3 != 0) {
            ItemStack var15 = this.itemStack;
            var15.stackSize -= var11;
            if (this.itemStack.stackSize == 0) {
               this.itemStack = null;
            }

            if (var3 > 0 && var6 >= var3) {
               return var6;
            }
         }
      }

      return var6;
   }

   public int storePartialItemStack(ItemStack var1) {
      Item var2 = var1.getItem();
      int var3 = var1.stackSize;
      int var4 = this.storeItemStack(var1);
      if (var4 < 0) {
         var4 = this.getFirstEmptyStack();
      }

      if (var4 < 0) {
         return var3;
      } else {
         if (this.mainInventory[var4] == null) {
            this.mainInventory[var4] = new ItemStack(var2, 0, var1.getMetadata());
            if (var1.hasTagCompound()) {
               this.mainInventory[var4].setTagCompound((NBTTagCompound)var1.getTagCompound().copy());
            }
         }

         int var5 = var3;
         if (var3 > this.mainInventory[var4].getMaxStackSize() - this.mainInventory[var4].stackSize) {
            var5 = this.mainInventory[var4].getMaxStackSize() - this.mainInventory[var4].stackSize;
         }

         if (var5 > this.getInventoryStackLimit() - this.mainInventory[var4].stackSize) {
            var5 = this.getInventoryStackLimit() - this.mainInventory[var4].stackSize;
         }

         if (var5 == 0) {
            return var3;
         } else {
            var3 -= var5;
            ItemStack var10000 = this.mainInventory[var4];
            var10000.stackSize += var5;
            this.mainInventory[var4].animationsToGo = 5;
            return var3;
         }
      }
   }

   public void decrementAnimations() {
      for(int var2 = 0; var2 < this.mainInventory.length; ++var2) {
         if (this.mainInventory[var2] != null) {
            this.mainInventory[var2].updateAnimation(this.player.worldObj, this.player, var2, this.currentItem == var2);
         }
      }

   }

   public boolean consumeInventoryItem(Item var1) {
      int var2 = this.getInventorySlotContainItem(var1);
      if (var2 < 0) {
         return false;
      } else {
         if (--this.mainInventory[var2].stackSize <= 0) {
            this.mainInventory[var2] = null;
         }

         return true;
      }
   }

   public boolean hasItem(Item var1) {
      int var2 = this.getInventorySlotContainItem(var1);
      return var2 >= 0;
   }

   public boolean addItemStackToInventory(ItemStack var1) {
      if (var1 != null && var1.stackSize != 0 && var1.getItem() != null) {
         try {
            if (var1.isItemDamaged()) {
               int var6 = this.getFirstEmptyStack();
               if (var6 >= 0) {
                  this.mainInventory[var6] = ItemStack.copyItemStack(var1);
                  this.mainInventory[var6].animationsToGo = 5;
                  var1.stackSize = 0;
                  return true;
               } else if (this.player.capabilities.isCreativeMode) {
                  var1.stackSize = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int var2;
               do {
                  var2 = var1.stackSize;
                  var1.stackSize = this.storePartialItemStack(var1);
               } while(var1.stackSize > 0 && var1.stackSize < var2);

               if (var1.stackSize == var2 && this.player.capabilities.isCreativeMode) {
                  var1.stackSize = 0;
                  return true;
               } else {
                  return var1.stackSize < var2;
               }
            }
         } catch (Throwable var5) {
            CrashReport var3 = CrashReport.makeCrashReport(var5, "Adding item to inventory");
            CrashReportCategory var4 = var3.makeCategory("Item being added");
            var4.addCrashSection("Item ID", Item.getIdFromItem(var1.getItem()));
            var4.addCrashSection("Item data", var1.getMetadata());
            var4.addCrashSectionCallable("Item name", new InventoryPlayer$1(this, var1));
            throw new ReportedException(var3);
         }
      } else {
         return false;
      }
   }

   public ItemStack decrStackSize(int var1, int var2) {
      ItemStack[] var3 = this.mainInventory;
      if (var1 >= this.mainInventory.length) {
         var3 = this.armorInventory;
         var1 -= this.mainInventory.length;
      }

      if (var3[var1] != null) {
         if (var3[var1].stackSize <= var2) {
            ItemStack var5 = var3[var1];
            var3[var1] = null;
            return var5;
         } else {
            ItemStack var4 = var3[var1].splitStack(var2);
            if (var3[var1].stackSize == 0) {
               var3[var1] = null;
            }

            return var4;
         }
      } else {
         return null;
      }
   }

   public ItemStack removeStackFromSlot(int var1) {
      ItemStack[] var2 = this.mainInventory;
      if (var1 >= this.mainInventory.length) {
         var2 = this.armorInventory;
         var1 -= this.mainInventory.length;
      }

      if (var2[var1] != null) {
         ItemStack var3 = var2[var1];
         var2[var1] = null;
         return var3;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      ItemStack[] var3 = this.mainInventory;
      if (var1 >= var3.length) {
         var1 -= var3.length;
         var3 = this.armorInventory;
      }

      var3[var1] = var2;
   }

   public float getStrVsBlock(Block var1) {
      float var2 = 1.0F;
      if (this.mainInventory[this.currentItem] != null) {
         var2 *= this.mainInventory[this.currentItem].getStrVsBlock(var1);
      }

      return var2;
   }

   public NBTTagList writeToNBT(NBTTagList var1) {
      for(int var3 = 0; var3 < this.mainInventory.length; ++var3) {
         if (this.mainInventory[var3] != null) {
            NBTTagCompound var4 = new NBTTagCompound();
            var4.setByte("Slot", (byte)var3);
            this.mainInventory[var3].writeToNBT(var4);
            var1.appendTag(var4);
         }
      }

      for(int var5 = 0; var5 < this.armorInventory.length; ++var5) {
         if (this.armorInventory[var5] != null) {
            NBTTagCompound var6 = new NBTTagCompound();
            var6.setByte("Slot", (byte)(var5 + 100));
            this.armorInventory[var5].writeToNBT(var6);
            var1.appendTag(var6);
         }
      }

      return var1;
   }

   public void readFromNBT(NBTTagList var1) {
      this.mainInventory = new ItemStack[36];
      this.armorInventory = new ItemStack[4];

      for(int var3 = 0; var3 < var1.tagCount(); ++var3) {
         NBTTagCompound var4 = var1.getCompoundTagAt(var3);
         int var5 = var4.getByte("Slot") & 255;
         ItemStack var6 = ItemStack.loadItemStackFromNBT(var4);
         if (var6 != null) {
            if (var5 >= 0 && var5 < this.mainInventory.length) {
               this.mainInventory[var5] = var6;
            }

            if (var5 >= 100 && var5 < this.armorInventory.length + 100) {
               this.armorInventory[var5 - 100] = var6;
            }
         }
      }

   }

   public int getSizeInventory() {
      return this.mainInventory.length + 4;
   }

   public ItemStack getStackInSlot(int var1) {
      ItemStack[] var2 = this.mainInventory;
      if (var1 >= var2.length) {
         var1 -= var2.length;
         var2 = this.armorInventory;
      }

      return var2[var1];
   }

   public String getName() {
      return "container.inventory";
   }

   public boolean hasCustomName() {
      return false;
   }

   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName(), new Object[0]));
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean canHeldItemHarvest(Block var1) {
      if (var1.getMaterial().isToolNotRequired()) {
         return true;
      } else {
         ItemStack var2 = this.getStackInSlot(this.currentItem);
         return var2 != null ? var2.canHarvestBlock(var1) : false;
      }
   }

   public ItemStack armorItemInSlot(int var1) {
      return this.armorInventory[var1];
   }

   public int getTotalArmorValue() {
      int var2 = 0;

      for(int var3 = 0; var3 < this.armorInventory.length; ++var3) {
         if (this.armorInventory[var3] != null && this.armorInventory[var3].getItem() instanceof ItemArmor) {
            int var4 = ((ItemArmor)this.armorInventory[var3].getItem()).damageReduceAmount;
            var2 += var4;
         }
      }

      return var2;
   }

   public void damageArmor(float var1) {
      var1 /= 4.0F;
      if (var1 < 1.0F) {
         var1 = 1.0F;
      }

      for(int var3 = 0; var3 < this.armorInventory.length; ++var3) {
         if (this.armorInventory[var3] != null && this.armorInventory[var3].getItem() instanceof ItemArmor) {
            this.armorInventory[var3].damageItem((int)var1, this.player);
            if (this.armorInventory[var3].stackSize == 0) {
               this.armorInventory[var3] = null;
            }
         }
      }

   }

   public void dropAllItems() {
      for(int var2 = 0; var2 < this.mainInventory.length; ++var2) {
         if (this.mainInventory[var2] != null) {
            this.player.dropItem(this.mainInventory[var2], true, false);
            this.mainInventory[var2] = null;
         }
      }

      for(int var3 = 0; var3 < this.armorInventory.length; ++var3) {
         if (this.armorInventory[var3] != null) {
            this.player.dropItem(this.armorInventory[var3], true, false);
            this.armorInventory[var3] = null;
         }
      }

   }

   public void markDirty() {
      this.inventoryChanged = true;
   }

   public void setItemStack(ItemStack var1) {
      this.itemStack = var1;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public boolean isUseableByPlayer(EntityPlayer var1) {
      return this.player.isDead ? false : var1.getDistanceSqToEntity(this.player) <= (double)64.0F;
   }

   public boolean hasItemStack(ItemStack var1) {
      for(int var3 = 0; var3 < this.armorInventory.length; ++var3) {
         if (this.armorInventory[var3] != null && this.armorInventory[var3].isItemEqual(var1)) {
            return true;
         }
      }

      for(int var4 = 0; var4 < this.mainInventory.length; ++var4) {
         if (this.mainInventory[var4] != null && this.mainInventory[var4].isItemEqual(var1)) {
            return true;
         }
      }

      return false;
   }

   public void E(EntityPlayer var1) {
   }

   public void closeInventory(EntityPlayer var1) {
   }

   public boolean isItemValidForSlot(int var1, ItemStack var2) {
      return true;
   }

   public void copyInventory(InventoryPlayer var1) {
      for(int var3 = 0; var3 < this.mainInventory.length; ++var3) {
         this.mainInventory[var3] = ItemStack.copyItemStack(var1.mainInventory[var3]);
      }

      for(int var4 = 0; var4 < this.armorInventory.length; ++var4) {
         this.armorInventory[var4] = ItemStack.copyItemStack(var1.armorInventory[var4]);
      }

      this.currentItem = var1.currentItem;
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
      for(int var2 = 0; var2 < this.mainInventory.length; ++var2) {
         this.mainInventory[var2] = null;
      }

      for(int var3 = 0; var3 < this.armorInventory.length; ++var3) {
         this.armorInventory[var3] = null;
      }

   }
}
