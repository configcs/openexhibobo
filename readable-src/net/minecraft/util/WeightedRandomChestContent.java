package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;

public class WeightedRandomChestContent extends WeightedRandom$Item {
   public ItemStack theItemId;
   public int minStackSize;
   public int maxStackSize;

   public WeightedRandomChestContent(Item var1, int var2, int var3, int var4, int var5) {
      super(var5);
      this.theItemId = new ItemStack(var1, 1, var2);
      this.minStackSize = var3;
      this.maxStackSize = var4;
   }

   public WeightedRandomChestContent(ItemStack var1, int var2, int var3, int var4) {
      super(var4);
      this.theItemId = var1;
      this.minStackSize = var2;
      this.maxStackSize = var3;
   }

   public static void generateChestContents(Random var0, List var1, IInventory var2, int var3) {
      for(int var5 = 0; var5 < var3; ++var5) {
         WeightedRandomChestContent var6 = (WeightedRandomChestContent)WeightedRandom.getRandomItem(var0, var1);
         int var7 = var6.minStackSize + var0.nextInt(var6.maxStackSize - var6.minStackSize + 1);
         if (var6.theItemId.getMaxStackSize() >= var7) {
            ItemStack var10 = var6.theItemId.copy();
            var10.stackSize = var7;
            var2.setInventorySlotContents(var0.nextInt(var2.getSizeInventory()), var10);
         } else {
            for(int var8 = 0; var8 < var7; ++var8) {
               ItemStack var9 = var6.theItemId.copy();
               var9.stackSize = 1;
               var2.setInventorySlotContents(var0.nextInt(var2.getSizeInventory()), var9);
            }
         }
      }

   }

   public static void generateDispenserContents(Random var0, List var1, TileEntityDispenser var2, int var3) {
      for(int var5 = 0; var5 < var3; ++var5) {
         WeightedRandomChestContent var6 = (WeightedRandomChestContent)WeightedRandom.getRandomItem(var0, var1);
         int var7 = var6.minStackSize + var0.nextInt(var6.maxStackSize - var6.minStackSize + 1);
         if (var6.theItemId.getMaxStackSize() >= var7) {
            ItemStack var10 = var6.theItemId.copy();
            var10.stackSize = var7;
            var2.setInventorySlotContents(var0.nextInt(var2.getSizeInventory()), var10);
         } else {
            for(int var8 = 0; var8 < var7; ++var8) {
               ItemStack var9 = var6.theItemId.copy();
               var9.stackSize = 1;
               var2.setInventorySlotContents(var0.nextInt(var2.getSizeInventory()), var9);
            }
         }
      }

   }

   public static List j(List var0, WeightedRandomChestContent[] var1) {
      ArrayList var2 = Lists.newArrayList(var0);
      Collections.addAll(var2, var1);
      return var2;
   }
}
