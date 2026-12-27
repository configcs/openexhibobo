package net.minecraft.inventory;

import java.util.Map;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ContainerRepair extends Container {
   public static final Logger logger = LogManager.getLogger();
   public IInventory outputSlot;
   public IInventory inputSlots;
   public World theWorld;
   public BlockPos selfPosition;
   public int maximumCost;
   public int materialCost;
   public String repairedItemName;
   public final EntityPlayer thePlayer;
   public static final String a = "Repair";
   public static final long b = 1350481775360475175L;

   public ContainerRepair(InventoryPlayer var1, World var2, EntityPlayer var3) {
      this(var1, var2, BlockPos.ORIGIN, var3);
   }

   public ContainerRepair(InventoryPlayer var1, World var2, BlockPos var3, EntityPlayer var4) {
      this.outputSlot = new InventoryCraftResult();
      this.inputSlots = new ContainerRepair$1(this, "Repair", true, 2);
      this.selfPosition = var3;
      this.theWorld = var2;
      this.thePlayer = var4;
      this.addSlotToContainer(new Slot(this.inputSlots, 0, 27, 47));
      this.addSlotToContainer(new Slot(this.inputSlots, 1, 76, 47));
      this.addSlotToContainer(new ContainerRepair$2(this, this.outputSlot, 2, 134, 47, var2, var3));

      for(int var6 = 0; var6 < 3; ++var6) {
         for(int var7 = 0; var7 < 9; ++var7) {
            this.addSlotToContainer(new Slot(var1, var7 + var6 * 9 + 9, 8 + var7 * 18, 84 + var6 * 18));
         }
      }

      for(int var8 = 0; var8 < 9; ++var8) {
         this.addSlotToContainer(new Slot(var1, var8, 8 + var8 * 18, 142));
      }

   }

   public void onCraftMatrixChanged(IInventory var1) {
      super.onCraftMatrixChanged(var1);
      if (var1 == this.inputSlots) {
         this.updateRepairOutput();
      }

   }

   public void updateRepairOutput() {
      boolean var2 = false;
      boolean var3 = true;
      boolean var4 = true;
      boolean var5 = true;
      boolean var6 = true;
      boolean var7 = true;
      boolean var8 = true;
      ItemStack var9 = this.inputSlots.getStackInSlot(0);
      this.maximumCost = 1;
      int var10 = 0;
      int var11 = 0;
      byte var12 = 0;
      if (var9 == null) {
         this.outputSlot.setInventorySlotContents(0, (ItemStack)null);
         this.maximumCost = 0;
      } else {
         ItemStack var13 = var9.copy();
         ItemStack var14 = this.inputSlots.getStackInSlot(1);
         Map var15 = EnchantmentHelper.getEnchantments(var13);
         boolean var16 = false;
         var11 = var11 + var9.getRepairCost() + (var14 == null ? 0 : var14.getRepairCost());
         this.materialCost = 0;
         if (var14 != null) {
            var16 = var14.getItem() == Items.enchanted_book && Items.enchanted_book.getEnchantments(var14).tagCount() > 0;
            if (var13.isItemStackDamageable() && var13.getItem().getIsRepairable(var9, var14)) {
               int var30 = Math.min(var13.getItemDamage(), var13.getMaxDamage() / 4);
               if (var30 <= 0) {
                  this.outputSlot.setInventorySlotContents(0, (ItemStack)null);
                  this.maximumCost = 0;
                  return;
               }

               int var34;
               for(var34 = 0; var30 > 0 && var34 < var14.stackSize; ++var34) {
                  int var36 = var13.getItemDamage() - var30;
                  var13.setItemDamage(var36);
                  ++var10;
                  var30 = Math.min(var13.getItemDamage(), var13.getMaxDamage() / 4);
               }

               this.materialCost = var34;
            } else {
               if (!var16 && (var13.getItem() != var14.getItem() || !var13.isItemStackDamageable())) {
                  this.outputSlot.setInventorySlotContents(0, (ItemStack)null);
                  this.maximumCost = 0;
                  return;
               }

               if (var13.isItemStackDamageable() && !var16) {
                  int var17 = var9.getMaxDamage() - var9.getItemDamage();
                  int var18 = var14.getMaxDamage() - var14.getItemDamage();
                  int var19 = var18 + var13.getMaxDamage() * 12 / 100;
                  int var20 = var17 + var19;
                  int var21 = var13.getMaxDamage() - var20;
                  if (var21 < 0) {
                     var21 = 0;
                  }

                  if (var21 < var13.getMetadata()) {
                     var13.setItemDamage(var21);
                     var10 += 2;
                  }
               }

               Map var29 = EnchantmentHelper.getEnchantments(var14);

               for(int var35 : client.util.DecompilerRuntime.<Integer>asIterable(var29.keySet())) {
                  Enchantment var37 = Enchantment.getEnchantmentById(var35);
                  if (var37 != null) {
                     int var38 = var15.containsKey(var35) ? (Integer)var15.get(var35) : 0;
                     int var22 = (Integer)var29.get(var35);
                     int var23;
                     if (var38 == var22) {
                        ++var22;
                        var23 = var22;
                     } else {
                        var23 = Math.max(var22, var38);
                     }

                     var22 = var23;
                     boolean var24 = var37.canApply(var9);
                     if (this.thePlayer.capabilities.isCreativeMode || var9.getItem() == Items.enchanted_book) {
                        var24 = true;
                     }

                     for(int var26 : client.util.DecompilerRuntime.<Integer>asIterable(var15.keySet())) {
                        if (var26 != var35 && !var37.canApplyTogether(Enchantment.getEnchantmentById(var26))) {
                           var24 = false;
                           ++var10;
                        }
                     }

                     if (var24) {
                        if (var23 > var37.getMaxLevel()) {
                           var22 = var37.getMaxLevel();
                        }

                        var15.put(var35, var22);
                        int var41 = 0;
                        switch (var37.getWeight()) {
                           case 1:
                              var41 = 8;
                              break;
                           case 2:
                              var41 = 4;
                           case 3:
                           case 4:
                           case 6:
                           case 7:
                           case 8:
                           case 9:
                           default:
                              break;
                           case 5:
                              var41 = 2;
                              break;
                           case 10:
                              var41 = 1;
                        }

                        if (var16) {
                           var41 = Math.max(1, var41 / 2);
                        }

                        var10 += var41 * var22;
                     }
                  }
               }
            }
         }

         if (StringUtils.isBlank(this.repairedItemName)) {
            if (var9.hasDisplayName()) {
               var12 = 1;
               var10 += var12;
               var13.clearCustomName();
            }
         } else if (!this.repairedItemName.equals(var9.getDisplayName())) {
            var12 = 1;
            var10 += var12;
            var13.setStackDisplayName(this.repairedItemName);
         }

         this.maximumCost = var11 + var10;
         if (var10 <= 0) {
            var13 = null;
         }

         if (var12 == var10 && var12 > 0 && this.maximumCost >= 40) {
            this.maximumCost = (int)b;
         }

         if (this.maximumCost >= 40 && !this.thePlayer.capabilities.isCreativeMode) {
            var13 = null;
         }

         if (var13 != null) {
            int var31 = var13.getRepairCost();
            if (var14 != null && var31 < var14.getRepairCost()) {
               var31 = var14.getRepairCost();
            }

            var31 = var31 * 2 + 1;
            var13.setRepairCost(var31);
            EnchantmentHelper.setEnchantments(var15, var13);
         }

         this.outputSlot.setInventorySlotContents(0, var13);
         this.detectAndSendChanges();
      }

   }

   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendProgressBarUpdate(this, 0, this.maximumCost);
   }

   public void updateProgressBar(int var1, int var2) {
      if (var1 == 0) {
         this.maximumCost = var2;
      }

   }

   public void onContainerClosed(EntityPlayer var1) {
      super.onContainerClosed(var1);
      if (!this.theWorld.isRemote) {
         for(int var3 = 0; var3 < this.inputSlots.getSizeInventory(); ++var3) {
            ItemStack var4 = this.inputSlots.removeStackFromSlot(var3);
            if (var4 != null) {
               var1.dropPlayerItemWithRandomChoice(var4, false);
            }
         }
      }

   }

   public boolean canInteractWith(EntityPlayer var1) {
      return this.theWorld.getBlockState(this.selfPosition).getBlock() != Blocks.anvil ? false : var1.getDistanceSq((double)this.selfPosition.getX() + (double)0.5F, (double)this.selfPosition.getY() + (double)0.5F, (double)this.selfPosition.getZ() + (double)0.5F) <= (double)64.0F;
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      ItemStack var4 = null;
      Slot var5 = (Slot)this.inventorySlots.get(var2);
      if (var5 != null && var5.getHasStack()) {
         ItemStack var6 = var5.getStack();
         var4 = var6.copy();
         if (var2 == 2) {
            if (!this.mergeItemStack(var6, 3, 39, true)) {
               return null;
            }

            var5.onSlotChange(var6, var4);
         } else if (var2 != 0 && var2 != 1) {
            if (var2 >= 3 && var2 < 39 && !this.mergeItemStack(var6, 0, 2, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var6, 3, 39, false)) {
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

   public void updateItemName(String var1) {
      this.repairedItemName = var1;
      if (this.getSlot(2).getHasStack()) {
         ItemStack var3 = this.getSlot(2).getStack();
         if (StringUtils.isBlank(var1)) {
            var3.clearCustomName();
         } else {
            var3.setStackDisplayName(this.repairedItemName);
         }
      }

      this.updateRepairOutput();
   }
}
