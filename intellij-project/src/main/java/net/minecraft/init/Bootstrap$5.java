package net.minecraft.init;

import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

public class Bootstrap$5 implements IBehaviorDispenseItem {
   public final BehaviorDefaultDispenseItem N = new BehaviorDefaultDispenseItem();

   public ItemStack dispense(IBlockSource var1, ItemStack var2) {
      return ItemPotion.isSplash(var2.getMetadata()) ? (new Bootstrap$12$1(this, var2)).dispense(var1, var2) : this.N.dispense(var1, var2);
   }
}
