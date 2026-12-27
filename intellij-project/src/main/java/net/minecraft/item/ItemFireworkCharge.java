package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.util.StatCollector;

public class ItemFireworkCharge extends Item {
   @Override
   public int getColorFromItemStack(ItemStack var1, int var2) {
      if (var2 != 1) {
         return super.getColorFromItemStack(var1, var2);
      } else if (!(getExplosionTag(var1, "Colors") instanceof NBTTagIntArray var5)) {
         return 9079434;
      } else {
         int[] var6 = var5.getIntArray();
         if (var6.length == 1) {
            return var6[0];
         }

         int var7 = 0;
         int var8 = 0;
         int var9 = 0;

         for (int var13 : var6) {
            var7 += (var13 & 0xFF0000) >> 16;
            var8 += (var13 & 0xFF00) >> 8;
            var9 += (var13 & 0xFF) >> 0;
         }

         var7 /= var6.length;
         var8 /= var6.length;
         var9 /= var6.length;
         return var7 << 16 | var8 << 8 | var9;
      }
   }

   public static NBTBase getExplosionTag(ItemStack var0, String var1) {
      if (var0.hasTagCompound()) {
         NBTTagCompound var2 = var0.getTagCompound().getCompoundTag("Explosion");
         if (var2 != null) {
            return var2.getTag(var1);
         }
      }

      return null;
   }

   @Override
   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      if (var1.hasTagCompound()) {
         NBTTagCompound var5 = var1.getTagCompound().getCompoundTag("Explosion");
         if (var5 != null) {
            addExplosionInfo(var5, var3);
         }
      }
   }

   public static void addExplosionInfo(NBTTagCompound var0, List var1) {
      byte var3 = var0.getByte("Type");
      if (var3 >= 0 && var3 <= 4) {
         var1.add(StatCollector.translateToLocal("item.fireworksCharge.type." + var3).trim());
      } else {
         var1.add(StatCollector.translateToLocal("item.fireworksCharge.type").trim());
      }

      int[] var4 = var0.getIntArray("Colors");
      if (var4.length > 0) {
         boolean var5 = true;
         String var6 = "";

         for (int var10 : var4) {
            if (!var5) {
               var6 = var6 + ", ";
            }

            var5 = false;
            boolean var11 = false;

            for (int var12 = 0; var12 < ItemDye.dyeColors.length; var12++) {
               if (var10 == ItemDye.dyeColors[var12]) {
                  var11 = true;
                  var6 = var6 + StatCollector.translateToLocal("item.fireworksCharge." + EnumDyeColor.byDyeDamage(var12).I());
                  break;
               }
            }

            if (!var11) {
               var6 = var6 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
         }

         var1.add(var6);
      }

      int[] var14 = var0.getIntArray("FadeColors");
      if (var14.length > 0) {
         boolean var15 = true;
         String var17 = StatCollector.translateToLocal("item.fireworksCharge.fadeTo") + " ";

         for (int var22 : var14) {
            if (!var15) {
               var17 = var17 + ", ";
            }

            var15 = false;
            boolean var23 = false;

            for (int var13 = 0; var13 < 16; var13++) {
               if (var22 == ItemDye.dyeColors[var13]) {
                  var23 = true;
                  var17 = var17 + StatCollector.translateToLocal("item.fireworksCharge." + EnumDyeColor.byDyeDamage(var13).I());
                  break;
               }
            }

            if (!var23) {
               var17 = var17 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
         }

         var1.add(var17);
      }

      boolean var16 = var0.getBoolean("Trail");
      if (var16) {
         var1.add(StatCollector.translateToLocal("item.fireworksCharge.trail"));
      }

      boolean var18 = var0.getBoolean("Flicker");
      if (var18) {
         var1.add(StatCollector.translateToLocal("item.fireworksCharge.flicker"));
      }
   }
}
