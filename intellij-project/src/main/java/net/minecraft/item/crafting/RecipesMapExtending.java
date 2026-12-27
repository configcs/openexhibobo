package net.minecraft.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class RecipesMapExtending extends ShapedRecipes {
   public static final String a = "map_is_scaling";

   public RecipesMapExtending() {
      super(3, 3, new ItemStack[]{new ItemStack(Items.paper), new ItemStack(Items.paper), new ItemStack(Items.paper), new ItemStack(Items.paper), new ItemStack(Items.filled_map, 0, 32767), new ItemStack(Items.paper), new ItemStack(Items.paper), new ItemStack(Items.paper), new ItemStack(Items.paper)}, new ItemStack(Items.map, 0, 0));
   }

   public boolean matches(InventoryCrafting var1, World var2) {
      if (!super.matches(var1, var2)) {
         return false;
      } else {
         ItemStack var4 = null;

         for(int var5 = 0; var5 < var1.getSizeInventory() && var4 == null; ++var5) {
            ItemStack var6 = var1.getStackInSlot(var5);
            if (var6 != null && var6.getItem() == Items.filled_map) {
               var4 = var6;
            }
         }

         if (var4 == null) {
            return false;
         } else {
            MapData var7 = Items.filled_map.getMapData(var4, var2);
            return var7 == null ? false : var7.scale < 4;
         }
      }
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      ItemStack var3 = null;

      for(int var4 = 0; var4 < var1.getSizeInventory() && var3 == null; ++var4) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null && var5.getItem() == Items.filled_map) {
            var3 = var5;
         }
      }

      var3 = var3.copy();
      var3.stackSize = 1;
      if (var3.getTagCompound() == null) {
         var3.setTagCompound(new NBTTagCompound());
      }

      var3.getTagCompound().setBoolean("map_is_scaling", true);
      return var3;
   }
}
