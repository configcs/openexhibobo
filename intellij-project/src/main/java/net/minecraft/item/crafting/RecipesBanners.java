package net.minecraft.item.crafting;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;

public class RecipesBanners {
   void addRecipes(CraftingManager var1) {
      for(EnumDyeColor var5 : EnumDyeColor.values()) {
         var1.addRecipe(new ItemStack(Items.banner, 1, var5.k()), new Object[]{"###", "###", " | ", '#', new ItemStack(Blocks.wool, 1, var5.S()), '|', Items.stick});
      }

      var1.addRecipe(new RecipesBanners$RecipeDuplicatePattern());
      var1.addRecipe(new RecipesBanners$RecipeAddPattern());
   }
}
