package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor$ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RecipesArmorDyes implements IRecipe {
   public boolean matches(InventoryCrafting var1, World var2) {
      ItemStack var4 = null;
      ArrayList var5 = Lists.newArrayList();

      for(int var6 = 0; var6 < var1.getSizeInventory(); ++var6) {
         ItemStack var7 = var1.getStackInSlot(var6);
         if (var7 != null) {
            if (var7.getItem() instanceof ItemArmor) {
               ItemArmor var8 = (ItemArmor)var7.getItem();
               if (var8.getArmorMaterial() != ItemArmor$ArmorMaterial.LEATHER || var4 != null) {
                  return false;
               }

               var4 = var7;
            } else {
               if (var7.getItem() != Items.dye) {
                  return false;
               }

               var5.add(var7);
            }
         }
      }

      return var4 != null && !var5.isEmpty();
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      ItemStack var3 = null;
      int[] var4 = new int[3];
      int var5 = 0;
      int var6 = 0;
      ItemArmor var7 = null;

      for(int var8 = 0; var8 < var1.getSizeInventory(); ++var8) {
         ItemStack var9 = var1.getStackInSlot(var8);
         if (var9 != null) {
            if (var9.getItem() instanceof ItemArmor) {
               var7 = (ItemArmor)var9.getItem();
               if (var7.getArmorMaterial() != ItemArmor$ArmorMaterial.LEATHER || var3 != null) {
                  return null;
               }

               var3 = var9.copy();
               var3.stackSize = 1;
               if (var7.hasColor(var9)) {
                  int var10 = var7.getColor(var3);
                  float var11 = (float)(var10 >> 16 & 255) / 255.0F;
                  float var12 = (float)(var10 >> 8 & 255) / 255.0F;
                  float var13 = (float)(var10 & 255) / 255.0F;
                  var5 = (int)((float)var5 + Math.max(var11, Math.max(var12, var13)) * 255.0F);
                  var4[0] = (int)((float)var4[0] + var11 * 255.0F);
                  var4[1] = (int)((float)var4[1] + var12 * 255.0F);
                  var4[2] = (int)((float)var4[2] + var13 * 255.0F);
                  ++var6;
               }
            } else {
               if (var9.getItem() != Items.dye) {
                  return null;
               }

               float[] var18 = EntitySheep.getDyeRgb(EnumDyeColor.byDyeDamage(var9.getMetadata()));
               int var21 = (int)(var18[0] * 255.0F);
               int var23 = (int)(var18[1] * 255.0F);
               int var25 = (int)(var18[2] * 255.0F);
               var5 += Math.max(var21, Math.max(var23, var25));
               var4[0] += var21;
               var4[1] += var23;
               var4[2] += var25;
               ++var6;
            }
         }
      }

      if (var7 == null) {
         return null;
      } else {
         int var14 = var4[0] / var6;
         int var16 = var4[1] / var6;
         int var19 = var4[2] / var6;
         float var22 = (float)var5 / (float)var6;
         float var24 = (float)Math.max(var14, Math.max(var16, var19));
         var14 = (int)((float)var14 * var22 / var24);
         var16 = (int)((float)var16 * var22 / var24);
         var19 = (int)((float)var19 * var22 / var24);
         int var26 = (var14 << 8) + var16;
         var26 = (var26 << 8) + var19;
         var7.setColor(var3, var26);
         return var3;
      }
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
}
