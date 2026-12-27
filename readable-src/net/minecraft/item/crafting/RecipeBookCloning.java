package net.minecraft.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class RecipeBookCloning implements IRecipe {
   public static final String a = "generation";

   public boolean matches(InventoryCrafting var1, World var2) {
      int var4 = 0;
      ItemStack var5 = null;

      for(int var6 = 0; var6 < var1.getSizeInventory(); ++var6) {
         ItemStack var7 = var1.getStackInSlot(var6);
         if (var7 != null) {
            if (var7.getItem() == Items.written_book) {
               if (var5 != null) {
                  return false;
               }

               var5 = var7;
            } else {
               if (var7.getItem() != Items.writable_book) {
                  return false;
               }

               ++var4;
            }
         }
      }

      return var5 != null && var4 > 0;
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      int var3 = 0;
      ItemStack var4 = null;

      for(int var5 = 0; var5 < var1.getSizeInventory(); ++var5) {
         ItemStack var6 = var1.getStackInSlot(var5);
         if (var6 != null) {
            if (var6.getItem() == Items.written_book) {
               if (var4 != null) {
                  return null;
               }

               var4 = var6;
            } else {
               if (var6.getItem() != Items.writable_book) {
                  return null;
               }

               ++var3;
            }
         }
      }

      if (var4 != null && var3 >= 1 && ItemEditableBook.getGeneration(var4) < 2) {
         ItemStack var7 = new ItemStack(Items.written_book, var3);
         var7.setTagCompound((NBTTagCompound)var4.getTagCompound().copy());
         var7.getTagCompound().setInteger("generation", ItemEditableBook.getGeneration(var4) + 1);
         if (var4.hasDisplayName()) {
            var7.setStackDisplayName(var4.getDisplayName());
         }

         return var7;
      } else {
         return null;
      }
   }

   public int getRecipeSize() {
      return 9;
   }

   public ItemStack getRecipeOutput() {
      return null;
   }

   public ItemStack[] getRemainingItems(InventoryCrafting var1) {
      ItemStack[] var3 = new ItemStack[var1.getSizeInventory()];

      for(int var4 = 0; var4 < var3.length; ++var4) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null && var5.getItem() instanceof ItemEditableBook) {
            var3[var4] = var5;
            break;
         }
      }

      return var3;
   }
}
