package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ShapelessRecipes implements IRecipe {
   public final ItemStack recipeOutput;
   public final List recipeItems;

   public ShapelessRecipes(ItemStack var1, List var2) {
      this.recipeOutput = var1;
      this.recipeItems = var2;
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
      ArrayList var4 = Lists.newArrayList(this.recipeItems);

      for(int var5 = 0; var5 < var1.getHeight(); ++var5) {
         for(int var6 = 0; var6 < var1.getWidth(); ++var6) {
            ItemStack var7 = var1.getStackInRowAndColumn(var6, var5);
            if (var7 != null) {
               boolean var8 = false;

               for(ItemStack var10 : client.util.DecompilerRuntime.<ItemStack>asIterable(var4)) {
                  if (var7.getItem() == var10.getItem() && (var10.getMetadata() == 32767 || var7.getMetadata() == var10.getMetadata())) {
                     var8 = true;
                     var4.remove(var10);
                     break;
                  }
               }

               if (!var8) {
                  return false;
               }
            }
         }
      }

      return var4.isEmpty();
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      return this.recipeOutput.copy();
   }

   public int getRecipeSize() {
      return this.recipeItems.size();
   }
}
