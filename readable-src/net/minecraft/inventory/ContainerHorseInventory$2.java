package net.minecraft.inventory;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.item.ItemStack;

public class ContainerHorseInventory$2 extends Slot {
   final EntityHorse O;

   ContainerHorseInventory$2(ContainerHorseInventory var1, IInventory var2, int var3, int var4, int var5, EntityHorse var6) {
      super(var2, var3, var4, var5);
      this.O = var6;
   }

   public boolean isItemValid(ItemStack var1) {
      return super.isItemValid(var1) && this.O.canWearArmor() && EntityHorse.isArmorItem(var1.getItem());
   }

   public boolean canBeHovered() {
      return this.O.canWearArmor();
   }
}
