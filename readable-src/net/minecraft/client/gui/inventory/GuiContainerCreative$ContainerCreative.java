package net.minecraft.client.gui.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class GuiContainerCreative$ContainerCreative extends Container {
   public List itemList = Lists.newArrayList();

   public GuiContainerCreative$ContainerCreative(EntityPlayer var1) {
      InventoryPlayer var3 = var1.inventory;

      for(int var4 = 0; var4 < 5; ++var4) {
         for(int var5 = 0; var5 < 9; ++var5) {
            this.addSlotToContainer(new Slot(GuiContainerCreative.rb, var4 * 9 + var5, 9 + var5 * 18, 18 + var4 * 18));
         }
      }

      for(int var6 = 0; var6 < 9; ++var6) {
         this.addSlotToContainer(new Slot(var3, var6, 9 + var6 * 18, 112));
      }

      this.scrollTo(0.0F);
   }

   public boolean canInteractWith(EntityPlayer var1) {
      return true;
   }

   public void scrollTo(float var1) {
      int var3 = (this.itemList.size() + 9 - 1) / 9 - 5;
      int var4 = (int)((double)(var1 * (float)var3) + (double)0.5F);
      if (var4 < 0) {
         var4 = 0;
      }

      for(int var5 = 0; var5 < 5; ++var5) {
         for(int var6 = 0; var6 < 9; ++var6) {
            int var7 = var6 + (var5 + var4) * 9;
            if (var7 >= 0 && var7 < this.itemList.size()) {
               GuiContainerCreative.rb.setInventorySlotContents(var6 + var5 * 9, (ItemStack)this.itemList.get(var7));
            } else {
               GuiContainerCreative.rb.setInventorySlotContents(var6 + var5 * 9, (ItemStack)null);
            }
         }
      }

   }

   public boolean H() {
      return this.itemList.size() > 45;
   }

   public void retrySlotClick(int var1, int var2, boolean var3, EntityPlayer var4) {
   }

   public ItemStack transferStackInSlot(EntityPlayer var1, int var2) {
      if (var2 >= this.inventorySlots.size() - 9 && var2 < this.inventorySlots.size()) {
         Slot var3 = (Slot)this.inventorySlots.get(var2);
         if (var3 != null && var3.getHasStack()) {
            var3.putStack((ItemStack)null);
         }
      }

      return null;
   }

   public boolean canMergeSlot(ItemStack var1, Slot var2) {
      return var2.yDisplayPosition > 90;
   }

   public boolean canDragIntoSlot(Slot var1) {
      return var1.inventory instanceof InventoryPlayer || var1.yDisplayPosition > 90 && var1.xDisplayPosition <= 162;
   }
}
