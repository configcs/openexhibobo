package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityChest extends TileEntityLockable implements ITickable, IInventory {
   public boolean G;
   public ItemStack[] chestContents = new ItemStack[27];
   public boolean adjacentChestChecked;
   public TileEntityChest adjacentChestZNeg;
   public TileEntityChest adjacentChestXPos;
   public TileEntityChest adjacentChestXNeg;
   public TileEntityChest adjacentChestZPos;
   public float lidAngle;
   public float q;
   public int numPlayersUsing;
   public int ticksSinceSync;
   public int cachedChestType;
   public String customName;

   public TileEntityChest() {
      this.cachedChestType = -1;
   }

   public TileEntityChest(int var1) {
      this.cachedChestType = var1;
   }

   @Override
   public int getSizeInventory() {
      return 27;
   }

   @Override
   public ItemStack getStackInSlot(int var1) {
      return this.chestContents[var1];
   }

   @Override
   public ItemStack decrStackSize(int var1, int var2) {
      if (this.chestContents[var1] != null) {
         if (this.chestContents[var1].stackSize <= var2) {
            ItemStack var4 = this.chestContents[var1];
            this.chestContents[var1] = null;
            this.markDirty();
            return var4;
         }

         ItemStack var3 = this.chestContents[var1].splitStack(var2);
         if (this.chestContents[var1].stackSize == 0) {
            this.chestContents[var1] = null;
         }

         this.markDirty();
         return var3;
      } else {
         return null;
      }
   }

   @Override
   public ItemStack removeStackFromSlot(int var1) {
      if (this.chestContents[var1] != null) {
         ItemStack var2 = this.chestContents[var1];
         this.chestContents[var1] = null;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int var1, ItemStack var2) {
      this.chestContents[var1] = var2;
      if (var2 != null && var2.stackSize > this.getInventoryStackLimit()) {
         var2.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.customName : "container.chest";
   }

   @Override
   public boolean hasCustomName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String var1) {
      this.customName = var1;
   }

   @Override
   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      NBTTagList var3 = var1.getTagList("Items", 10);
      this.chestContents = new ItemStack[this.getSizeInventory()];
      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

      for (int var4 = 0; var4 < var3.tagCount(); var4++) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         int var6 = var5.getByte("Slot") & 255;
         if (var6 >= 0 && var6 < this.chestContents.length) {
            this.chestContents[var6] = ItemStack.loadItemStackFromNBT(var5);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      NBTTagList var3 = new NBTTagList();

      for (int var4 = 0; var4 < this.chestContents.length; var4++) {
         if (this.chestContents[var4] != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)var4);
            this.chestContents[var4].writeToNBT(var5);
            var3.appendTag(var5);
         }
      }

      var1.setTag("Items", var3);
      if (this.hasCustomName()) {
         var1.setString("CustomName", this.customName);
      }
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer var1) {
      return this.worldObj.getTileEntity(this.pos) != this
         ? false
         : var1.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public void updateContainingBlockInfo() {
      super.updateContainingBlockInfo();
      this.adjacentChestChecked = false;
   }

   public void E(TileEntityChest var1, EnumFacing var2) {
      if (var1.isInvalid()) {
         this.adjacentChestChecked = false;
      }

      if (this.adjacentChestChecked) {
         switch (TileEntityChest$1.$SwitchMap$net$minecraft$util$EnumFacing[var2.ordinal()]) {
            case 1:
               if (this.adjacentChestZNeg == var1) {
                  break;
               }

               this.adjacentChestChecked = false;
            case 2:
               if (this.adjacentChestZPos == var1) {
                  break;
               }

               this.adjacentChestChecked = false;
            case 3:
               if (this.adjacentChestXPos == var1) {
                  break;
               }

               this.adjacentChestChecked = false;
            case 4:
               if (this.adjacentChestXNeg != var1) {
                  this.adjacentChestChecked = false;
               }
         }
      }
   }

   public void checkForAdjacentChests() {
      if (!this.adjacentChestChecked) {
         this.adjacentChestChecked = true;
         this.adjacentChestXNeg = this.getAdjacentChest(EnumFacing.WEST);
         this.adjacentChestXPos = this.getAdjacentChest(EnumFacing.EAST);
         this.adjacentChestZNeg = this.getAdjacentChest(EnumFacing.NORTH);
         this.adjacentChestZPos = this.getAdjacentChest(EnumFacing.SOUTH);
      }
   }

   public TileEntityChest getAdjacentChest(EnumFacing var1) {
      BlockPos var2 = this.pos.offset(var1);
      if (this.isChestAt(var2) && this.worldObj.getTileEntity(var2) instanceof TileEntityChest var4) {
         var4.E(this, var1.getOpposite());
         return var4;
      } else {
         return null;
      }
   }

   public boolean isChestAt(BlockPos var1) {
      if (this.worldObj == null) {
         return false;
      }

      Block var2 = this.worldObj.getBlockState(var1).getBlock();
      return var2 instanceof BlockChest && ((BlockChest)var2).chestType == this.getChestType();
   }

   @Override
   public void update() {
      this.checkForAdjacentChests();
      int var2 = this.pos.getX();
      int var3 = this.pos.getY();
      int var4 = this.pos.getZ();
      this.ticksSinceSync++;
      if (!this.worldObj.isRemote && this.numPlayersUsing != 0 && (this.ticksSinceSync + var2 + var3 + var4) % 200 == 0) {
         this.numPlayersUsing = 0;
         float var5 = 5.0F;

         for (EntityPlayer var7 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(var2 - var5, var3 - var5, var4 - var5, var2 + 1 + var5, var3 + 1 + var5, var4 + 1 + var5)))) {
            if (var7.openContainer instanceof ContainerChest) {
               IInventory var8 = ((ContainerChest)var7.openContainer).getLowerChestInventory();
               if (var8 == this || var8 instanceof InventoryLargeChest && ((InventoryLargeChest)var8).isPartOfLargeChest(this)) {
                  this.numPlayersUsing++;
               }
            }
         }
      }

      this.q = this.lidAngle;
      float var12 = 0.1F;
      if (this.numPlayersUsing > 0 && this.lidAngle == 0.0F && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
         double var13 = var2 + 0.5;
         double var16 = var4 + 0.5;
         if (this.adjacentChestZPos != null) {
            var16 += 0.5;
         }

         if (this.adjacentChestXPos != null) {
            var13 += 0.5;
         }

         this.worldObj.playSoundEffect(var13, var3 + 0.5, var16, "random.chestopen", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
      }

      if (this.numPlayersUsing == 0 && this.lidAngle > 0.0F || this.numPlayersUsing > 0 && this.lidAngle < 1.0F) {
         float var14 = this.lidAngle;
         if (this.numPlayersUsing > 0) {
            this.lidAngle += var12;
         } else {
            this.lidAngle -= var12;
         }

         if (this.lidAngle > 1.0F) {
            this.lidAngle = 1.0F;
         }

         float var15 = 0.5F;
         if (this.lidAngle < var15 && var14 >= var15 && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
            double var17 = var2 + 0.5;
            double var10 = var4 + 0.5;
            if (this.adjacentChestZPos != null) {
               var10 += 0.5;
            }

            if (this.adjacentChestXPos != null) {
               var17 += 0.5;
            }

            this.worldObj.playSoundEffect(var17, var3 + 0.5, var10, "random.chestclosed", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
         }

         if (this.lidAngle < 0.0F) {
            this.lidAngle = 0.0F;
         }
      }
   }

   @Override
   public boolean receiveClientEvent(int var1, int var2) {
      if (var1 == 1) {
         this.numPlayersUsing = var2;
         return true;
      } else {
         return super.receiveClientEvent(var1, var2);
      }
   }

   @Override
   public void E(EntityPlayer var1) {
      if (!var1.isSpectator()) {
         if (this.numPlayersUsing < 0) {
            this.numPlayersUsing = 0;
         }

         this.numPlayersUsing++;
         this.worldObj.addBlockEvent(this.pos, this.getBlockType(), 1, this.numPlayersUsing);
         this.worldObj.notifyNeighborsOfStateChange(this.pos, this.getBlockType());
         this.worldObj.notifyNeighborsOfStateChange(this.pos.down(), this.getBlockType());
      }
   }

   @Override
   public void closeInventory(EntityPlayer var1) {
      if (!var1.isSpectator() && this.getBlockType() instanceof BlockChest) {
         this.numPlayersUsing--;
         this.worldObj.addBlockEvent(this.pos, this.getBlockType(), 1, this.numPlayersUsing);
         this.worldObj.notifyNeighborsOfStateChange(this.pos, this.getBlockType());
         this.worldObj.notifyNeighborsOfStateChange(this.pos.down(), this.getBlockType());
      }
   }

   @Override
   public boolean isItemValidForSlot(int var1, ItemStack var2) {
      return true;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      this.updateContainingBlockInfo();
      this.checkForAdjacentChests();
   }

   public int getChestType() {
      if (this.cachedChestType == -1) {
         if (this.worldObj == null || !(this.getBlockType() instanceof BlockChest)) {
            return 0;
         }

         this.cachedChestType = ((BlockChest)this.getBlockType()).chestType;
      }

      return this.cachedChestType;
   }

   @Override
   public String getGuiID() {
      return "minecraft:chest";
   }

   @Override
   public Container createContainer(InventoryPlayer var1, EntityPlayer var2) {
      return new ContainerChest(var1, this, var2);
   }

   @Override
   public int getField(int var1) {
      return 0;
   }

   @Override
   public void setField(int var1, int var2) {
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void clear() {
      int var2 = 0;
      if (var2 < this.chestContents.length) {
         this.chestContents[var2] = null;
         var2++;
      }
   }
}
