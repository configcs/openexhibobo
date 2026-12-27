package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

public class ContainerEnchantment$2 extends Slot {
   ContainerEnchantment$2(ContainerEnchantment var1, IInventory var2, int var3, int var4, int var5) {
      super(var2, var3, var4, var5);
   }

   public boolean isItemValid(ItemStack var1) {
      return true;
   }

   public int getSlotStackLimit() {
      return 1;
   }
}
