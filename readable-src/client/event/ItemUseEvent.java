package client.event;

import net.minecraft.item.ItemStack;

public class ItemUseEvent extends Event {
   public ItemStack itemStack;

   public void processItemStack(ItemStack var1) {
      this.itemStack = var1;
      super.fire();
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public void setItemStack(ItemStack var1) {
      this.itemStack = var1;
   }
}
