package net.minecraft.inventory;

import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ContainerEnchantment extends Container {
   public IInventory tableInventory;
   public World worldPointer;
   public BlockPos position;
   public Random rand;
   public int xpSeed;
   public int[] enchantLevels;
   public int[] enchantmentIds;
   public static final String a = "Enchant";

   public ContainerEnchantment(InventoryPlayer var1, World var2) {
      this(var1, var2, BlockPos.ORIGIN);
   }

   public ContainerEnchantment(InventoryPlayer var1, World var2, BlockPos var3) {
      this.tableInventory = new ContainerEnchantment$1(this, "Enchant", true, 2);
      this.rand = new Random();
      this.enchantLevels = new int[3];
      this.enchantmentIds = new int[]{-1, -1, -1};
      this.worldPointer = var2;
      this.position = var3;
      this.xpSeed = var1.player.getXPSeed();
      this.addSlotToContainer(new ContainerEnchantment$2(this, this.tableInventory, 0, 15, 47));
      this.addSlotToContainer(new ContainerEnchantment$3(this, this.tableInventory, 1, 35, 47));

      for(int var5 = 0; var5 < 3; ++var5) {
         for(int var6 = 0; var6 < 9; ++var6) {
            this.addSlotToContainer(new Slot(var1, var6 + var5 * 9 + 9, 8 + var6 * 18, 84 + var5 * 18));
         }
      }

      for(int var7 = 0; var7 < 9; ++var7) {
         this.addSlotToContainer(new Slot(var1, var7, 8 + var7 * 18, 142));
      }

   }

   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
      var1.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
      var1.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
      var1.sendProgressBarUpdate(this, 3, this.xpSeed & -16);
      var1.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
      var1.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
      var1.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
   }

   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for(int var2 = 0; var2 < this.crafters.size(); ++var2) {
         ICrafting var3 = (ICrafting)this.crafters.get(var2);
         var3.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
         var3.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
         var3.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
         var3.sendProgressBarUpdate(this, 3, this.xpSeed & -16);
         var3.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
         var3.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
         var3.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
      }

   }

   public void updateProgressBar(int var1, int var2) {
      if (var1 >= 0 && var1 <= 2) {
         this.enchantLevels[var1] = var2;
      } else if (var1 == 3) {
         this.xpSeed = var2;
      } else if (var1 >= 4 && var1 <= 6) {
         this.enchantmentIds[var1 - 4] = var2;
      } else {
         super.updateProgressBar(var1, var2);
      }

   }

   public void onCraftMatrixChanged(IInventory var1) {
      if (var1 == this.tableInventory) {
         ItemStack var3 = var1.getStackInSlot(0);
         if (var3 != null && var3.isItemEnchantable()) {
            if (!this.worldPointer.isRemote) {
               int var8 = 0;

               for(int var5 = -1; var5 <= 1; ++var5) {
                  for(int var6 = -1; var6 <= 1; ++var6) {
                     if ((var5 != 0 || var6 != 0) && this.worldPointer.isAirBlock(this.position.add(var6, 0, var5)) && this.worldPointer.isAirBlock(this.position.add(var6, 1, var5))) {
                        if (this.worldPointer.getBlockState(this.position.add(var6 * 2, 0, var5 * 2)).getBlock() == Blocks.bookshelf) {
                           ++var8;
                        }

                        if (this.worldPointer.getBlockState(this.position.add(var6 * 2, 1, var5 * 2)).getBlock() == Blocks.bookshelf) {
                           ++var8;
                        }

                        if (var6 != 0 && var5 != 0) {
                           if (this.worldPointer.getBlockState(this.position.add(var6 * 2, 0, var5)).getBlock() == Blocks.bookshelf) {
                              ++var8;
                           }

                           if (this.worldPointer.getBlockState(this.position.add(var6 * 2, 1, var5)).getBlock() == Blocks.bookshelf) {
                              ++var8;
                           }

                           if (this.worldPointer.getBlockState(this.position.add(var6, 0, var5 * 2)).getBlock() == Blocks.bookshelf) {
                              ++var8;
                           }

                           if (this.worldPointer.getBlockState(this.position.add(var6, 1, var5 * 2)).getBlock() == Blocks.bookshelf) {
                              ++var8;
                           }
                        }
                     }
                  }
               }

               this.rand.setSeed((long)this.xpSeed);

               for(int var9 = 0; var9 < 3; ++var9) {
                  this.enchantLevels[var9] = EnchantmentHelper.calcItemStackEnchantability(this.rand, var9, var8, var3);
                  this.enchantmentIds[var9] = -1;
                  if (this.enchantLevels[var9] < var9 + 1) {
                     this.enchantLevels[var9] = 0;
                  }
               }

               for(int var10 = 0; var10 < 3; ++var10) {
                  if (this.enchantLevels[var10] > 0) {
                     List var11 = this.q(var3, var10, this.enchantLevels[var10]);
                     if (var11 != null && !var11.isEmpty()) {
                        EnchantmentData var7 = (EnchantmentData)var11.get(this.rand.nextInt(var11.size()));
                        this.enchantmentIds[var10] = var7.enchantmentobj.effectId | var7.enchantmentLevel << 8;
                     }
                  }
               }

               this.detectAndSendChanges();
            }
         } else {
            for(int var4 = 0; var4 < 3; ++var4) {
               this.enchantLevels[var4] = 0;
               this.enchantmentIds[var4] = -1;
            }
         }
      }

   }

   public boolean enchantItem(EntityPlayer var1, int var2) {
      ItemStack var4 = this.tableInventory.getStackInSlot(0);
      ItemStack var5 = this.tableInventory.getStackInSlot(1);
      int var6 = var2 + 1;
      if ((var5 == null || var5.stackSize < var6) && !var1.capabilities.isCreativeMode) {
         return false;
      } else if (this.enchantLevels[var2] > 0 && var4 != null && (var1.experienceLevel >= var6 && var1.experienceLevel >= this.enchantLevels[var2] || var1.capabilities.isCreativeMode)) {
         if (!this.worldPointer.isRemote) {
            List var7 = this.q(var4, var2, this.enchantLevels[var2]);
            boolean var8 = var4.getItem() == Items.book;
            if (var7 != null) {
               var1.removeExperienceLevel(var6);
               if (var8) {
                  var4.setItem(Items.enchanted_book);
               }

               for(int var9 = 0; var9 < var7.size(); ++var9) {
                  EnchantmentData var10 = (EnchantmentData)var7.get(var9);
                  if (var8) {
                     Items.enchanted_book.addEnchantment(var4, var10);
                  } else {
                     var4.addEnchantment(var10.enchantmentobj, var10.enchantmentLevel);
                  }
               }

               if (!var1.capabilities.isCreativeMode) {
                  var5.stackSize -= var6;
                  if (var5.stackSize <= 0) {
                     this.tableInventory.setInventorySlotContents(1, (ItemStack)null);
                  }
               }

               var1.triggerAchievement(StatList.E);
               this.tableInventory.markDirty();
               this.xpSeed = var1.getXPSeed();
               this.onCraftMatrixChanged(this.tableInventory);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public List q(ItemStack var1, int var2, int var3) {
      this.rand.setSeed((long)(this.xpSeed + var2));
      List var4 = EnchantmentHelper.buildEnchantmentList(this.rand, var1, var3);
      if (var1.getItem() == Items.book && var4 != null && var4.size() > 1) {
         var4.remove(this.rand.nextInt(var4.size()));
      }

      return var4;
   }

   public int getLapisAmount() {
      ItemStack var1 = this.tableInventory.getStackInSlot(1);
      return var1 == null ? 0 : var1.stackSize;
   }

   public void onContainerClosed(EntityPlayer var1) {
      super.onContainerClosed(var1);
      if (!this.worldPointer.isRemote) {
         for(int var3 = 0; var3 < this.tableInventory.getSizeInventory(); ++var3) {
            ItemStack var4 = this.tableInventory.removeStackFromSlot(var3);
            if (var4 != null) {
               var1.dropPlayerItemWithRandomChoice(var4, false);
            }
         }
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.worldPointer.getBlockState(this.position).getBlock() != Blocks.enchanting_table ? false : var1.getDistanceSq((double)this.position.getX() + (double)0.5F, (double)this.position.getY() + (double)0.5F, (double)this.position.getZ() + (double)0.5F) <= (double)64.0F;
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 == 0) {
            if (!this.mergeItemStack(var6, 2, 38, true)) {
               return null;
            }
         } else if (var2 == 1) {
            if (!this.mergeItemStack(var6, 2, 38, true)) {
               return null;
            }
         } else if (var6.getItem() == Items.dye && EnumDyeColor.byDyeDamage(var6.getMetadata()) == EnumDyeColor.BLUE) {
            if (!this.mergeItemStack(var6, 1, 2, true)) {
               return null;
            }
         } else {
            if (((Slot)this.inventorySlots.get(0)).getHasStack() || !((Slot)this.inventorySlots.get(0)).isItemValid(var6)) {
               return null;
            }

            if (var6.hasTagCompound() && var6.stackSize == 1) {
               ((Slot)this.inventorySlots.get(0)).putStack(var6.copy());
               var6.stackSize = 0;
            } else if (var6.stackSize >= 1) {
               ((Slot)this.inventorySlots.get(0)).putStack(new ItemStack(var6.getItem(), 1, var6.getMetadata()));
               --var6.stackSize;
            }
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
