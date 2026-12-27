package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

public class ContainerBrewingStand$Ingredient extends Slot {
   public ContainerBrewingStand$Ingredient(final ContainerBrewingStand var1, IInventory var2, int var3, int var4, int var5) {
      super(var2, var3, var4, var5);
   }

   public boolean isItemValid(ItemStack var1) {
      return var1 != null ? var1.getItem().isPotionIngredient(var1) : false;
   }

   public int getSlotStackLimit() {
      return 64;
   }
}
