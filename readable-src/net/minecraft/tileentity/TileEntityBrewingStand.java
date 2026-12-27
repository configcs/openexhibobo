package net.minecraft.tileentity;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityBrewingStand extends TileEntityLockable implements ITickable, ISidedInventory {
   public static final int[] inputSlots = new int[]{3};
   public static final int[] outputSlots = new int[]{0, 1, 2};
   public ItemStack[] brewingItemStacks = new ItemStack[4];
   public int brewTime;
   public boolean[] filledSlots;
   public Item ingredientID;
   public String customName;
   public static final long b = 2345703715924607376L;

   public String getName() {
      return this.hasCustomName() ? this.customName : "container.brewing";
   }

   public boolean hasCustomName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setName(String var1) {
      this.customName = var1;
   }

   public int getSizeInventory() {
      return this.brewingItemStacks.length;
   }

   public void update() {
      if (this.brewTime > 0) {
         --this.brewTime;
         if (this.brewTime == 0) {
            this.brewPotions();
            this.markDirty();
         } else if (!this.canBrew()) {
            this.brewTime = 0;
            this.markDirty();
         } else if (this.ingredientID != this.brewingItemStacks[3].getItem()) {
            this.brewTime = 0;
            this.markDirty();
         }
      } else if (this.canBrew()) {
         this.brewTime = (int)b;
         this.ingredientID = this.brewingItemStacks[3].getItem();
      }

      if (!this.worldObj.isRemote) {
         boolean[] var2 = this.MAlt();
         if (!Arrays.equals(var2, this.filledSlots)) {
            this.filledSlots = var2;
            IBlockState var3 = this.worldObj.getBlockState(this.getPos());
            if (!(var3.getBlock() instanceof BlockBrewingStand)) {
               return;
            }

            for(int var4 = 0; var4 < BlockBrewingStand.HAS_BOTTLE.length; ++var4) {
               var3 = var3.withProperty(BlockBrewingStand.HAS_BOTTLE[var4], var2[var4]);
            }

            this.worldObj.setBlockState(this.pos, var3, 2);
         }
      }

   }

   public boolean canBrew() {
      if (this.brewingItemStacks[3] != null && this.brewingItemStacks[3].stackSize > 0) {
         ItemStack var2 = this.brewingItemStacks[3];
         if (!var2.getItem().isPotionIngredient(var2)) {
            return false;
         } else {
            boolean var3 = false;

            for(int var4 = 0; var4 < 3; ++var4) {
               if (this.brewingItemStacks[var4] != null && this.brewingItemStacks[var4].getItem() == Items.potionitem) {
                  int var5 = this.brewingItemStacks[var4].getMetadata();
                  int var6 = this.getPotionResult(var5, var2);
                  if (!ItemPotion.isSplash(var5) && ItemPotion.isSplash(var6)) {
                     var3 = true;
                     break;
                  }

                  List var7 = Items.potionitem.getEffects(var5);
                  List var8 = Items.potionitem.getEffects(var6);
                  if ((var5 <= 0 || var7 != var8) && (var7 == null || !var7.equals(var8) && var8 != null) && var5 != var6) {
                     var3 = true;
                     break;
                  }
               }
            }

            return var3;
         }
      } else {
         return false;
      }
   }

   public void brewPotions() {
      if (this.canBrew()) {
         ItemStack var2 = this.brewingItemStacks[3];
         int var3 = 0;
         if (var3 < 3) {
            if (this.brewingItemStacks[var3] != null && this.brewingItemStacks[var3].getItem() == Items.potionitem) {
               label62: {
                  int var4 = this.brewingItemStacks[var3].getMetadata();
                  int var5 = this.getPotionResult(var4, var2);
                  List var6 = Items.potionitem.getEffects(var4);
                  List var7 = Items.potionitem.getEffects(var5);
                  if (var4 > 0 && var6 == var7 || var6 != null && (var6.equals(var7) || var7 == null)) {
                     if (ItemPotion.isSplash(var4) || !ItemPotion.isSplash(var5)) {
                        break label62;
                     }

                     this.brewingItemStacks[var3].setItemDamage(var5);
                  }

                  if (var4 != var5) {
                     this.brewingItemStacks[var3].setItemDamage(var5);
                  }
               }
            }

            ++var3;
         }

         if (var2.getItem().hasContainerItem()) {
            this.brewingItemStacks[3] = new ItemStack(var2.getItem().getContainerItem());
         }

         --this.brewingItemStacks[3].stackSize;
         if (this.brewingItemStacks[3].stackSize <= 0) {
            this.brewingItemStacks[3] = null;
         }
      }

   }

   public int getPotionResult(int var1, ItemStack var2) {
      return var2 == null ? var1 : (var2.getItem().isPotionIngredient(var2) ? PotionHelper.applyIngredient(var1, var2.getItem().getPotionEffect(var2)) : var1);
   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      NBTTagList var3 = var1.getTagList("Items", 10);
      this.brewingItemStacks = new ItemStack[this.getSizeInventory()];

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         byte var6 = var5.getByte("Slot");
         if (var6 >= 0 && var6 < this.brewingItemStacks.length) {
            this.brewingItemStacks[var6] = ItemStack.loadItemStackFromNBT(var5);
         }
      }

      this.brewTime = var1.getShort("BrewTime");
      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      var1.setShort("BrewTime", (short)this.brewTime);
      NBTTagList var3 = new NBTTagList();

      for(int var4 = 0; var4 < this.brewingItemStacks.length; ++var4) {
         if (this.brewingItemStacks[var4] != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)var4);
            this.brewingItemStacks[var4].writeToNBT(var5);
            var3.appendTag(var5);
         }
      }

      var1.setTag("Items", var3);
      if (this.hasCustomName()) {
         var1.setString("CustomName", this.customName);
      }

   }

   public ItemStack getStackInSlot(int var1) {
      return var1 >= 0 && var1 < this.brewingItemStacks.length ? this.brewingItemStacks[var1] : null;
   }

   public ItemStack decrStackSize(int var1, int var2) {
      if (var1 >= 0 && var1 < this.brewingItemStacks.length) {
         ItemStack var3 = this.brewingItemStacks[var1];
         this.brewingItemStacks[var1] = null;
         return var3;
      } else {
         return null;
      }
   }

   public ItemStack removeStackFromSlot(int var1) {
      if (var1 >= 0 && var1 < this.brewingItemStacks.length) {
         ItemStack var2 = this.brewingItemStacks[var1];
         this.brewingItemStacks[var1] = null;
         return var2;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      if (var1 >= 0 && var1 < this.brewingItemStacks.length) {
         this.brewingItemStacks[var1] = var2;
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
      return var1 == 3 ? var2.getItem().isPotionIngredient(var2) : var2.getItem() == Items.potionitem || var2.getItem() == Items.glass_bottle;
   }

   public boolean[] MAlt() {
      boolean[] var2 = new boolean[3];

      for(int var3 = 0; var3 < 3; ++var3) {
         if (this.brewingItemStacks[var3] != null) {
            var2[var3] = true;
         }
      }

      return var2;
   }

   public int[] getSlotsForFace(EnumFacing var1) {
      return var1 == EnumFacing.UP ? inputSlots : outputSlots;
   }

   public boolean canInsertItem(int var1, ItemStack var2, EnumFacing var3) {
      return this.isItemValidForSlot(var1, var2);
   }

   public boolean canExtractItem(int var1, ItemStack var2, EnumFacing var3) {
      return true;
   }

   public String getGuiID() {
      return "minecraft:brewing_stand";
   }

   public Container createContainer(InventoryPlayer var1, EntityPlayer var2) {
      return new ContainerBrewingStand(var1, this);
   }

   public int getField(int var1) {
      switch (var1) {
         case 0 -> {
            return this.brewTime;
         }
         default -> {
            return 0;
         }
      }
   }

   public void setField(int var1, int var2) {
      switch (var1) {
         case 0:
            this.brewTime = var2;
         default:
      }
   }

   public int getFieldCount() {
      return 1;
   }

   public void clear() {
      int var2 = 0;
      if (var2 < this.brewingItemStacks.length) {
         this.brewingItemStacks[var2] = null;
         ++var2;
      }

   }
}
