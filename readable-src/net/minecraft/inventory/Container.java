package net.minecraft.inventory;

import client.util.ProtocolVersionUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

public abstract class Container {
   public List inventoryItemStacks = Lists.newArrayList();
   public List inventorySlots = Lists.newArrayList();
   public int windowId;
   public short transactionID;
   public int dragMode = -1;
   public int dragEvent;
   public final Set dragSlots = Sets.newHashSet();
   public List crafters = Lists.newArrayList();
   public Set playerList = Sets.newHashSet();
   public static final String d = "Listener already listening";

   public Slot addSlotToContainer(Slot var1) {
      var1.slotNumber = this.inventorySlots.size();
      this.inventorySlots.add(var1);
      this.inventoryItemStacks.add((ItemStack)null);
      return var1;
   }

   public void onCraftGuiOpened(ICrafting var1) {
      if (this.crafters.contains(var1)) {
         throw new IllegalArgumentException("Listener already listening");
      } else {
         this.crafters.add(var1);
         var1.updateCraftingInventory(this, this.getInventory());
         this.detectAndSendChanges();
      }
   }

   public void removeCraftingFromCrafters(ICrafting var1) {
      this.crafters.remove(var1);
   }

   public List getInventory() {
      ArrayList var2 = Lists.newArrayList();

      for(int var3 = 0; var3 < this.inventorySlots.size(); ++var3) {
         var2.add(((Slot)this.inventorySlots.get(var3)).getStack());
      }

      return var2;
   }

   public short getNextTransactionID(InventoryPlayer var1) {
      if (!ProtocolVersionUtil.isAtLeast1_17()) {
         ++this.transactionID;
      }

      return this.transactionID;
   }

   public void detectAndSendChanges() {
      for(int var2 = 0; var2 < this.inventorySlots.size(); ++var2) {
         ItemStack var3 = ((Slot)this.inventorySlots.get(var2)).getStack();
         ItemStack var4 = (ItemStack)this.inventoryItemStacks.get(var2);
         if (!ItemStack.areItemStacksEqual(var4, var3)) {
            var4 = var3 == null ? null : var3.copy();
            this.inventoryItemStacks.set(var2, var4);

            for(int var5 = 0; var5 < this.crafters.size(); ++var5) {
               ((ICrafting)this.crafters.get(var5)).sendSlotContents(this, var2, var4);
            }
         }
      }

   }

   public boolean enchantItem(EntityPlayer var1, int var2) {
      return false;
   }

   public Slot getSlotFromInventory(IInventory var1, int var2) {
      for(int var4 = 0; var4 < this.inventorySlots.size(); ++var4) {
         Slot var5 = (Slot)this.inventorySlots.get(var4);
         if (var5.isHere(var1, var2)) {
            return var5;
         }
      }

      return null;
   }

   public Slot getSlot(int var1) {
      return (Slot)this.inventorySlots.get(var1);
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      Slot var3 = (Slot)this.inventorySlots.get(var2);
      return var3 != null ? var3.getStack() : null;
   }

   public ItemStack slotClick(int var1, int var2, int var3, EntityPlayer var4) {
      ItemStack var6 = null;
      InventoryPlayer var7 = var4.inventory;
      if (var3 == 5) {
         int var8 = this.dragEvent;
         this.dragEvent = getDragEvent(var2);
         if ((var8 != 1 || this.dragEvent != 2) && var8 != this.dragEvent) {
            this.resetDrag();
         } else if (var7.getItemStack() == null) {
            this.resetDrag();
         } else if (this.dragEvent == 0) {
            this.dragMode = extractDragMode(var2);
            if (isValidDragMode(this.dragMode, var4)) {
               this.dragEvent = 1;
               this.dragSlots.clear();
            } else {
               this.resetDrag();
            }
         } else if (this.dragEvent == 1) {
            Slot var9 = (Slot)this.inventorySlots.get(var1);
            if (var9 != null && canAddItemToSlot(var9, var7.getItemStack(), true) && var9.isItemValid(var7.getItemStack()) && var7.getItemStack().stackSize > this.dragSlots.size() && this.canDragIntoSlot(var9)) {
               this.dragSlots.add(var9);
            }
         } else if (this.dragEvent == 2) {
            if (!this.dragSlots.isEmpty()) {
               ItemStack var23 = var7.getItemStack().copy();
               int var10 = var7.getItemStack().stackSize;

               for(Slot var12 : client.util.DecompilerRuntime.<Slot>asIterable(this.dragSlots)) {
                  if (var12 != null && canAddItemToSlot(var12, var7.getItemStack(), true) && var12.isItemValid(var7.getItemStack()) && var7.getItemStack().stackSize >= this.dragSlots.size() && this.canDragIntoSlot(var12)) {
                     ItemStack var13 = var23.copy();
                     int var14 = var12.getHasStack() ? var12.getStack().stackSize : 0;
                     computeStackSize(this.dragSlots, this.dragMode, var13, var14);
                     if (var13.stackSize > var13.getMaxStackSize()) {
                        var13.stackSize = var13.getMaxStackSize();
                     }

                     if (var13.stackSize > var12.getItemStackLimit(var13)) {
                        var13.stackSize = var12.getItemStackLimit(var13);
                     }

                     var10 -= var13.stackSize - var14;
                     var12.putStack(var13);
                  }
               }

               var23.stackSize = var10;
               if (var23.stackSize <= 0) {
                  var23 = null;
               }

               var7.setItemStack(var23);
            }

            this.resetDrag();
         } else {
            this.resetDrag();
         }
      } else if (this.dragEvent != 0) {
         this.resetDrag();
      } else if ((var3 == 0 || var3 == 1) && (var2 == 0 || var2 == 1)) {
         if (var1 == -999) {
            if (var7.getItemStack() != null) {
               if (var2 == 0) {
                  var4.dropPlayerItemWithRandomChoice(var7.getItemStack(), true);
                  var7.setItemStack((ItemStack)null);
               }

               if (var2 == 1) {
                  var4.dropPlayerItemWithRandomChoice(var7.getItemStack().splitStack(1), true);
                  if (var7.getItemStack().stackSize == 0) {
                     var7.setItemStack((ItemStack)null);
                  }
               }
            }
         } else if (var3 == 1) {
            if (var1 < 0) {
               return null;
            }

            Slot var21 = (Slot)this.inventorySlots.get(var1);
            if (var21 != null && var21.canTakeStack(var4)) {
               ItemStack var28 = this.transferStackInSlot(var4, var1);
               if (var28 != null) {
                  Item var33 = var28.getItem();
                  var6 = var28.copy();
                  if (var21.getStack() != null && var21.getStack().getItem() == var33) {
                     this.retrySlotClick(var1, var2, true, var4);
                  }
               }
            }
         } else {
            if (var1 < 0) {
               return null;
            }

            Slot var22 = (Slot)this.inventorySlots.get(var1);
            if (var22 != null) {
               ItemStack var29 = var22.getStack();
               ItemStack var34 = var7.getItemStack();
               if (var29 != null) {
                  var6 = var29.copy();
               }

               if (var29 == null) {
                  if (var34 != null && var22.isItemValid(var34)) {
                     int var40 = var2 == 0 ? var34.stackSize : 1;
                     if (var40 > var22.getItemStackLimit(var34)) {
                        var40 = var22.getItemStackLimit(var34);
                     }

                     if (var34.stackSize >= var40) {
                        var22.putStack(var34.splitStack(var40));
                     }

                     if (var34.stackSize == 0) {
                        var7.setItemStack((ItemStack)null);
                     }
                  }
               } else if (var22.canTakeStack(var4)) {
                  if (var34 == null) {
                     int var39 = var2 == 0 ? var29.stackSize : (var29.stackSize + 1) / 2;
                     ItemStack var43 = var22.decrStackSize(var39);
                     var7.setItemStack(var43);
                     if (var29.stackSize == 0) {
                        var22.putStack((ItemStack)null);
                     }

                     var22.onPickupFromSlot(var4, var7.getItemStack());
                  } else if (var22.isItemValid(var34)) {
                     if (var29.getItem() == var34.getItem() && var29.getMetadata() == var34.getMetadata() && ItemStack.areItemStackTagsEqual(var29, var34)) {
                        int var38 = var2 == 0 ? var34.stackSize : 1;
                        if (var38 > var22.getItemStackLimit(var34) - var29.stackSize) {
                           var38 = var22.getItemStackLimit(var34) - var29.stackSize;
                        }

                        if (var38 > var34.getMaxStackSize() - var29.stackSize) {
                           var38 = var34.getMaxStackSize() - var29.stackSize;
                        }

                        var34.splitStack(var38);
                        if (var34.stackSize == 0) {
                           var7.setItemStack((ItemStack)null);
                        }

                        var29.stackSize += var38;
                     } else if (var34.stackSize <= var22.getItemStackLimit(var34)) {
                        var22.putStack(var34);
                        var7.setItemStack(var29);
                     }
                  } else if (var29.getItem() == var34.getItem() && var34.getMaxStackSize() > 1 && (!var29.getHasSubtypes() || var29.getMetadata() == var34.getMetadata()) && ItemStack.areItemStackTagsEqual(var29, var34)) {
                     int var37 = var29.stackSize;
                     if (var37 > 0 && var37 + var34.stackSize <= var34.getMaxStackSize()) {
                        var34.stackSize += var37;
                        var29 = var22.decrStackSize(var37);
                        if (var29.stackSize == 0) {
                           var22.putStack((ItemStack)null);
                        }

                        var22.onPickupFromSlot(var4, var7.getItemStack());
                     }
                  }
               }

               var22.onSlotChanged();
            }
         }
      } else if (var3 == 2 && var2 >= 0 && var2 < 9) {
         Slot var20 = (Slot)this.inventorySlots.get(var1);
         if (var20.canTakeStack(var4)) {
            ItemStack var27 = var7.getStackInSlot(var2);
            boolean var32 = var27 == null || var20.inventory == var7 && var20.isItemValid(var27);
            int var36 = -1;
            if (!var32) {
               var36 = var7.getFirstEmptyStack();
               var32 |= var36 > -1;
            }

            if (var20.getHasStack() && var32) {
               ItemStack var42 = var20.getStack();
               var7.setInventorySlotContents(var2, var42.copy());
               if ((var20.inventory != var7 || !var20.isItemValid(var27)) && var27 != null) {
                  if (var36 > -1) {
                     var7.addItemStackToInventory(var27);
                     var20.decrStackSize(var42.stackSize);
                     var20.putStack((ItemStack)null);
                     var20.onPickupFromSlot(var4, var42);
                  }
               } else {
                  var20.decrStackSize(var42.stackSize);
                  var20.putStack(var27);
                  var20.onPickupFromSlot(var4, var42);
               }
            } else if (!var20.getHasStack() && var27 != null && var20.isItemValid(var27)) {
               var7.setInventorySlotContents(var2, (ItemStack)null);
               var20.putStack(var27);
            }
         }
      } else if (var3 == 3 && var4.capabilities.isCreativeMode && var7.getItemStack() == null && var1 >= 0) {
         Slot var19 = (Slot)this.inventorySlots.get(var1);
         if (var19 != null && var19.getHasStack()) {
            ItemStack var26 = var19.getStack().copy();
            var26.stackSize = var26.getMaxStackSize();
            var7.setItemStack(var26);
         }
      } else if (var3 == 4 && var7.getItemStack() == null && var1 >= 0) {
         Slot var18 = (Slot)this.inventorySlots.get(var1);
         if (var18 != null && var18.getHasStack() && var18.canTakeStack(var4)) {
            ItemStack var25 = var18.decrStackSize(var2 == 0 ? 1 : var18.getStack().stackSize);
            var18.onPickupFromSlot(var4, var25);
            var4.dropPlayerItemWithRandomChoice(var25, true);
         }
      } else if (var3 == 6 && var1 >= 0) {
         Slot var17 = (Slot)this.inventorySlots.get(var1);
         ItemStack var24 = var7.getItemStack();
         if (var24 != null && (var17 == null || !var17.getHasStack() || !var17.canTakeStack(var4))) {
            int var31 = var2 == 0 ? 0 : this.inventorySlots.size() - 1;
            int var35 = var2 == 0 ? 1 : -1;

            for(int var41 = 0; var41 < 2; ++var41) {
               for(int var44 = var31; var44 >= 0 && var44 < this.inventorySlots.size() && var24.stackSize < var24.getMaxStackSize(); var44 += var35) {
                  Slot var45 = (Slot)this.inventorySlots.get(var44);
                  if (var45.getHasStack() && canAddItemToSlot(var45, var24, true) && var45.canTakeStack(var4) && this.canMergeSlot(var24, var45) && (var41 != 0 || var45.getStack().stackSize != var45.getStack().getMaxStackSize())) {
                     int var15 = Math.min(var24.getMaxStackSize() - var24.stackSize, var45.getStack().stackSize);
                     ItemStack var16 = var45.decrStackSize(var15);
                     var24.stackSize += var15;
                     if (var16.stackSize <= 0) {
                        var45.putStack((ItemStack)null);
                     }

                     var45.onPickupFromSlot(var4, var16);
                  }
               }
            }
         }

         this.detectAndSendChanges();
      }

      return var6;
   }

   public boolean canMergeSlot(ItemStack var1, Slot var2) {
      return true;
   }

   public void retrySlotClick(int var1, int var2, boolean var3, EntityPlayer var4) {
      this.slotClick(var1, var2, 1, var4);
   }

   public void onContainerClosed(EntityPlayer var1) {
      InventoryPlayer var2 = var1.inventory;
      if (var2.getItemStack() != null) {
         var1.dropPlayerItemWithRandomChoice(var2.getItemStack(), false);
         var2.setItemStack((ItemStack)null);
      }

   }

   public void onCraftMatrixChanged(IInventory var1) {
      this.detectAndSendChanges();
   }

   public void putStackInSlot(int var1, ItemStack var2) {
      this.getSlot(var1).putStack(var2);
   }

   public void putStacksInSlots(ItemStack[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         this.getSlot(var3).putStack(var1[var3]);
      }

   }

   public void updateProgressBar(int var1, int var2) {
   }

   public short H(InventoryPlayer var1) {
      if (!ProtocolVersionUtil.isAtLeast1_17()) {
         ++this.transactionID;
      }

      return this.transactionID;
   }

   public boolean getCanCraft(EntityPlayer var1) {
      return !this.playerList.contains(var1);
   }

   public void setCanCraft(EntityPlayer var1, boolean var2) {
      if (var2) {
         this.playerList.remove(var1);
      } else {
         this.playerList.add(var1);
      }

   }

   public abstract boolean canInteractWith(EntityPlayer var1);

   public boolean mergeItemStack(ItemStack var1, int var2, int var3, boolean var4) {
      boolean var6 = false;
      int var7 = var2;
      if (var4) {
         var7 = var3 - 1;
      }

      if (var1.isStackable()) {
         while(var1.stackSize > 0 && (!var4 && var7 < var3 || var4 && var7 >= var2)) {
            Slot var8 = (Slot)this.inventorySlots.get(var7);
            ItemStack var9 = var8.getStack();
            if (var9 != null && var9.getItem() == var1.getItem() && (!var1.getHasSubtypes() || var1.getMetadata() == var9.getMetadata()) && ItemStack.areItemStackTagsEqual(var1, var9)) {
               int var10 = var9.stackSize + var1.stackSize;
               if (var10 <= var1.getMaxStackSize()) {
                  var1.stackSize = 0;
                  var9.stackSize = var10;
                  var8.onSlotChanged();
                  var6 = true;
               } else if (var9.stackSize < var1.getMaxStackSize()) {
                  var1.stackSize -= var1.getMaxStackSize() - var9.stackSize;
                  var9.stackSize = var1.getMaxStackSize();
                  var8.onSlotChanged();
                  var6 = true;
               }
            }

            if (var4) {
               --var7;
            } else {
               ++var7;
            }
         }
      }

      if (var1.stackSize > 0) {
         if (var4) {
            var7 = var3 - 1;
         } else {
            var7 = var2;
         }

         while(!var4 && var7 < var3 || var4 && var7 >= var2) {
            Slot var12 = (Slot)this.inventorySlots.get(var7);
            ItemStack var13 = var12.getStack();
            if (var13 == null) {
               var12.putStack(var1.copy());
               var12.onSlotChanged();
               var1.stackSize = 0;
               var6 = true;
               break;
            }

            if (var4) {
               --var7;
            } else {
               ++var7;
            }
         }
      }

      return var6;
   }

   public static int extractDragMode(int var0) {
      return var0 >> 2 & 3;
   }

   public static int getDragEvent(int var0) {
      return var0 & 3;
   }

   public static int h(int var0, int var1) {
      return var0 & 3 | (var1 & 3) << 2;
   }

   public static boolean isValidDragMode(int var0, EntityPlayer var1) {
      return var0 == 0 ? true : (var0 == 1 ? true : var0 == 2 && var1.capabilities.isCreativeMode);
   }

   public void resetDrag() {
      this.dragEvent = 0;
      this.dragSlots.clear();
   }

   public static boolean canAddItemToSlot(Slot var0, ItemStack var1, boolean var2) {
      boolean var3 = var0 == null || !var0.getHasStack();
      if (var0 != null && var0.getHasStack() && var1 != null && var1.isItemEqual(var0.getStack()) && ItemStack.areItemStackTagsEqual(var0.getStack(), var1)) {
         var3 |= var0.getStack().stackSize + (var2 ? 0 : var1.stackSize) <= var1.getMaxStackSize();
      }

      return var3;
   }

   public static void computeStackSize(Set var0, int var1, ItemStack var2, int var3) {
      switch (var1) {
         case 0 -> var2.stackSize = MathHelper.floorFloat((float)var2.stackSize / (float)var0.size());
         case 1 -> var2.stackSize = 1;
         case 2 -> var2.stackSize = var2.getItem().getItemStackLimit();
      }

      var2.stackSize += var3;
   }

   public boolean canDragIntoSlot(Slot var1) {
      return true;
   }

   public static int calcRedstone(TileEntity var0) {
      return var0 instanceof IInventory ? calcRedstoneFromInventory((IInventory)var0) : 0;
   }

   public static int calcRedstoneFromInventory(IInventory var0) {
      if (var0 == null) {
         return 0;
      } else {
         int var2 = 0;
         float var3 = 0.0F;

         for(int var4 = 0; var4 < var0.getSizeInventory(); ++var4) {
            ItemStack var5 = var0.getStackInSlot(var4);
            if (var5 != null) {
               var3 += (float)var5.stackSize / (float)Math.min(var0.getInventoryStackLimit(), var5.getMaxStackSize());
               ++var2;
            }
         }

         var3 /= (float)var0.getSizeInventory();
         return MathHelper.floorFloat(var3 * 14.0F) + (var2 > 0 ? 1 : 0);
      }
   }
}
