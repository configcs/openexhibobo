package net.minecraft.entity.player;

import java.util.concurrent.Callable;
import net.minecraft.item.ItemStack;

public class InventoryPlayer$1 implements Callable {
   final ItemStack val$itemStackIn;

   InventoryPlayer$1(InventoryPlayer var1, ItemStack var2) {
      this.val$itemStackIn = var2;
   }

   public String call() throws Exception {
      return this.val$itemStackIn.getDisplayName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
