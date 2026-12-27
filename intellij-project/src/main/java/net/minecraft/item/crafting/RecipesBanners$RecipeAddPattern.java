package net.minecraft.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBanner$EnumBannerPattern;
import net.minecraft.world.World;

public class RecipesBanners$RecipeAddPattern implements IRecipe {
   public RecipesBanners$RecipeAddPattern() {
   }

   public boolean matches(InventoryCrafting var1, World var2) {
      boolean var4 = false;

      for(int var5 = 0; var5 < var1.getSizeInventory(); ++var5) {
         ItemStack var6 = var1.getStackInSlot(var5);
         if (var6 != null && var6.getItem() == Items.banner) {
            if (var4) {
               return false;
            }

            if (TileEntityBanner.getPatterns(var6) >= 6) {
               return false;
            }

            var4 = true;
         }
      }

      if (!var4) {
         return false;
      } else {
         return this.O(var1) != null;
      }
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      ItemStack var3 = null;

      for(int var4 = 0; var4 < var1.getSizeInventory(); ++var4) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null && var5.getItem() == Items.banner) {
            var3 = var5.copy();
            var3.stackSize = 1;
            break;
         }
      }

      TileEntityBanner$EnumBannerPattern var9 = this.O(var1);
      if (var9 != null) {
         int var10 = 0;

         for(int var6 = 0; var6 < var1.getSizeInventory(); ++var6) {
            ItemStack var7 = var1.getStackInSlot(var6);
            if (var7 != null && var7.getItem() == Items.dye) {
               var10 = var7.getMetadata();
               break;
            }
         }

         NBTTagCompound var11 = var3.getSubCompound("BlockEntityTag", true);
         Object var12 = null;
         NBTTagList var13;
         if (var11.hasKey("Patterns", 9)) {
            var13 = var11.getTagList("Patterns", 10);
         } else {
            var13 = new NBTTagList();
            var11.setTag("Patterns", var13);
         }

         NBTTagCompound var8 = new NBTTagCompound();
         var8.setString("Pattern", var9.getPatternID());
         var8.setInteger("Color", var10);
         var13.appendTag(var8);
      }

      return var3;
   }

   public int getRecipeSize() {
      return 10;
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

   public TileEntityBanner$EnumBannerPattern O(InventoryCrafting var1) {
      for(TileEntityBanner$EnumBannerPattern var6 : TileEntityBanner$EnumBannerPattern.values()) {
         if (var6.hasValidCrafting()) {
            boolean var7 = true;
            if (var6.hasCraftingStack()) {
               boolean var8 = false;
               boolean var9 = false;

               for(int var10 = 0; var10 < var1.getSizeInventory() && var7; ++var10) {
                  ItemStack var11 = var1.getStackInSlot(var10);
                  if (var11 != null && var11.getItem() != Items.banner) {
                     if (var11.getItem() == Items.dye) {
                        if (var9) {
                           var7 = false;
                           break;
                        }

                        var9 = true;
                     } else {
                        if (var8 || !var11.isItemEqual(var6.getCraftingStack())) {
                           var7 = false;
                           break;
                        }

                        var8 = true;
                     }
                  }
               }

               if (!var8) {
                  var7 = false;
               }
            } else if (var1.getSizeInventory() == var6.getCraftingLayers().length * var6.getCraftingLayers()[0].length()) {
               int var13 = -1;

               for(int var14 = 0; var14 < var1.getSizeInventory() && var7; ++var14) {
                  int var15 = var14 / 3;
                  int var16 = var14 % 3;
                  ItemStack var12 = var1.getStackInSlot(var14);
                  if (var12 != null && var12.getItem() != Items.banner) {
                     if (var12.getItem() != Items.dye) {
                        var7 = false;
                        break;
                     }

                     if (var13 != -1 && var13 != var12.getMetadata()) {
                        var7 = false;
                        break;
                     }

                     if (var6.getCraftingLayers()[var15].charAt(var16) == ' ') {
                        var7 = false;
                        break;
                     }

                     var13 = var12.getMetadata();
                  } else if (var6.getCraftingLayers()[var15].charAt(var16) != ' ') {
                     var7 = false;
                     break;
                  }
               }
            } else {
               var7 = false;
            }

            if (var7) {
               return var6;
            }
         }
      }

      return null;
   }
}
