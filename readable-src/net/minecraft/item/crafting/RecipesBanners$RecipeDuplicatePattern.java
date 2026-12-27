package net.minecraft.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.world.World;

public class RecipesBanners$RecipeDuplicatePattern implements IRecipe {
   public RecipesBanners$RecipeDuplicatePattern() {
   }

   public boolean matches(InventoryCrafting var1, World var2) {
      ItemStack var4 = null;
      ItemStack var5 = null;

      for(int var6 = 0; var6 < var1.getSizeInventory(); ++var6) {
         ItemStack var7 = var1.getStackInSlot(var6);
         if (var7 != null) {
            if (var7.getItem() != Items.banner) {
               return false;
            }

            if (var4 != null && var5 != null) {
               return false;
            }

            int var8 = TileEntityBanner.getBaseColor(var7);
            boolean var9 = TileEntityBanner.getPatterns(var7) > 0;
            if (var4 != null) {
               if (var9) {
                  return false;
               }

               if (var8 != TileEntityBanner.getBaseColor(var4)) {
                  return false;
               }

               var5 = var7;
            } else if (var5 != null) {
               if (!var9) {
                  return false;
               }

               if (var8 != TileEntityBanner.getBaseColor(var5)) {
                  return false;
               }

               var4 = var7;
            } else if (var9) {
               var4 = var7;
            } else {
               var5 = var7;
            }
         }
      }

      return var4 != null && var5 != null;
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      for(int var3 = 0; var3 < var1.getSizeInventory(); ++var3) {
         ItemStack var4 = var1.getStackInSlot(var3);
         if (var4 != null && TileEntityBanner.getPatterns(var4) > 0) {
            ItemStack var5 = var4.copy();
            var5.stackSize = 1;
            return var5;
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 2;
   }

   public ItemStack getRecipeOutput() {
      return null;
   }

   public ItemStack[] getRemainingItems(InventoryCrafting var1) {
      ItemStack[] var3 = new ItemStack[var1.getSizeInventory()];

      for(int var4 = 0; var4 < var3.length; ++var4) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null) {
            if (var5.getItem().hasContainerItem()) {
               var3[var4] = new ItemStack(var5.getItem().getContainerItem());
            } else if (var5.hasTagCompound() && TileEntityBanner.getPatterns(var5) > 0) {
               var3[var4] = var5.copy();
               var3[var4].stackSize = 1;
            }
         }
      }

      return var3;
   }
}
