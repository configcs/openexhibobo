package client.module.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemList {
   public List items;

   public ItemList(List var1) {
      this.items = var1;
   }

   public boolean isItemStack(ItemStack var1) {
      return var1 != null && var1.getItem() != null ? this.items.contains(var1.getItem()) : false;
   }

   public void setItemsFromIds(int[] var1) {
      this.items = new ArrayList();
      int var4 = var1.length;
      int var5 = 0;
      if (var5 < var4) {
         int var6 = var1[var5];
         Item var7 = Item.getItemById(var6);
         if (var7 != null) {
            this.items.add(var7);
         }

         ++var5;
      }

   }

   public Integer[] getIntValArray() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = this.items.iterator();
      if (var3.hasNext()) {
         Item var4 = (Item)var3.next();
         var2.add(Item.getIdFromItem(var4));
      }

      return (Integer[])var2.toArray(new Integer[this.items.size()]);
   }

   public Item computeItem(String var1) {
      try {
         int var3 = Integer.parseInt(var1);
         Item var2 = Item.getItemById(var3);
         if (var2 != null) {
            this.items.add(var2);
            return var2;
         }
      } catch (Exception var4) {
      }

      Item var5 = Item.getByNameOrId(var1);
      if (var5 != null) {
         this.items.add(var5);
         return var5;
      } else {
         return null;
      }
   }

   public boolean removeItem(String var1) {
      Item var2;
      try {
         int var3 = Integer.parseInt(var1);
         var2 = Item.getItemById(var3);
      } catch (Exception var4) {
         var2 = Item.getByNameOrId(var1);
      }

      return var2 != null && this.items.remove(var2);
   }

   public String toString() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = this.items.iterator();
      if (var3.hasNext()) {
         Item var4 = (Item)var3.next();
         var2.add(Item.getIdFromItem(var4));
      }

      return Arrays.toString(var2.toArray());
   }
}
