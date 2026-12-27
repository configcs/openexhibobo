package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RecipeRepairItem implements IRecipe {
   public boolean matches(InventoryCrafting var1, World var2) {
      ArrayList var4 = Lists.newArrayList();

      for(int var5 = 0; var5 < var1.getSizeInventory(); ++var5) {
         ItemStack var6 = var1.getStackInSlot(var5);
         if (var6 != null) {
            var4.add(var6);
            if (var4.size() > 1) {
               ItemStack var7 = (ItemStack)var4.get(0);
               if (var6.getItem() != var7.getItem() || var7.stackSize != 1 || var6.stackSize != 1 || !var7.getItem().isDamageable()) {
                  return false;
               }
            }
         }
      }

      return var4.size() == 2;
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      ArrayList var3 = Lists.newArrayList();

      for(int var4 = 0; var4 < var1.getSizeInventory(); ++var4) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null) {
            var3.add(var5);
            if (var3.size() > 1) {
               ItemStack var6 = (ItemStack)var3.get(0);
               if (var5.getItem() != var6.getItem() || var6.stackSize != 1 || var5.stackSize != 1 || !var6.getItem().isDamageable()) {
                  return null;
               }
            }
         }
      }

      if (var3.size() == 2) {
         ItemStack var11 = (ItemStack)var3.get(0);
         ItemStack var12 = (ItemStack)var3.get(1);
         if (var11.getItem() == var12.getItem() && var11.stackSize == 1 && var12.stackSize == 1 && var11.getItem().isDamageable()) {
            Item var13 = var11.getItem();
            int var7 = var13.getMaxDamage() - var11.getItemDamage();
            int var8 = var13.getMaxDamage() - var12.getItemDamage();
            int var9 = var7 + var8 + var13.getMaxDamage() * 5 / 100;
            int var10 = var13.getMaxDamage() - var9;
            if (var10 < 0) {
               var10 = 0;
            }

            return new ItemStack(var11.getItem(), 1, var10);
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 4;
   }

   public ItemStack getRecipeOutput() {
      return null;
   }

   public ItemStack[] getRemainingItems(InventoryCrafting var1) {
      ItemStack[] var3 = new ItemStack[var1.getSizeInventory()];

      for(int var4 = 0; var4 < var3.length; ++var4) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null && var5.getItem().hasContainerItem()) {
            var3[var4] = new ItemStack(var5.getItem().getContainerItem());
         }
      }

      return var3;
   }
}
