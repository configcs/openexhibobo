package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class RecipeFireworks implements IRecipe {
   public ItemStack m;

   public boolean matches(InventoryCrafting var1, World var2) {
      this.m = null;
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;
      int var7 = 0;
      int var8 = 0;
      int var9 = 0;

      for(int var10 = 0; var10 < var1.getSizeInventory(); ++var10) {
         ItemStack var11 = var1.getStackInSlot(var10);
         if (var11 != null) {
            if (var11.getItem() == Items.gunpowder) {
               ++var5;
            } else if (var11.getItem() == Items.firework_charge) {
               ++var7;
            } else if (var11.getItem() == Items.dye) {
               ++var6;
            } else if (var11.getItem() == Items.paper) {
               ++var4;
            } else if (var11.getItem() == Items.glowstone_dust) {
               ++var8;
            } else if (var11.getItem() == Items.diamond) {
               ++var8;
            } else if (var11.getItem() == Items.fire_charge) {
               ++var9;
            } else if (var11.getItem() == Items.feather) {
               ++var9;
            } else if (var11.getItem() == Items.gold_nugget) {
               ++var9;
            } else {
               if (var11.getItem() != Items.skull) {
                  return false;
               }

               ++var9;
            }
         }
      }

      var8 = var8 + var6 + var9;
      if (var5 <= 3 && var4 <= 1) {
         if (var5 >= 1 && var4 == 1 && var8 == 0) {
            this.m = new ItemStack(Items.fireworks);
            if (var7 > 0) {
               NBTTagCompound var19 = new NBTTagCompound();
               NBTTagCompound var23 = new NBTTagCompound();
               NBTTagList var27 = new NBTTagList();

               for(int var28 = 0; var28 < var1.getSizeInventory(); ++var28) {
                  ItemStack var30 = var1.getStackInSlot(var28);
                  if (var30 != null && var30.getItem() == Items.firework_charge && var30.hasTagCompound() && var30.getTagCompound().hasKey("Explosion", 10)) {
                     var27.appendTag(var30.getTagCompound().getCompoundTag("Explosion"));
                  }
               }

               var23.setTag("Explosions", var27);
               var23.setByte("Flight", (byte)var5);
               var19.setTag("Fireworks", var23);
               this.m.setTagCompound(var19);
            }

            return true;
         } else if (var5 == 1 && var4 == 0 && var7 == 0 && var6 > 0 && var9 <= 1) {
            this.m = new ItemStack(Items.firework_charge);
            NBTTagCompound var18 = new NBTTagCompound();
            NBTTagCompound var22 = new NBTTagCompound();
            byte var26 = 0;
            ArrayList var13 = Lists.newArrayList();

            for(int var14 = 0; var14 < var1.getSizeInventory(); ++var14) {
               ItemStack var15 = var1.getStackInSlot(var14);
               if (var15 != null) {
                  if (var15.getItem() == Items.dye) {
                     var13.add(ItemDye.dyeColors[var15.getMetadata() & 15]);
                  } else if (var15.getItem() == Items.glowstone_dust) {
                     var22.setBoolean("Flicker", true);
                  } else if (var15.getItem() == Items.diamond) {
                     var22.setBoolean("Trail", true);
                  } else if (var15.getItem() == Items.fire_charge) {
                     var26 = 1;
                  } else if (var15.getItem() == Items.feather) {
                     var26 = 4;
                  } else if (var15.getItem() == Items.gold_nugget) {
                     var26 = 2;
                  } else if (var15.getItem() == Items.skull) {
                     var26 = 3;
                  }
               }
            }

            int[] var29 = new int[var13.size()];

            for(int var31 = 0; var31 < var29.length; ++var31) {
               var29[var31] = (Integer)var13.get(var31);
            }

            var22.setIntArray("Colors", var29);
            var22.setByte("Type", var26);
            var18.setTag("Explosion", var22);
            this.m.setTagCompound(var18);
            return true;
         } else if (var5 == 0 && var4 == 0 && var7 == 1 && var6 > 0 && var6 == var8) {
            ArrayList var17 = Lists.newArrayList();

            for(int var20 = 0; var20 < var1.getSizeInventory(); ++var20) {
               ItemStack var12 = var1.getStackInSlot(var20);
               if (var12 != null) {
                  if (var12.getItem() == Items.dye) {
                     var17.add(ItemDye.dyeColors[var12.getMetadata() & 15]);
                  } else if (var12.getItem() == Items.firework_charge) {
                     this.m = var12.copy();
                     this.m.stackSize = 1;
                  }
               }
            }

            int[] var21 = new int[var17.size()];

            for(int var24 = 0; var24 < var21.length; ++var24) {
               var21[var24] = (Integer)var17.get(var24);
            }

            if (this.m != null && this.m.hasTagCompound()) {
               NBTTagCompound var25 = this.m.getTagCompound().getCompoundTag("Explosion");
               if (var25 == null) {
                  return false;
               } else {
                  var25.setIntArray("FadeColors", var21);
                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public ItemStack getCraftingResult(InventoryCrafting var1) {
      return this.m.copy();
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return this.m;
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
