package client.util;

import net.minecraft.item.ItemStack;

public class ItemStackEntry {
   public String playerName;
   public ItemStack itemStack;

   public ItemStackEntry(String var1, ItemStack var2) {
      this.playerName = var1;
      this.itemStack = var2;
   }

   public String getText() {
      return this.playerName;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }
}
