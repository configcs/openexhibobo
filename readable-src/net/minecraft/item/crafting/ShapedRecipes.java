package net.minecraft.item.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ShapedRecipes implements IRecipe {
   public final int recipeWidth;
   public final int recipeHeight;
   public final ItemStack[] recipeItems;
   public final ItemStack recipeOutput;
   public boolean copyIngredientNBT;

   public ShapedRecipes(int var1, int var2, ItemStack[] var3, ItemStack var4) {
      this.recipeWidth = var1;
      this.recipeHeight = var2;
      this.recipeItems = var3;
      this.recipeOutput = var4;
   }

   public ItemStack getRecipeOutput() {
      return this.recipeOutput;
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

   public boolean matches(InventoryCrafting var1, World var2) {
      for(int var4 = 0; var4 <= 3 - this.recipeWidth; ++var4) {
         for(int var5 = 0; var5 <= 3 - this.recipeHeight; ++var5) {
            if (this.checkMatch(var1, var4, var5, true)) {
               return true;
            }

            if (this.checkMatch(var1, var4, var5, false)) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean checkMatch(InventoryCrafting var1, int var2, int var3, boolean var4) {
      for(int var6 = 0; var6 < 3; ++var6) {
         for(int var7 = 0; var7 < 3; ++var7) {
            int var8 = var6 - var2;
            int var9 = var7 - var3;
            ItemStack var10 = null;
            if (var8 >= 0 && var9 >= 0 && var8 < this.recipeWidth && var9 < this.recipeHeight) {
               if (var4) {
                  var10 = this.recipeItems[this.recipeWidth - var8 - 1 + var9 * this.recipeWidth];
               } else {
                  var10 = this.recipeItems[var8 + var9 * this.recipeWidth];
               }
            }

            ItemStack var11 = var1.getStackInRowAndColumn(var6, var7);
            if (var11 != null || var10 != null) {
               if (var11 == null && var10 != null || var11 != null && var10 == null) {
                  return false;
               }

               if (var10.getItem() != var11.getItem()) {
                  return false;
               }

               if (var10.getMetadata() != 32767 && var10.getMetadata() != var11.getMetadata()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      ItemStack var3 = this.getRecipeOutput().copy();
      if (this.copyIngredientNBT) {
         for(int var4 = 0; var4 < var1.getSizeInventory(); ++var4) {
            ItemStack var5 = var1.getStackInSlot(var4);
            if (var5 != null && var5.hasTagCompound()) {
               var3.setTagCompound((NBTTagCompound)var5.getTagCompound().copy());
            }
         }
      }

      return var3;
   }

   public int getRecipeSize() {
      return this.recipeWidth * this.recipeHeight;
   }
}
