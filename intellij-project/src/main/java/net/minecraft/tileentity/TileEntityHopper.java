package net.minecraft.tileentity;

import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockHopper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityHopper extends TileEntityLockable implements IHopper, ITickable {
   public ItemStack[] inventory = new ItemStack[5];
   public String customName;
   public int transferCooldown = -1;

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      NBTTagList var3 = var1.getTagList("Items", 10);
      this.inventory = new ItemStack[this.getSizeInventory()];
      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

      this.transferCooldown = var1.getInteger("TransferCooldown");

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         byte var6 = var5.getByte("Slot");
         if (var6 >= 0 && var6 < this.inventory.length) {
            this.inventory[var6] = ItemStack.loadItemStackFromNBT(var5);
         }
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      NBTTagList var3 = new NBTTagList();

      for(int var4 = 0; var4 < this.inventory.length; ++var4) {
         if (this.inventory[var4] != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)var4);
            this.inventory[var4].writeToNBT(var5);
            var3.appendTag(var5);
         }
      }

      var1.setTag("Items", var3);
      var1.setInteger("TransferCooldown", this.transferCooldown);
      if (this.hasCustomName()) {
         var1.setString("CustomName", this.customName);
      }

   }

   public void markDirty() {
      super.markDirty();
   }

   public int getSizeInventory() {
      return this.inventory.length;
   }

   public ItemStack getStackInSlot(int var1) {
      return this.inventory[var1];
   }

   public ItemStack decrStackSize(int var1, int var2) {
      if (this.inventory[var1] != null) {
         if (this.inventory[var1].stackSize <= var2) {
            ItemStack var4 = this.inventory[var1];
            this.inventory[var1] = null;
            return var4;
         } else {
            ItemStack var3 = this.inventory[var1].splitStack(var2);
            if (this.inventory[var1].stackSize == 0) {
               this.inventory[var1] = null;
            }

            return var3;
         }
      } else {
         return null;
      }
   }

   public ItemStack removeStackFromSlot(int var1) {
      if (this.inventory[var1] != null) {
         ItemStack var2 = this.inventory[var1];
         this.inventory[var1] = null;
         return var2;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      this.inventory[var1] = var2;
      if (var2 != null && var2.stackSize > this.getInventoryStackLimit()) {
         var2.stackSize = this.getInventoryStackLimit();
      }

   }

   public String getName() {
      return this.hasCustomName() ? this.customName : "container.hopper";
   }

   public boolean hasCustomName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String var1) {
      this.customName = var1;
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

   public void update() {
      if (this.worldObj != null && !this.worldObj.isRemote) {
         --this.transferCooldown;
         if (!this.isOnTransferCooldown()) {
            this.setTransferCooldown(0);
            this.updateHopper();
         }
      }

   }

   public boolean updateHopper() {
      if (this.worldObj != null && !this.worldObj.isRemote) {
         if (!this.isOnTransferCooldown() && BlockHopper.isEnabled(this.getBlockMetadata())) {
            boolean var1 = false;
            if (!this.i()) {
               var1 = this.transferItemsOut();
            }

            if (!this.isFull()) {
               var1 = captureDroppedItems(this) || var1;
            }

            if (var1) {
               this.setTransferCooldown(8);
               this.markDirty();
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean i() {
      ItemStack[] var2 = this.inventory;
      int var3 = var2.length;
      int var4 = 0;
      if (var4 < var3) {
         ItemStack var5 = var2[var4];
         if (var5 != null) {
            return false;
         }

         ++var4;
      }

      return true;
   }

   public boolean isFull() {
      for(ItemStack var5 : this.inventory) {
         if (var5 == null || var5.stackSize != var5.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   public boolean transferItemsOut() {
      IInventory var2 = this.getInventoryForHopperTransfer();
      if (var2 == null) {
         return false;
      } else {
         EnumFacing var3 = BlockHopper.getFacing(this.getBlockMetadata()).getOpposite();
         if (this.isInventoryFull(var2, var3)) {
            return false;
         } else {
            for(int var4 = 0; var4 < this.getSizeInventory(); ++var4) {
               if (this.getStackInSlot(var4) != null) {
                  ItemStack var5 = this.getStackInSlot(var4).copy();
                  ItemStack var6 = putStackInInventoryAllSlots(var2, this.decrStackSize(var4, 1), var3);
                  if (var6 == null || var6.stackSize == 0) {
                     var2.markDirty();
                     return true;
                  }

                  this.setInventorySlotContents(var4, var5);
               }
            }

            return false;
         }
      }
   }

   public boolean isInventoryFull(IInventory var1, EnumFacing var2) {
      if (var1 instanceof ISidedInventory var8) {
         int[] var9 = var8.getSlotsForFace(var2);

         for(int var10 = 0; var10 < var9.length; ++var10) {
            ItemStack var7 = var8.getStackInSlot(var9[var10]);
            if (var7 == null || var7.stackSize != var7.getMaxStackSize()) {
               return false;
            }
         }
      } else {
         int var4 = var1.getSizeInventory();

         for(int var5 = 0; var5 < var4; ++var5) {
            ItemStack var6 = var1.getStackInSlot(var5);
            if (var6 == null || var6.stackSize != var6.getMaxStackSize()) {
               return false;
            }
         }
      }

      return true;
   }

   public static boolean isInventoryEmpty(IInventory var0, EnumFacing var1) {
      if (var0 instanceof ISidedInventory var3) {
         int[] var4 = var3.getSlotsForFace(var1);
         int var5 = 0;
         if (var5 < var4.length) {
            if (var3.getStackInSlot(var4[var5]) != null) {
               return false;
            }

            ++var5;
         }
      }

      int var6 = var0.getSizeInventory();
      int var7 = 0;
      if (var7 < var6) {
         if (var0.getStackInSlot(var7) != null) {
            return false;
         }

         ++var7;
      }

      return true;
   }

   public static boolean captureDroppedItems(IHopper var0) {
      IInventory var2 = getHopperInventory(var0);
      if (var2 != null) {
         EnumFacing var3 = EnumFacing.DOWN;
         if (isInventoryEmpty(var2, var3)) {
            return false;
         }

         if (var2 instanceof ISidedInventory) {
            ISidedInventory var4 = (ISidedInventory)var2;
            int[] var5 = var4.getSlotsForFace(var3);
            int var6 = 0;
            if (var6 < var5.length) {
               if (pullItemFromSlot(var0, var2, var5[var6], var3)) {
                  return true;
               }

               ++var6;
            }
         }

         int var8 = var2.getSizeInventory();
         int var10 = 0;
         if (var10 < var8) {
            if (pullItemFromSlot(var0, var2, var10, var3)) {
               return true;
            }

            ++var10;
         }
      }

      Iterator var7 = k(var0.getWorld(), var0.V(), var0.getYPos() + (double)1.0F, var0.o()).iterator();
      if (var7.hasNext()) {
         EntityItem var9 = (EntityItem)var7.next();
         if (putDropInInventoryAllSlots(var0, var9)) {
            return true;
         }
      }

      return false;
   }

   public static boolean pullItemFromSlot(IHopper var0, IInventory var1, int var2, EnumFacing var3) {
      ItemStack var4 = var1.getStackInSlot(var2);
      if (var4 != null && canExtractItemFromSlot(var1, var4, var2, var3)) {
         ItemStack var5 = var4.copy();
         ItemStack var6 = putStackInInventoryAllSlots(var0, var1.decrStackSize(var2, 1), (EnumFacing)null);
         if (var6 == null || var6.stackSize == 0) {
            var1.markDirty();
            return true;
         }

         var1.setInventorySlotContents(var2, var5);
      }

      return false;
   }

   public static boolean putDropInInventoryAllSlots(IInventory var0, EntityItem var1) {
      boolean var3 = false;
      if (var1 == null) {
         return false;
      } else {
         ItemStack var4 = var1.getEntityItem().copy();
         ItemStack var5 = putStackInInventoryAllSlots(var0, var4, (EnumFacing)null);
         if (var5 != null && var5.stackSize != 0) {
            var1.setEntityItemStack(var5);
         } else {
            var3 = true;
            var1.setDead();
         }

         return var3;
      }
   }

   public static ItemStack putStackInInventoryAllSlots(IInventory var0, ItemStack var1, EnumFacing var2) {
      if (var0 instanceof ISidedInventory var4 && var2 != null) {
         int[] var5 = var4.getSlotsForFace(var2);
         int var6 = 0;
         if (var6 < var5.length && var1 != null && var1.stackSize > 0) {
            var1 = insertStack(var0, var1, var5[var6], var2);
            ++var6;
         }
      }

      int var7 = var0.getSizeInventory();
      int var8 = 0;
      if (var8 < var7 && var1 != null && var1.stackSize > 0) {
         var1 = insertStack(var0, var1, var8, var2);
         ++var8;
      }

      if (var1 != null && var1.stackSize == 0) {
         var1 = null;
      }

      return var1;
   }

   public static boolean canInsertItemInSlot(IInventory var0, ItemStack var1, int var2, EnumFacing var3) {
      return !var0.isItemValidForSlot(var2, var1) ? false : !(var0 instanceof ISidedInventory) || ((ISidedInventory)var0).canInsertItem(var2, var1, var3);
   }

   public static boolean canExtractItemFromSlot(IInventory var0, ItemStack var1, int var2, EnumFacing var3) {
      return !(var0 instanceof ISidedInventory) || ((ISidedInventory)var0).canExtractItem(var2, var1, var3);
   }

   public static ItemStack insertStack(IInventory var0, ItemStack var1, int var2, EnumFacing var3) {
      ItemStack var4 = var0.getStackInSlot(var2);
      if (canInsertItemInSlot(var0, var1, var2, var3)) {
         boolean var5 = false;
         if (var4 == null) {
            var0.setInventorySlotContents(var2, var1);
            var1 = null;
            var5 = true;
         } else if (canCombine(var4, var1)) {
            int var6 = var1.getMaxStackSize() - var4.stackSize;
            int var7 = Math.min(var1.stackSize, var6);
            var1.stackSize -= var7;
            var4.stackSize += var7;
            var5 = var7 > 0;
         }

         if (var5) {
            if (var0 instanceof TileEntityHopper) {
               TileEntityHopper var8 = (TileEntityHopper)var0;
               if (var8.mayTransfer()) {
                  var8.setTransferCooldown(8);
               }

               var0.markDirty();
            }

            var0.markDirty();
         }
      }

      return var1;
   }

   public IInventory getInventoryForHopperTransfer() {
      EnumFacing var1 = BlockHopper.getFacing(this.getBlockMetadata());
      return getInventoryAtPosition(this.getWorld(), (double)(this.pos.getX() + var1.G()), (double)(this.pos.getY() + var1.W()), (double)(this.pos.getZ() + var1.m()));
   }

   public static IInventory getHopperInventory(IHopper var0) {
      return getInventoryAtPosition(var0.getWorld(), var0.V(), var0.getYPos() + (double)1.0F, var0.o());
   }

   public static List k(World var0, double var1, double var3, double var5) {
      return var0.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(var1 - (double)0.5F, var3 - (double)0.5F, var5 - (double)0.5F, var1 + (double)0.5F, var3 + (double)0.5F, var5 + (double)0.5F), EntitySelectors.selectAnything);
   }

   public static IInventory getInventoryAtPosition(World var0, double var1, double var3, double var5) {
      Object var7 = null;
      int var8 = MathHelper.floorDouble(var1);
      int var9 = MathHelper.floorDouble(var3);
      int var10 = MathHelper.floorDouble(var5);
      BlockPos var11 = new BlockPos(var8, var9, var10);
      Block var12 = var0.getBlockState(var11).getBlock();
      if (var12.F()) {
         TileEntity var13 = var0.getTileEntity(var11);
         if (var13 instanceof IInventory) {
            var7 = (IInventory)var13;
            if (var7 instanceof TileEntityChest && var12 instanceof BlockChest) {
               var7 = ((BlockChest)var12).getLockableContainer(var0, var11);
            }
         }
      }

      if (var7 == null) {
         List var14 = var0.getEntitiesInAABBexcluding((Entity)null, new AxisAlignedBB(var1 - (double)0.5F, var3 - (double)0.5F, var5 - (double)0.5F, var1 + (double)0.5F, var3 + (double)0.5F, var5 + (double)0.5F), EntitySelectors.selectInventories);
         if (var14.size() > 0) {
            var7 = (IInventory)var14.get(var0.rand.nextInt(var14.size()));
         }
      }

      return (IInventory)var7;
   }

   public static boolean canCombine(ItemStack var0, ItemStack var1) {
      return var0.getItem() != var1.getItem() ? false : (var0.getMetadata() != var1.getMetadata() ? false : (var0.stackSize > var0.getMaxStackSize() ? false : ItemStack.areItemStackTagsEqual(var0, var1)));
   }

   public double V() {
      return (double)this.pos.getX() + (double)0.5F;
   }

   public double getYPos() {
      return (double)this.pos.getY() + (double)0.5F;
   }

   public double o() {
      return (double)this.pos.getZ() + (double)0.5F;
   }

   public void setTransferCooldown(int var1) {
      this.transferCooldown = var1;
   }

   public boolean isOnTransferCooldown() {
      return this.transferCooldown > 0;
   }

   public boolean mayTransfer() {
      return this.transferCooldown <= 1;
   }

   public String getGuiID() {
      return "minecraft:hopper";
   }

   public Container createContainer(InventoryPlayer var1, EntityPlayer var2) {
      return new ContainerHopper(var1, this, var2);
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
      if (var2 < this.inventory.length) {
         this.inventory[var2] = null;
         ++var2;
      }

   }
}
